package com.example.seatbooking.controller;

import com.example.seatbooking.model.Seat;
import com.example.seatbooking.repository.SeatRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seats")
@CrossOrigin(origins = "*")
public class SeatController {

    private final SeatRepository seatRepository;

    public SeatController(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @GetMapping
    public List<Seat> getAllSeats() {
        return seatRepository.findAll();
    }

    @GetMapping("/{id}/status")
    public Seat getSeatStatus(@PathVariable String id) {

        return seatRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Seat not found: " + id)
                );
    }
}