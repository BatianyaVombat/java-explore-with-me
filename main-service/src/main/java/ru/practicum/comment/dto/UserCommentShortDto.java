package ru.practicum.comment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import ru.practicum.comment.model.ModerateStatus;

import java.time.LocalDateTime;

@Builder
@Getter
public class UserCommentShortDto {
    private Long id;
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedOn;
    private ModerateStatus moderateStatus;
}
