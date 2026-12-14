package ru.practicum.event;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.EndpointHitDto;
import ru.practicum.ViewStatsDto;
import ru.practicum.category.Category;
import ru.practicum.category.CategoryRepository;
import ru.practicum.client.StatsClient;
import ru.practicum.event.dto.*;
import ru.practicum.event.model.Event;
import ru.practicum.exception.BadRequestException;
import ru.practicum.exception.DataConsistencyException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.request.RequestRepository;
import ru.practicum.request.dto.EventRequestStatusUpdateRequest;
import ru.practicum.request.dto.EventRequestStatusUpdateResult;
import ru.practicum.request.dto.ParticipationRequestDto;
import ru.practicum.request.dto.RequestMapper;
import ru.practicum.request.model.Request;
import ru.practicum.request.model.RequestStatus;
import ru.practicum.user.User;
import ru.practicum.user.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static ru.practicum.event.model.enums.EventState.*;
import static ru.practicum.request.model.RequestStatus.CONFIRMED;
import static ru.practicum.request.model.RequestStatus.REJECTED;

@Service
@RequiredArgsConstructor
public class EventService {
    private final UserRepository userRep;
    private final CategoryRepository categoryRep;
    private final EventRepository eventRep;
    private final RequestRepository requestRep;
    private final StatsClient statsClient;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Collection<EventShortDto> getEventsByUser(Long userId, int from, int size) {
        userRep.findById(userId).orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        List<Event> events = eventRep.findAllByInitiatorId(userId);

        return events.stream()
                .skip(from)
                .limit(size)
                .map(EventMapper::toShortDto)
                .toList();
    }

    public EventFullDto createEvent(Long userId, NewEventRequest request) {
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Category category = categoryRep.findById(request.getCategory())
                .orElseThrow(() -> new NotFoundException("Категория с id = " + request.getCategory() + " не найдена"));

        if (request.getEventDate() != null && request.getEventDate().isBefore(LocalDateTime.now().plusHours(2))) {
            throw new BadRequestException("Дата события должна быть не раньше чем через 2 часа");
        }

        Event newEvent = EventMapper.toEntity(request, category, user);

        return EventMapper.toFullDto(eventRep.save(newEvent));
    }

    public EventFullDto getFullInfoByUserEvent(Long userId, Long eventId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Event neededEvent = eventRep.findByIdAndInitiatorId(eventId, userId)
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + eventId + " не найдено"));

        return EventMapper.toFullDto(neededEvent);
    }

    public EventFullDto updateInfoByUserEvent(Long userId, Long eventId, UpdateEventUserRequest request) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Event event = eventRep.findByIdAndInitiatorId(eventId, userId)
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + eventId + " не найдено"));

        Category category = null;

        if (request.getCategory() != null) {
            category = categoryRep.findById(request.getCategory())
                    .orElseThrow(() -> new NotFoundException("Категория с id = " + request.getCategory()
                            + " не найдена"));
        }

        if (event.getState() != PENDING && event.getState() != CANCELED) {
            throw new DataConsistencyException("Мероприятие должно ожидать модерации или быть отменённым");
        }

        if (request.getStateAction() != null) {
            switch (request.getStateAction()) {
                case SEND_TO_REVIEW -> event.setState(PENDING);
                case CANCEL_REVIEW -> event.setState(CANCELED);
                default -> throw new BadRequestException("Недопустимое действие для пользователя");
            }
        }

        if (request.getEventDate() != null && request.getEventDate().isBefore(LocalDateTime.now().plusHours(2))) {
            throw new BadRequestException("Дата события должна быть не раньше чем через 2 часа");
        }

        Event updatedEvent = EventMapper.updateEventByUser(event, request, category);

        return EventMapper.toFullDto(eventRep.save(updatedEvent));
    }

    public EventFullDto getEventById(Long id, String ip) {
        Event event = eventRep.findById(id)
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + id + " не найдено"));

        if (!event.getState().equals(PUBLISHED)) {
            throw new NotFoundException("Событие должно быть опубликовано");
        }

        statsClient.hit(EndpointHitDto.builder()
                .app("ewm-main-service")
                .uri("/events/" + id)
                .ip(ip)
                .timestamp(LocalDateTime.now())
                .build());

        //обогащаем вывод статистикой по мероприятию
        LocalDateTime start = LocalDateTime.of(1970, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.now().plusSeconds(1);

        List<ViewStatsDto> stats = statsClient.getStats(start, end, List.of("/events/" + id), true);
        long views = stats.isEmpty() ? 0 : stats.getFirst().getHits();

        event.setViews(views);
        event.setConfirmedRequests(requestRep.countByEventAndStatus(id, CONFIRMED));

        return EventMapper.toFullDto(event);
    }

    public Collection<EventShortDto> getEventsWithFilter(String text, ArrayList<Long> categories, Boolean paid,
                                                         String rangeStart, String rangeEnd, Boolean onlyAvailable,
                                                         String sort, int from, int size, String ip) {

        if (rangeStart != null && rangeEnd != null) {
            LocalDateTime start = LocalDateTime.parse(rangeStart, formatter);
            LocalDateTime end = LocalDateTime.parse(rangeEnd, formatter);
            if (start.isAfter(end)) {
                throw new BadRequestException("Дата начала не может быть позже даты окончания");
            }
        }

        List<Event> events = eventRep.findAll()
                .stream()
                .filter(event -> event.getState().equals(PUBLISHED))
                .toList();

        if (text != null && !text.isEmpty()) {
            String lowerText = text.toLowerCase();
            events = events.stream()
                    .filter(event -> event.getDescription().toLowerCase().contains(lowerText) ||
                            event.getAnnotation().toLowerCase().contains(lowerText))
                    .toList();
        }

        if (categories != null && !categories.isEmpty()) {
            events = events.stream()
                    .filter(event -> categories.contains(event.getCategory().getId()))
                    .toList();
        }

        if (paid != null) {
            events = events.stream()
                    .filter(event -> event.getPaid() == paid)
                    .toList();
        }

        if (rangeStart != null) {
            LocalDateTime start = LocalDateTime.parse(rangeStart, formatter);
            events = events.stream()
                    .filter(event -> !event.getEventDate().isBefore(start))
                    .toList();
        }

        if (rangeEnd != null) {
            LocalDateTime end = LocalDateTime.parse(rangeEnd, formatter);
            events = events.stream()
                    .filter(event -> !event.getEventDate().isAfter(end))
                    .toList();
        }

        if (rangeStart == null && rangeEnd == null) {
            LocalDateTime now = LocalDateTime.now();
            events = events.stream().filter(e -> !e.getEventDate().isBefore(now)).toList();
        }

        for (Event event : events) {
            event.setConfirmedRequests(requestRep.countByEventAndStatus(event.getId(), CONFIRMED));
        }

        if (onlyAvailable != null && onlyAvailable) {
            events = events.stream()
                    .filter(event -> event.getParticipantLimit() == 0
                            || event.getConfirmedRequests() < event.getParticipantLimit())
                    .toList();
        }

        List<String> uris = events.stream().map(e -> "/events/" + e.getId()).toList();
        if (!uris.isEmpty()) {
            List<ViewStatsDto> stats = statsClient.getStats(
                    LocalDateTime.of(1970, 1, 1, 0, 0),
                    LocalDateTime.now(), uris, true);
            Map<String, Long> viewsByUri = stats.stream()
                    .collect(Collectors.toMap(ViewStatsDto::getUri, ViewStatsDto::getHits));
            for (Event event : events) {
                event.setViews(viewsByUri.getOrDefault("/events/" + event.getId(), 0L));
            }
        } else {
            events.forEach(e -> e.setViews(0L));
        }

        List<Event> sorted = new ArrayList<>(events);
        if ("VIEWS".equals(sort)) {
            sorted.sort(Comparator.comparing(e -> e.getViews() == null ? 0L : e.getViews(),
                    Comparator.reverseOrder()));
        } else {
            sorted.sort(Comparator.comparing(Event::getEventDate));
        }

        statsClient.hit(EndpointHitDto.builder()
                .app("ewm-main-service")
                .uri("/events")
                .ip(ip)
                .timestamp(LocalDateTime.now())
                .build());

        return sorted.stream()
                .skip(from)
                .limit(size)
                .map(EventMapper::toShortDto)
                .toList();
    }

    public Collection<EventFullDto> getEventsByAdmin(ArrayList<Long> users, ArrayList<String> states,
                                                     ArrayList<Long> categories,
                                                     String rangeStart, String rangeEnd, int from, int size) {

        List<Event> events = eventRep.findAll();

        if (users != null && !users.isEmpty()) {
            events = events.stream()
                    .filter(e -> users.contains(e.getInitiator().getId()))
                    .toList();
        }

        if (states != null && !states.isEmpty()) {
            events = events.stream()
                    .filter(e -> states.contains(e.getState().name()))
                    .toList();
        }

        if (categories != null && !categories.isEmpty()) {
            events = events.stream()
                    .filter(e -> categories.contains(e.getCategory().getId()))
                    .toList();
        }

        if (rangeStart != null) {
            LocalDateTime start = LocalDateTime.parse(rangeStart, formatter);
            events = events.stream()
                    .filter(e -> !e.getEventDate().isBefore(start))
                    .toList();
        }

        if (rangeEnd != null) {
            LocalDateTime end = LocalDateTime.parse(rangeEnd, formatter);
            events = events.stream()
                    .filter(e -> !e.getEventDate().isAfter(end))
                    .toList();
        }

        for (Event event : events) {
            event.setConfirmedRequests(requestRep.countByEventAndStatus(event.getId(), CONFIRMED));
        }

        List<String> uris = events.stream()
                .map(e -> "/events/" + e.getId())
                .toList();

        if (!uris.isEmpty()) {
            List<ViewStatsDto> stats = statsClient.getStats(
                    LocalDateTime.of(1970, 1, 1, 0, 0),
                    LocalDateTime.now(), uris, true);
            Map<String, Long> viewsByUri = stats.stream()
                    .collect(Collectors.toMap(ViewStatsDto::getUri, ViewStatsDto::getHits));
            for (Event event : events) {
                event.setViews(viewsByUri.getOrDefault("/events/" + event.getId(), 0L));
            }
        } else {
            events.forEach(e -> e.setViews(0L));
        }

        return events.stream()
                .skip(from)
                .limit(size)
                .map(EventMapper::toFullDto)
                .toList();
    }

    public EventFullDto updateEventInfoByAdmin(Long eventId, UpdateEventAdminRequest request) {
        Event event = eventRep.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + eventId + " не найдено"));

        Category category = null;
        if (request.getCategory() != null) {
            category = categoryRep.findById(request.getCategory())
                    .orElseThrow(() -> new NotFoundException("Категория с id = " + request.getCategory()
                            + " не найдена"));
        }

        LocalDateTime now = LocalDateTime.now();
        if (request.getStateAction() != null) {
            switch (request.getStateAction()) {
                case PUBLISH_EVENT -> {
                    if (!event.getState().equals(PENDING)) {
                        throw new DataConsistencyException("Событие можно публиковать, только если оно " +
                                "в состоянии ожидания публикации");
                    }

                    if (event.getEventDate().isBefore(now.plusHours(1))) {
                        throw new DataConsistencyException("Дата начала события должна быть не ранее чем за час" +
                                " от даты публикации");
                    } else {
                        event.setState(PUBLISHED);
                        event.setPublishedOn(now);
                    }
                }
                case REJECT_EVENT -> {
                    if (event.getState().equals(PUBLISHED)) {
                        throw new DataConsistencyException("Нельзя отменить событие, которое уже опубликовано");
                    } else {
                        event.setState(CANCELED);
                    }
                }
                default -> throw new BadRequestException("Неизвестное состояние события");
            }
        }

        Event updatedEvent = EventMapper.updateEventByAdmin(event, request, category);

        return EventMapper.toFullDto(eventRep.save(updatedEvent));
    }

    public Collection<ParticipationRequestDto> getRequestByUserEvent(Long userId, Long eventId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        eventRep.findByIdAndInitiatorId(eventId, userId)
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + eventId + " не найдено"));

        List<Request> requests = requestRep.findAllByEvent(eventId);

        if (requests.isEmpty()) {
            return List.of();
        }

        return requests.stream()
                .map(RequestMapper::toDto)
                .toList();
    }

    public EventRequestStatusUpdateResult changeStatusByUserRequests(Long userId, Long eventId,
                                                                     EventRequestStatusUpdateRequest request) {
        List<ParticipationRequestDto> confirmedRequests = new ArrayList<>();
        List<ParticipationRequestDto> rejectedRequests = new ArrayList<>();

        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Event event = eventRep.findByIdAndInitiatorId(eventId, userId)
                .orElseThrow(() -> new NotFoundException("Событие не найдено или не принадлежит пользователю"));

        List<Long> requestIds = request.getRequestIds();
        List<Request> requests = requestRep.findAllByIdInAndEvent(requestIds, eventId);

        if (requests.size() != requestIds.size()) {
            throw new NotFoundException("Некоторые заявки не найдены");
        }

        for (Request req : requests) {
            if (!req.getStatus().name().equals(PENDING.name())) {
                throw new DataConsistencyException("Заявка не в состоянии ожидания");
            }
        }

        switch (request.getStatus()) {
            case CONFIRMED -> {
                long current = requestRep.countByEventAndStatus(eventId, CONFIRMED) + requestIds.size();

                if (event.getParticipantLimit() > 0 && current > event.getParticipantLimit()) {
                    throw new DataConsistencyException("Лимит заявок на мероприятие достигнут");
                }

                for (Request r : requests) {
                    r.setStatus(CONFIRMED);
                    requestRep.save(r);
                    confirmedRequests.add(RequestMapper.toDto(r));
                }

                long confirmedCount = requestRep.countByEventAndStatus(eventId, CONFIRMED);
                if (event.getParticipantLimit() > 0 && confirmedCount >= event.getParticipantLimit()) {
                    List<Request> pending = requestRep.findAllByEventAndStatus(eventId, RequestStatus.PENDING);

                    for (Request r : pending) {
                        r.setStatus(REJECTED);
                        requestRep.save(r);
                        rejectedRequests.add(RequestMapper.toDto(r));
                    }
                }
            }
            case REJECTED -> {
                for (Request r : requests) {
                    r.setStatus(REJECTED);
                    requestRep.save(r);
                    rejectedRequests.add(RequestMapper.toDto(r));
                }
            }
            default -> throw new BadRequestException("Неизвестное состояние события");
        }


        return EventRequestStatusUpdateResult.builder()
                .confirmedRequests(confirmedRequests)
                .rejectedRequests(rejectedRequests)
                .build();
    }
}
