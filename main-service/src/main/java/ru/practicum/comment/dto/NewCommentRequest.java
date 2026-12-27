package ru.practicum.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NewCommentRequest {
    @NotNull
    private Long eventId;

    @NotBlank
    @Size(min = 20, max = 7000)
    private String description;
}
