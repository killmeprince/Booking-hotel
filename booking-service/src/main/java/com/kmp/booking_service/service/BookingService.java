package com.kmp.booking_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.booking_service.dto.*;
import com.kmp.booking_service.entity.Booking;


import com.kmp.booking_service.entity.OutboxEvent;
import com.kmp.booking_service.repository.BookingRepository;
import com.kmp.booking_service.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;

    @Transactional
    public CreateBookingResponse createBooking(CreateBookingRequest req, Long userId) {
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setRoomId(req.roomId());
        booking.setStartAt(req.startAt());
        booking.setEndAt(req.endAt());
        booking.setStatus("PENDING");
        bookingRepo.save(booking);

        String requestId = UUID.randomUUID().toString();

        ConfirmAvailabilityPayload payload = new ConfirmAvailabilityPayload(
                booking.getId(),
                booking.getRoomId(),
                booking.getStartAt(),
                booking.getEndAt(),
                requestId
        );

        OutboxEvent event = new OutboxEvent();
        event.setAggregateType("BOOKING");
        event.setAggregateId(booking.getId());
        event.setEventType("TRY_CONFIRM_ROOM");
        try {
            event.setPayload(objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
        event.setStatus("NEW");
        event.setAttemptCount(0);
        event.setCreatedAt(LocalDateTime.now());

        outboxRepo.save(event);

        return new CreateBookingResponse(
                booking.getId(),
                booking.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public BookingDto getBooking(Long bookingId, Long userId) {
        var booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return new BookingDto(
                booking.getId(),
                booking.getRoomId(),
                booking.getStartAt(),
                booking.getEndAt(),
                booking.getStatus()
        );
    }
}
