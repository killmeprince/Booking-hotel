package com.kmp.booking_service.integration.hotel;

import java.time.LocalDateTime;

public record ConfirmAvailabilityRequest(
        Long bookingId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String requestId
) {}
