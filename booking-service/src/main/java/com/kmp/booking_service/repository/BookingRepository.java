package com.kmp.booking_service.repository;

import com.kmp.booking_service.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    @Modifying
    @Query("update Booking b set b.status = :status where b.id = :bookingId")
    int updateStatus(Long bookingId, String status);
}

