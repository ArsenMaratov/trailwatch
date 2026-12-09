package io.github.arsenmaratov.trailwatch.repository;

import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HikerRepository extends JpaRepository<Hiker, Long> {
}
