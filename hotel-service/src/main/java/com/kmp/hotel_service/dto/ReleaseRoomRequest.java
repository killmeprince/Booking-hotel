package com.kmp.hotel_service.dto;

public record ReleaseRoomRequest(
        Long bookingId,
        String requestId
) {}
