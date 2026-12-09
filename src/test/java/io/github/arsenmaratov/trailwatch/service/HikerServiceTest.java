package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class HikerServiceTest {

    @Autowired
    private HikerService hikerService;

    @Test
    void createHiker_validData_savesWithGeneratedId() {
        Hiker arsen = hikerService.createHiker("Arsen", 1000L);

        assertNotNull(arsen.getId());
        assertEquals("Arsen", hikerService.getHiker(arsen.getId()).getName());
        assertEquals(1000L, hikerService.getHiker(arsen.getId()).getTelegramChatId());
    }

    @Test
    void getHiker_unknownId_throws() {
        assertThrows(IllegalArgumentException.class, () -> hikerService.getHiker(-1L));
    }
}
