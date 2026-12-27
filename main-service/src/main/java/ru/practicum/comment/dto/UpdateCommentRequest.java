package ru.practicum.comment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCommentRequest {
    @NotBlank
    private String description;
}
