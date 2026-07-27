package com.example.MovieBooking.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaseEvent {

    private String eventId;

    private String eventType;

    private LocalDateTime timestamp;

    private String service;

    //it means default is empty map, if not provided
    @Builder.Default
    private Map<String, Object> payload=new HashMap<>();
}