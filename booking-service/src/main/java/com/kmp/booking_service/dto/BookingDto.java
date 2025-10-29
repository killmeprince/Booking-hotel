package com.kmp.booking_service.dto;

import java.time.LocalDateTime;

public record BookingDto(
        Long bookingId,
        Long roomId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String status // "PENDING", "CONFIRMED", "CANCELLED"
) {}
