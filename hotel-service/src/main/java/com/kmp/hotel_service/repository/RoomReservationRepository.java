package com.kmp.hotel_service.repository;

import com.kmp.hotel_service.entity.RoomReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RoomReservationRepository extends JpaRepository<RoomReservation, Long> {

    Optional<RoomReservation> findByRequestId(String requestId);
    Optional<RoomReservation> findByRoomIdAndBookingId(Long roomId, Long bookingId);

    @Query("""
        SELECT r
        FROM RoomReservation r
        WHERE r.roomId = :roomId
          AND r.status IN ('CONFIRMED','HELD_TEMP')
          AND r.startAt < :newEnd
          AND r.endAt   > :newStart
        """)
    List<RoomReservation> findConflicts(
            Long roomId,
            LocalDateTime newStart,
            LocalDateTime newEnd
    );
}
