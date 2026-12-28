package com.example.seatbooking.config;

import com.example.seatbooking.model.Seat;
import com.example.seatbooking.repository.SeatRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Creates seats 1A to 5D the first time the application starts. */
@Component
public class SeatSeeder implements ApplicationRunner {

    private final SeatRepository seatRepository;

    public SeatSeeder(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (seatRepository.count() > 0) {
            return;
        }
        List<Seat> seats = IntStream.rangeClosed(1, 5).boxed()
                .flatMap(row -> Stream.of("A", "B", "C", "D").map(column -> new Seat(row + column)))
                .toList();
        seatRepository.saveAll(seats);
    }
}
