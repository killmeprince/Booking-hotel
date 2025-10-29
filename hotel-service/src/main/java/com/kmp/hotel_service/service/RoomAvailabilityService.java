package com.kmp.hotel_service.service;

import com.kmp.hotel_service.dto.ConfirmResult;
import com.kmp.hotel_service.entity.Room;
import com.kmp.hotel_service.entity.RoomReservation;
import com.kmp.hotel_service.repository.RoomRepository;
import com.kmp.hotel_service.repository.RoomReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomAvailabilityService {

    private final RoomRepository roomRepo;
    private final RoomReservationRepository reservationRepo;

    /**
     * Пытаемся занять комнату на даты.
     * Возвращаем "CONFIRMED", если заняли.
     * Возвращаем "REJECTED", если конфликт.
     * ВАЖНО: ИДЕМПОТЕНТНОСТЬ по requestId.
     */
    @Transactional
    public ConfirmResult confirmAvailability(
            Long roomId,
            Long bookingId,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String requestId
    ) {
        // 0. если этот requestId уже обрабатывался -> вернуть тот же результат
        var existingSameRequest = reservationRepo.findByRequestId(requestId);
        if (existingSameRequest.isPresent()) {
            RoomReservation rr = existingSameRequest.get();
            if ("CONFIRMED".equals(rr.getStatus())) {
                return new ConfirmResult("CONFIRMED", null);
            } else if ("HELD_TEMP".equals(rr.getStatus())) {
                // допустим ты решил хранить HELD_TEMP как "ещё не отказали"
                return new ConfirmResult("CONFIRMED", null); // можно считать что ок
            } else if ("CANCELLED".equals(rr.getStatus())) {
                return new ConfirmResult("REJECTED", "CANCELLED_BEFORE");
            }
        }

        // 1. проверить что комната существует и вообще включена
        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new RuntimeException("room not found"));

        if (!room.isAvailable()) {
            return new ConfirmResult("REJECTED", "ROOM_NOT_AVAILABLE");
        }

        // 2. проверить конфликты по датам
        List<RoomReservation> conflicts = reservationRepo.findConflicts(
                roomId,
                startAt,
                endAt
        );
        if (!conflicts.isEmpty()) {
            return new ConfirmResult("REJECTED", "CONFLICT");
        }

        // 3. если свободно → создаём новую бронь (подтверждённую)
        RoomReservation rr = new RoomReservation();
        rr.setRoomId(roomId);
        rr.setBookingId(bookingId);
        rr.setStartAt(startAt);
        rr.setEndAt(endAt);
        rr.setStatus("CONFIRMED"); // или "HELD_TEMP", если хочешь двух-фазно
        rr.setRequestId(requestId);

        reservationRepo.save(rr);

        // 4. инкрементируем timesBooked у комнаты
        room.setTimesBooked(room.getTimesBooked() + 1);
        roomRepo.save(room);

        return new ConfirmResult("CONFIRMED", null);
    }

    /**
     * Компенсация: снимаем блокировку/удаляем временную бронь.
     * Это вызывается booking-service, если он решил CANCELLED.
     */
    @Transactional
    public void releaseRoom(
            Long roomId,
            Long bookingId,
            String requestId
    ) {
        // ищем запись по паре (roomId, bookingId)
        reservationRepo.findByRoomIdAndBookingId(roomId, bookingId)
                .ifPresent(rr -> {
                    // помечаем как отменённую
                    if (!"CANCELLED".equals(rr.getStatus())) {
                        rr.setStatus("CANCELLED");
                        reservationRepo.save(rr);
                    }
                });

        // если не нашли — это тоже ок. Компенсация должна быть идемпотентной.
    }
}
