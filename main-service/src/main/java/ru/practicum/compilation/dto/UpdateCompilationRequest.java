package ru.practicum.compilation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCompilationRequest {
    @NotNull
    @NotBlank
    @Size(min = 1, max = 50)
    private String title;
    private List<Long> events;
    private Boolean pinned;
}
