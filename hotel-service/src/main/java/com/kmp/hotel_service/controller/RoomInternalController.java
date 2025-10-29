package com.kmp.hotel_service.controller;

import com.kmp.hotel_service.dto.ConfirmAvailabilityRequest;
import com.kmp.hotel_service.dto.ConfirmResult;
import com.kmp.hotel_service.dto.HotelResponse;
import com.kmp.hotel_service.dto.ReleaseRoomRequest;
import com.kmp.hotel_service.service.RoomAvailabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomInternalController {

    private final RoomAvailabilityService service;

    public RoomInternalController(RoomAvailabilityService service) {
        this.service = service;
    }

    @PostMapping("/{roomId}/confirm-availability")
    public ResponseEntity<HotelResponse> confirm(
            @PathVariable Long roomId,
            @RequestBody ConfirmAvailabilityRequest req
    ) {
        ConfirmResult result = service.confirmAvailability(
                roomId,
                req.bookingId(),
                req.startAt(),
                req.endAt(),
                req.requestId()
        );

        if ("CONFIRMED".equals(result.status())) {
            return ResponseEntity.ok(
                    new HotelResponse("CONFIRMED", null)
            );
        } else {
            // тут мы можем вернуть 409, чтобы booking-service отличал конфликт.
            return ResponseEntity.status(409).body(
                    new HotelResponse("REJECTED", result.reason())
            );
        }
    }

    @PostMapping("/{roomId}/release")
    public ResponseEntity<HotelResponse> release(
            @PathVariable Long roomId,
            @RequestBody ReleaseRoomRequest req
    ) {
        service.releaseRoom(roomId, req.bookingId(), req.requestId());

        return ResponseEntity.ok(
                new HotelResponse("RELEASED", null)
        );
    }
}