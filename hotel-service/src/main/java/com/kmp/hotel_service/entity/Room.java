package com.kmp.hotel_service.entity;

import com.kmp.booking.jpa.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Entity @Getter
@Setter
@Table(name = "rooms")
public class Room extends BaseEntity {
    @Column(nullable = false)
    private Long hotelId;
    @Column(nullable = false, unique = true)
    private String number;
    @Column(nullable = false)
    private boolean available;
    @Column(nullable = false)
    private int timesBooked;


}
