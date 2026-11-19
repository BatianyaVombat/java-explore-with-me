package ru.practicum.compilation;

import ru.practicum.event.dto.EventShortDto;

import java.util.List;

public class Compilation {
    private Long id;
    private String title;
    private boolean pinned;
    private List<EventShortDto> events;
}
