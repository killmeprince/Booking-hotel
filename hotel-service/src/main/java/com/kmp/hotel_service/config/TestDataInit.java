package com.kmp.hotel_service.config;

import com.kmp.hotel_service.entity.Room;
import com.kmp.hotel_service.repository.RoomRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDataInit {
    private final RoomRepository roomRepository;

    @PostConstruct
    public void init() {
        if (roomRepository.count() == 0) {
            Room r = new Room();
            r.setHotelId(100L);
            r.setNumber("101A");
            r.setAvailable(true);
            r.setTimesBooked(0);

            roomRepository.save(r);
        }
    }
}
