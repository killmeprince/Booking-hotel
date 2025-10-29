package com.kmp.booking_service.dto;

import java.time.LocalDateTime;

public record BookingRequest(
    Long roomId,
    LocalDateTime startAt,
    LocalDateTime endAt
) {}
