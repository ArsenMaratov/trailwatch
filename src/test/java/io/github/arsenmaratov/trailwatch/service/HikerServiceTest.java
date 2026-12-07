package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HikerServiceTest {

    private HikerService hikerService;

    @BeforeEach
    void setUp() {
        hikerService = new HikerService();
    }

    @Test
    void getHiker_existingId_returnsSameHiker() {
        Hiker arsen = hikerService.createHiker("Arsen", 1000L);

        assertSame(arsen, hikerService.getHiker(arsen.getId()));
    }

    @Test
    void getHiker_unknownId_throws() {
        assertThrows(IllegalArgumentException.class, () -> hikerService.getHiker(99L));
    }
}
