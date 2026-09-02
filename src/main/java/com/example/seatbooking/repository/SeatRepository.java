package com.example.seatbooking.repository;

import com.example.seatbooking.model.Seat;
import com.example.seatbooking.model.SeatStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface SeatRepository extends JpaRepository<Seat, String> {

    @Modifying
    @Query("""
        UPDATE Seat s
        SET s.status = :status,
            s.bookedBy = :userId,
            s.bookedAt = :bookedAt
        WHERE s.seatId = :seatId
          AND s.status = 'AVAILABLE'
    """)
    int bookSeat(
            @Param("seatId") String seatId,
            @Param("userId") String userId,
            @Param("status") SeatStatus status,
            @Param("bookedAt") LocalDateTime bookedAt
    );
}