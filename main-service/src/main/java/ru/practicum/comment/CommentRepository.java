package ru.practicum.comment;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.comment.model.Comment;
import ru.practicum.comment.model.ModerateStatus;

import java.util.Collection;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findAllByEventIdAndModerateStatusIn(Long eventId, Collection<ModerateStatus> statuses);

    List<Comment> findAllByCommentatorId(Long commentatorId);

    List<Comment> findAllByEventId(Long eventId);

    List<Comment> findAllByModerateStatusIn(Collection<ModerateStatus> statuses);
}
