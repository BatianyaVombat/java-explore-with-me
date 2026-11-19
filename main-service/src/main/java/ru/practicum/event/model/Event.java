package ru.practicum.event.model;
/*
 * Annotation - Описание краткое
 * category - id категории к которой относится событие
 * description - Описание полное
 * eventDate - дата мероприятия
 * location - координаты локации
 * paid - Нужно ли оплачивать участие в событии
 * participantLimit - ограничение количества участников
 * requestModeration - нужна ли пре-модерация заявок на участие.
 * Title - заголовок события
 */

import java.time.LocalDateTime;

public class Event {
    private String annotation;
    private Long category;
    private String description;
    private LocalDateTime eventDate;
    private Location location;
    private boolean paid;
    private long participantLimit;
    private boolean requestModeration;
    private String title;
}
