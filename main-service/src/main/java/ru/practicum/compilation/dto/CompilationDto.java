package ru.practicum.compilation.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Builder
@Getter
@Setter
public class CompilationDto {
    private Long id;
    private String title;
    private List<Long> events;
    private boolean pinned;
}
