package ru.practicum.comment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import ru.practicum.comment.model.ModerateStatus;

@Builder
@Getter
public class ModerateCommentRequest {
    @NotNull
    private ModerateStatus moderateStatus;
}
