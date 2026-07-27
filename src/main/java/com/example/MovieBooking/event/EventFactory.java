package com.example.MovieBooking.event;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Component
public class EventFactory {

    public BaseEvent createEvent(EventType eventType, String service, Map<String, Object> payload) {

        return BaseEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType.name())
                .timestamp(LocalDateTime.now())
                .service(service)
                .payload(payload)
                .build();
    }
}
