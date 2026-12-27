package ru.practicum.request;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.request.model.Request;
import ru.practicum.request.model.RequestStatus;

import java.util.Collection;
import java.util.List;

public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findAllByRequester(Long userId);

    boolean existsByRequesterAndEvent(Long userId, Long eventId);

    long countByEventAndStatus(Long eventId, RequestStatus status);

    List<Request> findAllByEvent(Long eventId);

    List<Request> findAllByIdInAndEvent(Collection<Long> requestIds, Long eventId);

    List<Request> findAllByEventAndStatus(Long eventId, RequestStatus status);

    boolean existsByRequesterAndEventAndStatus(Long requester, Long event, RequestStatus status);
}
