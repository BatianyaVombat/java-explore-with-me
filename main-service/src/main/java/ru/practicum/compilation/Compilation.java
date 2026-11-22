package ru.practicum.compilation;

import lombok.*;
import ru.practicum.event.dto.EventShortDto;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Compilation {
    private Long id;
    private String title;
    private boolean pinned;
    private List<EventShortDto> events;
}
