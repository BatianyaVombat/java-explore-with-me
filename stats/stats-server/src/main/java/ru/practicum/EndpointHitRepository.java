package ru.practicum;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.dto.EndpointHit;

import java.time.LocalDateTime;
import java.util.List;

public interface EndpointHitRepository extends JpaRepository<EndpointHit, Long> {
    List<EndpointHit> findAllByTimestampBetween(LocalDateTime start, LocalDateTime end);
}
