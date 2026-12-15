package ru.practicum.compilation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.compilation.dto.CompilationDto;
import ru.practicum.compilation.dto.CompilationMapper;
import ru.practicum.compilation.dto.NewCompilationDto;
import ru.practicum.compilation.dto.UpdateCompilationRequest;
import ru.practicum.event.EventRepository;
import ru.practicum.event.model.Event;
import ru.practicum.exception.NotFoundException;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompilationService {
    private final CompilationRepository compilationRep;
    private final EventRepository eventRep;

    @Transactional
    public Collection<CompilationDto> getAllCompilations(Boolean pinned, int from, int size) {
        List<Compilation> compilations = compilationRep.findAll().stream()
                .filter(comp -> pinned == null || comp.isPinned() == pinned)
                .skip(from)
                .limit(size)
                .toList();

        if (compilations.isEmpty()) {
            return List.of();
        }

        return compilations.stream()
                .map(CompilationMapper::toDto)
                .toList();
    }

    public CompilationDto getCompilationById(Long compId) {
        Compilation compilation = compilationRep.findById(compId)
                .orElseThrow(() -> new NotFoundException("Подборки событий с id = " + compId + " не найдено."));

        return CompilationMapper.toDto(compilation);
    }

    public CompilationDto createCompilation(NewCompilationDto request) {
        List<Event> events = (request.getEvents() == null || request.getEvents().isEmpty())
                ? List.of()
                : eventRep.findAllByIdIn(request.getEvents());

        Compilation newCompilation = Compilation.builder()
                .events(events)
                .pinned(request.isPinned())
                .title(request.getTitle())
                .build();

        return CompilationMapper.toDto(compilationRep.save(newCompilation));
    }

    public CompilationDto updateCompilation(Long compId, UpdateCompilationRequest request) {
        Compilation updCompilation = compilationRep.findById(compId)
                .orElseThrow(() -> new NotFoundException("Подборки событий с id = " + compId + " не найдено."));

        if (request.getEvents() != null) {
            List<Event> events = eventRep.findAllByIdIn(request.getEvents());
            updCompilation.setEvents(events);
        }

        if (request.getTitle() != null) {
            updCompilation.setTitle(request.getTitle());
        }

        if (request.getPinned() != null) {
            updCompilation.setPinned(request.getPinned());
        }

        return CompilationMapper.toDto(compilationRep.save(updCompilation));
    }

    public void deleteCompilation(Long compId) {
        Compilation deletedCompilation = compilationRep.findById(compId)
                .orElseThrow(() -> new NotFoundException("Подборка событий с id = " + compId + " не найдена"));

        compilationRep.delete(deletedCompilation);
    }
}
