package ru.practicum.compilation.dto;

import lombok.experimental.UtilityClass;
import ru.practicum.compilation.Compilation;
import ru.practicum.event.dto.EventMapper;
import ru.practicum.event.dto.EventShortDto;

import java.util.List;

@UtilityClass
public class CompilationMapper {
    public CompilationDto toDto(Compilation compilation) {
        List<EventShortDto> events = compilation.getEvents().stream()
                .map(EventMapper::toShortDto)
                .toList();

        return CompilationDto.builder()
                .id(compilation.getId())
                .title(compilation.getTitle())
                .pinned(compilation.isPinned())
                .events(events)
                .build();
    }
}
