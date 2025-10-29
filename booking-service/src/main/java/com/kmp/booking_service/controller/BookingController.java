package com.kmp.booking_service.controller;

import com.kmp.booking_service.dto.BookingDto;
import com.kmp.booking_service.dto.CreateBookingRequest;
import com.kmp.booking_service.dto.CreateBookingResponse;
import com.kmp.booking_service.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/booking")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<CreateBookingResponse> create(@RequestBody CreateBookingRequest req) {
        CreateBookingResponse response = bookingService.createBooking(req, 1L);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(
                bookingService.getBooking(id, 1L)
        );
    }
}

