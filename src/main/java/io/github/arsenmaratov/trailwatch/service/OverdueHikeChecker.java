package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hike;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OverdueHikeChecker {
    private static final Logger log = LoggerFactory.getLogger(OverdueHikeChecker.class);
    private final HikeService hikeService;

    public OverdueHikeChecker(HikeService hikeService) {
        this.hikeService = hikeService;
    }

    // runs every 60 seconds: every ACTIVE hike past its deadline becomes OVERDUE
    @Scheduled(fixedRate = 60_000)
    public void markOverdueHikes() {
        for (Hike hike : hikeService.getAllOverdue()) {
            // one broken hike must not stop the others; the next run tries it again
            try {
                hikeService.markHikeOverdue(hike.getId());
            } catch (Exception e) {
                log.error("Could not mark hike {} overdue", hike.getId(), e);
            }
        }
    }
}
