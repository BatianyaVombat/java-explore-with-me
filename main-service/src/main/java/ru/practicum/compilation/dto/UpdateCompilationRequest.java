package ru.practicum.compilation.dto;

import java.util.List;

public class UpdateCompilationRequest {
    private String title;
    private List<Long> events;
    private boolean pinned;
}
