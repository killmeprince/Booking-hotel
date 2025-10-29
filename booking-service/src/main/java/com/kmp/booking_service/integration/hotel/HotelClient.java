package com.kmp.booking_service.integration.hotel;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class HotelClient {

    private final RestTemplate hotelRestTemplate;
    private final HotelClientProperties props;

    public HotelResponse confirmAvailability(Long roomId,
                                             ConfirmAvailabilityRequest request) {

        String url = props.getBaseUrl() +
                "/api/rooms/" + roomId + "/confirm-availability";

        try {
            ResponseEntity<HotelResponse> resp = hotelRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(request, defaultHeaders()),
                    HotelResponse.class
            );

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return resp.getBody();
            }

            if (resp.getStatusCode().value() == 409) {
                return new HotelResponse("REJECTED", "CONFLICT");
            }

            throw new RuntimeException("Unexpected HTTP " + resp.getStatusCode());
        } catch (RestClientException ex) {
            throw new RuntimeException("HotelService not reachable", ex);
        }
    }

    public HotelResponse releaseRoom(Long roomId,
                                     ReleaseRoomRequest request) {

        String url = props.getBaseUrl() +
                "/api/rooms/" + roomId + "/release";

        try {
            ResponseEntity<HotelResponse> resp = hotelRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(request, defaultHeaders()),
                    HotelResponse.class
            );

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return resp.getBody();
            }

            return new HotelResponse("RELEASED", "ALREADY_FREE");

        } catch (RestClientException ex) {
            throw new RuntimeException("HotelService not reachable (release)", ex);
        }
    }

    private HttpHeaders defaultHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
