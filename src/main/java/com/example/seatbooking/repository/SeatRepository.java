package com.example.seatbooking.repository;

import com.example.seatbooking.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface SeatRepository extends JpaRepository<Seat, String> {

    /** Books the seat only if it is still free. Returns 1 if this call got it, otherwise 0. */
    @Modifying
    @Query("""
            UPDATE Seat s
            SET s.status = com.example.seatbooking.model.SeatStatus.BOOKED,
                s.bookedBy = :userId,
                s.bookedAt = :bookedAt
            WHERE s.seatId = :seatId
              AND s.status = com.example.seatbooking.model.SeatStatus.AVAILABLE
            """)
    int bookSeat(String seatId, String userId, LocalDateTime bookedAt);
}
