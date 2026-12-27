package ru.practicum.comment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.comment.CommentService;
import ru.practicum.comment.dto.NewCommentRequest;
import ru.practicum.comment.dto.UpdateCommentRequest;
import ru.practicum.comment.dto.UserCommentShortDto;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/users/{userId}/comments")
public class PrivateCommentController {
    private final CommentService commentService;

    @GetMapping
    public Collection<UserCommentShortDto> getCommentsByUser(@PathVariable Long userId,
                                                             @PositiveOrZero @RequestParam(defaultValue = "0") int from,
                                                             @Positive @RequestParam(defaultValue = "10") int size) {
        return commentService.getCommentsByUser(userId, from, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserCommentShortDto createComment(@PathVariable Long userId,
                                             @Valid @RequestBody NewCommentRequest request) {
        return commentService.createComment(userId, request);
    }

    @PatchMapping("/{commentId}")
    public UserCommentShortDto updateComment(@PathVariable Long userId,
                                             @PathVariable Long commentId,
                                             @Valid @RequestBody UpdateCommentRequest request) {
        return commentService.updateComment(userId, commentId, request);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long userId,
                              @PathVariable Long commentId) {
        commentService.deleteComment(userId, commentId);
    }
}
