package io.github.arsenmaratov.trailwatch.repository;

import io.github.arsenmaratov.trailwatch.model.Hike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HikeRepository extends JpaRepository<Hike, Long> {
    List<Hike> findByStatusAndDeadlineBefore(Hike.Status status, Instant now);

    // true if this hiker has a hike in one of these statuses
    boolean existsByHikerIdAndStatusIn(Long hikerId, Collection<Hike.Status> statuses);

    // the newest hike of this hiker in one of these statuses
    Optional<Hike> findFirstByHikerIdAndStatusInOrderByIdDesc(Long hikerId, Collection<Hike.Status> statuses);
}
