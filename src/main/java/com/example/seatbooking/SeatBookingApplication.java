package com.example.seatbooking;

import com.example.seatbooking.model.Seat;
import com.example.seatbooking.repository.SeatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SeatBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeatBookingApplication.class, args);
    }

    @Bean
    CommandLineRunner seedSeats(SeatRepository seatRepository) {

        return args -> {

            if (seatRepository.count() > 0) {
                return;
            }

            String[] rows = {"A", "B", "C", "D"};

            for (int row = 1; row <= 5; row++) {

                for (String column : rows) {

                    String seatId = row + column;

                    seatRepository.save(
                            new Seat(seatId)
                    );
                }
            }

            System.out.println("20 seats created successfully!");
        };
    }
}