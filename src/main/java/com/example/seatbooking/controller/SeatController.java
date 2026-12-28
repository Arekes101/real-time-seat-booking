package com.example.seatbooking.controller;

import com.example.seatbooking.model.Seat;
import com.example.seatbooking.repository.SeatRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/seats")
public class SeatController {

    private final SeatRepository seatRepository;

    public SeatController(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @GetMapping
    public List<Seat> getAllSeats() {
        return seatRepository.findAll(Sort.by("seatId"));
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Seat> getSeatStatus(@PathVariable String id) {
        return ResponseEntity.of(seatRepository.findById(id));
    }
}
