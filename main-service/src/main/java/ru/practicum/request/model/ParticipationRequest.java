package ru.practicum.request.model;

import java.time.LocalDateTime;

public class ParticipationRequest {
    private Long id;
    private Long event;
    private Long requester;
    private RequestStatus status;
    private LocalDateTime created;
}
