package com.kmp.booking_service.integration.hotel;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "hotel.client")
public class HotelClientProperties {

    /**
     * Например "http://localhost:8082"
     * или "http://hotel-service:8082"
     * или через Gateway вообще не надо ходить — напрямую в сервис.
     */
    private String baseUrl;

    // в миллисекундах
    private int connectTimeoutMs = 1000;
    private int readTimeoutMs = 2000;
}
