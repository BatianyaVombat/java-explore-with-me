package ru.practicum.request;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.event.EventRepository;
import ru.practicum.event.model.Event;
import ru.practicum.exception.DataConsistencyException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.request.dto.ParticipationRequestDto;
import ru.practicum.request.dto.RequestMapper;

import ru.practicum.request.model.Request;

import ru.practicum.request.model.RequestStatus;
import ru.practicum.user.UserRepository;

import java.time.LocalDateTime;
import java.util.Collection;

import static ru.practicum.request.model.RequestStatus.*;
import static ru.practicum.event.model.enums.EventState.*;

@Service
@RequiredArgsConstructor
public class RequestService {
    private final UserRepository userRep;
    private final EventRepository eventRep;
    private final RequestRepository requestRep;

    public Collection<ParticipationRequestDto> getUserRequests(Long userId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        return requestRep.findAllByRequester(userId).stream()
                .map(RequestMapper::toDto)
                .toList();
    }

    public ParticipationRequestDto createRequest(Long userId, Long eventId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Event event = eventRep.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + eventId + " не найдено"));

        if (event.getInitiator().getId().equals(userId)) {
            throw new DataConsistencyException("Инициатор не может участвовать в своём событии");
        }

        if (requestRep.existsByRequesterAndEvent(userId, eventId)) {
            throw new DataConsistencyException("Нельзя делать повторный запрос на участие в мероприятии");
        }

        if (event.getState() != PUBLISHED) {
            throw new DataConsistencyException("Событие не опубликовано");
        }

        if (event.getParticipantLimit() > 0 &&
                requestRep.countByEventAndStatus(eventId, CONFIRMED) >= event.getParticipantLimit()) {
            throw new DataConsistencyException("Достигнут лимит по количеству участников события");
        }

        Request newRequest = Request.builder()
                .event(eventId)
                .requester(userId)
                .build();

        if (!event.getRequestModeration() || event.getParticipantLimit() == 0) {
            newRequest.setStatus(CONFIRMED);
        } else {
            newRequest.setStatus(RequestStatus.PENDING);
        }

        newRequest.setCreated(LocalDateTime.now());
        return RequestMapper.toDto(requestRep.save(newRequest));
    }

    public ParticipationRequestDto canceledRequest(Long userId, Long requestId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Request canceledRequest = requestRep.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запроса на событие с id = " + requestId + " не найдена"));

        canceledRequest.setStatus(RequestStatus.CANCELED);

        return RequestMapper.toDto(requestRep.save(canceledRequest));
    }
}
