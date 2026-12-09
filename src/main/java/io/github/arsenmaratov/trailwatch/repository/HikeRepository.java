package io.github.arsenmaratov.trailwatch.repository;

import io.github.arsenmaratov.trailwatch.model.Hike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface HikeRepository extends JpaRepository<Hike, Long> {
    List<Hike> findByStatusAndDeadlineBefore(Hike.Status status, Instant now);
}
