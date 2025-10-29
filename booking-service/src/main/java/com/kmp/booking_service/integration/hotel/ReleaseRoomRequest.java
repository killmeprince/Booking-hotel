package com.kmp.booking_service.integration.hotel;

public record ReleaseRoomRequest(
        Long bookingId,
        String requestId
) {
}
