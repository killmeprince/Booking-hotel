package com.kmp.booking_service.dto;

public record CreateBookingResponse(
        Long bookingId,
        String status // "PENDING"
) {

}
