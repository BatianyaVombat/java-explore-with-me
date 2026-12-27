package ru.practicum.comment.dto;

import lombok.experimental.UtilityClass;
import ru.practicum.comment.model.Comment;
import ru.practicum.comment.model.ModerateStatus;
import ru.practicum.event.dto.EventMapper;
import ru.practicum.event.model.Event;
import ru.practicum.user.User;
import ru.practicum.user.dto.UserMapper;

import java.time.LocalDateTime;

@UtilityClass
public class CommentMapper {
    public Comment toEntity(NewCommentRequest request, User user, Event event) {
        return Comment.builder()
                .commentator(user)
                .event(event)
                .description(request.getDescription())
                .publishedOn(LocalDateTime.now())
                .status(ModerateStatus.ON_MODERATION)
                .build();
    }

    public CommentFullDto toFullDto(Comment comment) {
        return CommentFullDto.builder()
                .id(comment.getId())
                .commentator(UserMapper.toShortUserDto(comment.getCommentator()))
                .event(EventMapper.toShortDto(comment.getEvent()))
                .description(comment.getDescription())
                .publishedOn(comment.getPublishedOn())
                .moderateStatus(comment.getStatus())
                .build();
    }

    public CommentShortDto toCommentShortDto(Comment comment) {
        return CommentShortDto.builder()
                .description(comment.getDescription())
                .commentator(UserMapper.toShortUserDto(comment.getCommentator()))
                .publishedOn(comment.getPublishedOn())
                .build();
    }

    public UserCommentShortDto toUserCommentShortDto(Comment comment) {
        return UserCommentShortDto.builder()
                .id(comment.getId())
                .description(comment.getDescription())
                .publishedOn(comment.getPublishedOn())
                .moderateStatus(comment.getStatus())
                .build();
    }
}
