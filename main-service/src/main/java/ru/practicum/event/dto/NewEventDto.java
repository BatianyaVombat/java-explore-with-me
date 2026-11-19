package ru.practicum.event.dto;

import ru.practicum.event.model.Location;

import java.time.LocalDateTime;

public class NewEventDto {
    private String annotation;
    private Long category;
    private String description;
    private LocalDateTime eventDate;
    private Location location;
    private boolean paid;
    private Long participantLimit;
    private boolean requestModeration;
    private String title;
}
