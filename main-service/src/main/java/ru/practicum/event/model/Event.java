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

import jakarta.persistence.*;
import lombok.*;
import ru.practicum.category.Category;
import ru.practicum.comment.model.Comment;
import ru.practicum.event.model.enums.EventState;
import ru.practicum.user.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;

@Data
@Entity
@Table(name = "events")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(name = "annotation", nullable = false, length = 2000)
    private String annotation;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Transient
    private Long confirmedRequests;

    @Column(name = "created_on", nullable = false)
    private LocalDateTime createdOn;

    @Column(name = "description", nullable = false, length = 7000)
    private String description;

    @Column(name = "event_date", nullable = false)
    private LocalDateTime eventDate;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "initiator_id", nullable = false)
    private User initiator;

    @Embedded
    private Location location;

    @Column(name = "paid", nullable = false)
    private Boolean paid;

    @Column(name = "participant_limit", nullable = false)
    private Integer participantLimit;

    @Column(name = "published_on")
    private LocalDateTime publishedOn;

    @Column(name = "request_moderation", nullable = false)
    private Boolean requestModeration;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_state", nullable = false, length = 20)
    private EventState state;

    @OneToMany(mappedBy = "event", fetch = LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<Comment> comments = new ArrayList<>();

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Transient
    private Long views;
}
