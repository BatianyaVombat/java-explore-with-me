package ru.practicum;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
public class StatsController {
    private final StatsService statsService;

    @PostMapping("/hit")
    @ResponseStatus(HttpStatus.CREATED)
    public void createEndpointRequestLog(@RequestBody @Valid EndpointHitDto dto) {
        statsService.createEndpointHit(dto);
    }

    @GetMapping("/stats")
    public Collection<ViewStatsDto> getStatisticByEndpoint(@RequestParam("start") String start,
                                                           @RequestParam("end") String end,
                                                           @RequestParam(required = false) List<String> uris,
                                                           @RequestParam(defaultValue = "false") boolean unique) {
        log.info("start={}, end={}", start, end);
        return statsService.getStats(start, end, uris, unique);
    }
}
