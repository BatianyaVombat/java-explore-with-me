package ru.practicum.comment.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.comment.CommentService;
import ru.practicum.comment.dto.CommentFullDto;
import ru.practicum.comment.dto.ModerateCommentRequest;
import ru.practicum.comment.model.ModerateStatus;

import java.util.ArrayList;
import java.util.Collection;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/admin/comments")
public class AdminCommentController {
    private final CommentService commentService;

    @GetMapping
    public Collection<CommentFullDto> getCommentsByAdmin(@RequestParam(required = false) ArrayList<ModerateStatus> statuses,
                                                           @RequestParam(required = false) Long authorId,
                                                           @RequestParam(required = false) Long eventId,
                                                           @RequestParam(required = false) String rangeStart,
                                                           @RequestParam(required = false) String rangeEnd,
                                                           @PositiveOrZero @RequestParam(defaultValue = "0") int from,
                                                           @Positive @RequestParam(defaultValue = "10") int size) {
        return commentService.getCommentsByAdmin(statuses, authorId, eventId, rangeStart, rangeEnd, from, size);
    }

    @PatchMapping("/{commentId}")
    public CommentFullDto moderateCommentByAdmin(@PathVariable Long commentId,
                                                 @Valid @RequestBody ModerateCommentRequest request) {
        return commentService.moderateCommentByAdmin(commentId, request);
    }
}
