package com.kmp.booking_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.booking_service.dto.ConfirmAvailabilityPayload;
import com.kmp.booking_service.entity.OutboxEvent;
import com.kmp.booking_service.integration.hotel.*;
import com.kmp.booking_service.repository.BookingRepository;
import com.kmp.booking_service.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final OutboxEventRepository outboxRepo;
    private final BookingRepository bookingRepo;
    private final HotelClient hotelClient;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void processOutbox() {
        // берём только те события, которые ждут доставки или упали ранее
        List<OutboxEvent> batch = outboxRepo.findTop10ByStatusInOrderByCreatedAtAsc(
                List.of("NEW", "FAILED")
        );

        for (OutboxEvent event : batch) {
            try {
                handleEvent(event);
            } catch (Exception ex) {
                // сеть/таймаут/500 и т.п.
                event.setStatus("FAILED");
                event.setAttemptCount(event.getAttemptCount() + 1);
                event.setLastAttemptAt(LocalDateTime.now());
                outboxRepo.save(event);
            }
        }
    }

    private void handleEvent(OutboxEvent event) throws Exception {
        if ("TRY_CONFIRM_ROOM".equals(event.getEventType())) {

            ConfirmAvailabilityPayload payload =
                    objectMapper.readValue(event.getPayload(), ConfirmAvailabilityPayload.class);

            // дергаем hotel-service
            HotelResponse result = hotelClient.confirmAvailability(
                    payload.roomId(),
                    new ConfirmAvailabilityRequest(
                            payload.bookingId(),
                            payload.startAt(),
                            payload.endAt(),
                            payload.requestId()
                    )
            );

            if ("CONFIRMED".equals(result.status())) {
                // тогда апдейтим бронь на CONFIRMED
                bookingRepo.updateStatus(payload.bookingId(), "CONFIRMED");

                // и считаем событие доставленным
                event.setStatus("SENT");
                outboxRepo.save(event);

            } else if ("REJECTED".equals(result.status())) {
                // ставим бронь в CANCELLED
                bookingRepo.updateStatus(payload.bookingId(), "CANCELLED");

                // делаем компенсацию: снять блокировку комнаты
                hotelClient.releaseRoom(
                        payload.roomId(),
                        new ReleaseRoomRequest(
                                payload.bookingId(),
                                payload.requestId()
                        )
                );

                // и тоже помечаем событие доставленным (сага завершена)
                event.setStatus("SENT");
                outboxRepo.save(event);
            }
        }
    }
}
