package com.example.seatbooking;

import com.example.seatbooking.config.KafkaTopics;
import com.example.seatbooking.dto.BookingMessage;
import com.example.seatbooking.dto.BookingResult;
import com.example.seatbooking.dto.BookingStats;
import com.example.seatbooking.model.BookingStatus;
import com.example.seatbooking.model.SeatStatus;
import com.example.seatbooking.repository.SeatRepository;
import com.example.seatbooking.service.AnalyticsService;
import com.example.seatbooking.service.BookingService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Every test uses its own seat, so they do not affect each other. */
@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 3)
@ActiveProfiles("test")
class SeatBookingTests {

    private static final int PEOPLE = 100;

    @Autowired
    BookingService bookingService;
    @Autowired
    AnalyticsService analyticsService;
    @Autowired
    SeatRepository seats;
    @Autowired
    KafkaTemplate<String, Object> kafka;
    @Autowired
    MockMvc mvc;

    @Test
    void oneOfAHundredPeopleGetsTheSeat() throws Exception {
        BookingStats before = analyticsService.stats();
        List<String> bookings = inParallel(i -> book("1A", "person-" + i));

        List<String> outcomes = new ArrayList<>();
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
            outcomes.clear();
            for (String booking : bookings) {
                String body = mvc.perform(get("/book/" + booking)).andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString();
                outcomes.add(JsonPath.read(body, "$.status"));
            }
        });
        assertThat(outcomes).filteredOn("SUCCESS"::equals).hasSize(1);
        assertThat(outcomes).filteredOn("FAILED"::equals).hasSize(PEOPLE - 1);
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(analyticsService.stats().failedBookings() - before.failedBookings())
                        .isGreaterThanOrEqualTo(PEOPLE - 1));
    }

    /** Skips Kafka, so nothing puts the requests in order and only the database protects the seat. */
    @Test
    void theDatabaseAloneAlsoPreventsDoubleBooking() throws Exception {
        List<BookingStatus> outcomes = inParallel(i -> bookingService.process(message("1B", "person-" + i)).status());
        assertThat(outcomes).filteredOn(BookingStatus.SUCCESS::equals).hasSize(1);
    }

    @Test
    void aRepeatedMessageKeepsItsFirstOutcome() {
        BookingMessage message = message("1C", "asha");
        BookingResult first = bookingService.process(message);
        assertThat(first.status()).isEqualTo(BookingStatus.SUCCESS);
        assertThat(bookingService.process(message)).isEqualTo(first);
        assertThat(seats.findById("1C").orElseThrow().getBookedBy()).isEqualTo("asha");

        analyticsService.record(first);
        BookingStats counted = analyticsService.stats();
        analyticsService.record(first);
        assertThat(analyticsService.stats()).isEqualTo(counted);
    }

    @Test
    void anUnreadableMessageDoesNotBlockTheQueue() {
        kafka.send(KafkaTopics.BOOKINGS, "1D", "not a booking").join();
        BookingMessage message = message("1D", "ravi");
        kafka.send(KafkaTopics.BOOKINGS, "1D", message).join();
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(seats.findById("1D").orElseThrow().getStatus()).isEqualTo(SeatStatus.BOOKED));
    }

    @Test
    void checksRequestsBeforeAcceptingThem() throws Exception {
        send("{\"seatId\": \"99Z\", \"userId\": \"asha\"}", 404);
        send("{\"seatId\": \"<b>\", \"userId\": \"asha\"}", 400);
        send("{\"seatId\": \"2A\", \"userId\": \" \"}", 400);
        mvc.perform(get("/seats/99Z/status")).andExpect(status().isNotFound());
        mvc.perform(get("/book/unknown")).andExpect(status().isNotFound());
        mvc.perform(post("/demo/notification/stop")).andExpect(status().isNotFound());
    }

    @Test
    void listsSeatsWithoutSayingWhoBookedThem() throws Exception {
        bookingService.process(message("2B", "asha"));
        mvc.perform(get("/seats")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(jsonPath("$[5].seatId").value("2B"))
                .andExpect(jsonPath("$[5].status").value("BOOKED"))
                .andExpect(jsonPath("$[5].bookedBy").doesNotExist());
    }

    private String book(String seat, String user) throws Exception {
        String body = mvc.perform(post("/book").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seatId\": \"%s\", \"userId\": \"%s\"}".formatted(seat, user)))
                .andExpect(status().isAccepted()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.bookingId");
    }

    private void send(String body, int expected) throws Exception {
        mvc.perform(post("/book").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expected));
    }

    private BookingMessage message(String seat, String user) {
        return new BookingMessage(UUID.randomUUID().toString(), seat, user);
    }

    private interface Action<T> {
        T run(int person) throws Exception;
    }

    /** Starts everyone at the same moment on their own thread. */
    private <T> List<T> inParallel(Action<T> action) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<T>> futures = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(PEOPLE)) {
            for (int i = 0; i < PEOPLE; i++) {
                int person = i;
                Callable<T> task = () -> {
                    start.await();
                    return action.run(person);
                };
                futures.add(pool.submit(task));
            }
            start.countDown();
        }
        List<T> results = new ArrayList<>();
        for (Future<T> future : futures) {
            results.add(future.get());
        }
        return results;
    }
}
