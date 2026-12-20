package ru.practicum.comment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.comment.CommentService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user/comments")
public class CommentPublicController {
    private final CommentService commentService;
}
