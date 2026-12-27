package ru.practicum.comment;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.comment.dto.*;
import ru.practicum.comment.model.Comment;
import ru.practicum.comment.model.ModerateStatus;
import ru.practicum.event.EventRepository;
import ru.practicum.event.model.Event;
import ru.practicum.event.model.enums.EventState;
import ru.practicum.exception.BadRequestException;
import ru.practicum.exception.DataConsistencyException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.request.RequestRepository;
import ru.practicum.request.model.RequestStatus;
import ru.practicum.user.User;
import ru.practicum.user.UserRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRep;
    private final UserRepository userRep;
    private final EventRepository eventRep;
    private final RequestRepository requestRep;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Collection<UserCommentShortDto> getCommentsByUser(Long userId, int from, int size) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        return commentRep.findAllByCommentatorId(userId).stream()
                .skip(from)
                .limit(size)
                .map(CommentMapper::toUserCommentShortDto)
                .toList();
    }

    public UserCommentShortDto createComment(Long userId, NewCommentRequest request) {
        User user = userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Event event = eventRep.findById(request.getEventId())
                .orElseThrow(() -> new NotFoundException("Мероприятие с id = " + request.getEventId() + " не найдено"));

        if (event.getState() != EventState.PUBLISHED) {
            throw new BadRequestException("Нельзя комментировать неопубликованные мероприятия");
        }

        if (!requestRep.existsByRequesterAndEventAndStatus(user.getId(), event.getId(), RequestStatus.CONFIRMED)) {
            throw new DataConsistencyException("Мероприятие может комментировать только его участник");
        }

        Comment comment = CommentMapper.toEntity(request, user, event);

        return CommentMapper.toUserCommentShortDto(commentRep.save(comment));
    }

    @Transactional
    public UserCommentShortDto updateComment(Long userId, Long commentId, UpdateCommentRequest request) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Comment updatedComment = commentRep.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Комментарий с id = " + commentId + " не найден"));

        if (!updatedComment.getCommentator().getId().equals(userId)) {
            throw new DataConsistencyException("Пользователь может редактировать только свои комментарии");
        }

        updatedComment.setDescription(request.getDescription());

        if (updatedComment.getStatus() == ModerateStatus.REJECTED) {
            updatedComment.setStatus(ModerateStatus.ON_MODERATION);
        } else if (updatedComment.getStatus() == ModerateStatus.PUBLISHED) {
            updatedComment.setStatus(ModerateStatus.EDITED);
        }

        return CommentMapper.toUserCommentShortDto(commentRep.save(updatedComment));
    }

    public void deleteComment(Long userId, Long commentId) {
        userRep.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id = " + userId + " не найден"));

        Comment comment = commentRep.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Комментарий с id = " + commentId + " не найден"));

        if (!comment.getCommentator().getId().equals(userId)) {
            throw new DataConsistencyException("Пользователь может удалять только свои комментарии");
        }

        commentRep.delete(comment);
    }

    public Collection<CommentFullDto> getCommentsByAdmin(ArrayList<ModerateStatus> statuses, Long authorId, Long eventId,
                                                         String rangeStart, String rangeEnd, int from, int size) {
        List<Comment> comments = (statuses == null || statuses.isEmpty())
                ? commentRep.findAll()
                : commentRep.findAllByModerateStatusIn(statuses);

        if (authorId != null) {
            comments = comments.stream()
                    .filter(comment -> comment.getCommentator().getId().equals(authorId))
                    .toList();
        }

        if (eventId != null) {
            comments = comments.stream()
                    .filter(comment -> comment.getEvent().getId().equals(eventId))
                    .toList();
        }

        if (rangeStart != null) {
            LocalDateTime start = LocalDateTime.parse(rangeStart, formatter);
            comments = comments.stream()
                    .filter(comment -> !comment.getPublishedOn().isBefore(start))
                    .toList();
        }

        if (rangeEnd != null) {
            LocalDateTime end = LocalDateTime.parse(rangeEnd, formatter);
            comments = comments.stream()
                    .filter(comment -> !comment.getPublishedOn().isAfter(end))
                    .toList();
        }

        return comments.stream()
                .skip(from)
                .limit(size)
                .map(CommentMapper::toFullDto)
                .toList();
    }

    @Transactional
    public CommentFullDto moderateCommentByAdmin(Long commentId, ModerateCommentRequest request) {
        Comment moderatedComment = commentRep.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Комментарий с id = " + commentId + " не найден"));

        if (moderatedComment.getStatus() != ModerateStatus.ON_MODERATION) {
            throw new DataConsistencyException("Модерировать можно только комментарии в статусе ON_MODERATION");
        }

        if (request.getModerateStatus() != ModerateStatus.PUBLISHED
                && request.getModerateStatus() != ModerateStatus.REJECTED) {
            throw new BadRequestException("Админ может установить только PUBLISHED или REJECTED");
        }

        moderatedComment.setStatus(request.getModerateStatus());
        return CommentMapper.toFullDto(commentRep.save(moderatedComment));
    }
}
