package com.kmp.hotel_service.dto;

import java.time.LocalDateTime;

public record ConfirmAvailabilityRequest(
        Long bookingId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String requestId
) {}
