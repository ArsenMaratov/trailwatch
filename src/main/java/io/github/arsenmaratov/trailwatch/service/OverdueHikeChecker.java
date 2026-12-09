package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hike;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OverdueHikeChecker {
    private final HikeService hikeService;

    public OverdueHikeChecker(HikeService hikeService) {
        this.hikeService = hikeService;
    }

    // runs every 60 seconds: every ACTIVE hike past its deadline becomes OVERDUE
    @Scheduled(fixedRate = 60_000)
    public void markOverdueHikes() {
        for (Hike hike : hikeService.getAllOverdue()) {
            hikeService.markHikeOverdue(hike.getId());
        }
    }
}
