package com.kmp.booking_service.dto;

import java.time.LocalDateTime;

public record CreateBookingRequest(
        Long roomId,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Boolean autoSelect
) {}