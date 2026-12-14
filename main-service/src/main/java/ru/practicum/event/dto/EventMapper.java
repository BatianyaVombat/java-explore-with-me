package ru.practicum.event.dto;

import lombok.experimental.UtilityClass;
import ru.practicum.category.Category;
import ru.practicum.category.dto.CategoryMapper;
import ru.practicum.event.model.Event;
import ru.practicum.event.model.enums.EventState;
import ru.practicum.event.model.Location;
import ru.practicum.user.User;
import ru.practicum.user.dto.UserMapper;

import java.time.LocalDateTime;

@UtilityClass
public class EventMapper {
    public EventShortDto toShortDto(Event event) {
        return EventShortDto.builder()
                .annotation(event.getAnnotation())
                .category(CategoryMapper.toResponse(event.getCategory()))
                .confirmedRequests(event.getConfirmedRequests() != null ? event.getConfirmedRequests() : 0L)
                .eventDate(event.getEventDate())
                .id(event.getId())
                .initiator(UserMapper.toShortUserDto(event.getInitiator()))
                .paid(event.getPaid())
                .title(event.getTitle())
                .views(event.getViews() != null ? event.getViews() : 0L)
                .build();
    }

    public EventFullDto toFullDto(Event event) {
        return EventFullDto.builder()
                .annotation(event.getAnnotation())
                .category(CategoryMapper.toResponse(event.getCategory()))
                .confirmedRequests(event.getConfirmedRequests() != null ? event.getConfirmedRequests() : 0L)
                .createdOn(event.getCreatedOn())
                .description(event.getDescription())
                .eventDate(event.getEventDate())
                .id(event.getId())
                .initiator(UserMapper.toShortUserDto(event.getInitiator()))
                .location(event.getLocation() != null ? toLocationDto(event.getLocation()) : null)
                .paid(event.getPaid())
                .participantLimit(event.getParticipantLimit())
                .publishedOn(event.getPublishedOn())
                .requestModeration(event.getRequestModeration())
                .state(event.getState())
                .title(event.getTitle())
                .views(event.getViews() != null ? event.getViews() : 0L)
                .build();
    }

    public Event toEntity(NewEventRequest request, Category category, User initiator) {
        return Event.builder()
                .annotation(request.getAnnotation())
                .description(request.getDescription())
                .title(request.getTitle())
                .eventDate(request.getEventDate())
                .paid(request.getPaid() != null ? request.getPaid() : false)
                .participantLimit(request.getParticipantLimit() != null ? request.getParticipantLimit() : 0)
                .requestModeration(request.getRequestModeration() != null ? request.getRequestModeration() : true)
                .category(category)
                .initiator(initiator)
                .location(request.getLocation() != null ? toLocation(request.getLocation()) : null)
                .createdOn(LocalDateTime.now())
                .state(EventState.PENDING)
                .build();
    }

    public Event updateEventByUser(Event event, UpdateEventUserRequest request, Category category) {
        if (request.getAnnotation() != null) event.setAnnotation(request.getAnnotation());
        if (request.getDescription() != null) event.setDescription(request.getDescription());
        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getEventDate() != null) event.setEventDate(request.getEventDate());
        if (request.getPaid() != null) event.setPaid(request.getPaid());
        if (request.getParticipantLimit() != null) event.setParticipantLimit(request.getParticipantLimit());
        if (request.getRequestModeration() != null) event.setRequestModeration(request.getRequestModeration());
        if (category != null) event.setCategory(category);

        return event;
    }

    public Event updateEventByAdmin(Event event, UpdateEventAdminRequest request, Category category) {
        if (request.getAnnotation() != null) event.setAnnotation(request.getAnnotation());
        if (request.getDescription() != null) event.setDescription(request.getDescription());
        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getEventDate() != null) event.setEventDate(request.getEventDate());
        if (request.getPaid() != null) event.setPaid(request.getPaid());
        if (request.getParticipantLimit() != null) event.setParticipantLimit(request.getParticipantLimit());
        if (request.getRequestModeration() != null) event.setRequestModeration(request.getRequestModeration());
        if (category != null) event.setCategory(category);

        return event;
    }

    private Location toLocation(LocationDto dto) {
        return Location.builder()
                .lat(dto.getLat())
                .lon(dto.getLon())
                .build();
    }

    private LocationDto toLocationDto(Location location) {
        return new LocationDto(location.getLat(), location.getLon());
    }
}
