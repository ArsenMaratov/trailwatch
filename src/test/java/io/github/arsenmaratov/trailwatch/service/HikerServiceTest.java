package io.github.arsenmaratov.trailwatch.service;

import io.github.arsenmaratov.trailwatch.exception.BusinessException;
import io.github.arsenmaratov.trailwatch.model.Hiker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertThrows(BusinessException.class, () -> hikerService.getHiker(-1L));
    }

    @Test
    void createHiker_sameChatIdTwice_throws() {
        hikerService.createHiker("Arsen", 1000L);

        assertThrows(BusinessException.class, () -> hikerService.createHiker("Arsen again", 1000L));
    }

    @Test
    void findHikerByChatId_unknownChat_isEmpty() {
        assertTrue(hikerService.findHikerByChatId(-1L).isEmpty());
    }

    @Test
    void createHiker_blankName_throws() {
        assertThrows(BusinessException.class, () -> hikerService.createHiker("  ", 1000L));
    }

    @Test
    void createHiker_nameLongerThan40_throws() {
        assertThrows(BusinessException.class, () -> hikerService.createHiker("A".repeat(41), 1000L));
    }

    @Test
    void createHiker_nameOf40_isAllowed() {
        assertEquals(40, hikerService.createHiker("A".repeat(40), 1000L).getName().length());
    }
}
