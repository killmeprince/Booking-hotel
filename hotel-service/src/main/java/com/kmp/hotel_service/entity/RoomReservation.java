package com.kmp.hotel_service.entity;


import com.kmp.booking.jpa.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "room_reservations")
public class RoomReservation extends BaseEntity {
    @Column(nullable = false)
    private Long roomId;
    @Column(nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private LocalDateTime endAt;
    @Column(nullable = false)
    private String status; //"HELD_TEMP", "CONFIRMED", "CANCELLED"


    @Column(nullable = false, unique = true)
    private String requestId;

}
