package ru.practicum.request.dto;

import ru.practicum.request.model.RequestStatus;

import java.util.List;

public class EventRequestStatusUpdateRequest {
    private List<Long> requestIds;
    private RequestStatus status;
}
