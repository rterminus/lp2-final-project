package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.example.demo.controller.AdventurerController.CreateAdventurerRequest;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.model.entities.Adventurer;
import com.example.demo.model.entities.Mage;
import com.example.demo.model.entities.Warrior;
import com.example.demo.service.AdventurerService;
import com.example.demo.service.CombatService;
import com.example.demo.service.EnemyService;

class AdventurerControllerTest {

    private AdventurerService adventurerService;
    private AdventurerController controller;

    @BeforeEach
    void setUp() {
        adventurerService = new AdventurerService();
        controller = new AdventurerController(adventurerService);
    }

    @Test
    void createsWarrior() {
        ResponseEntity<Adventurer> response = controller
                .createAdventurer(new CreateAdventurerRequest("Conan", 0, "WARRIOR"));

        assertEquals(200, response.getStatusCode().value());
        assertInstanceOf(Warrior.class, response.getBody());
    }

    @Test
    void createsMage() {
        ResponseEntity<Adventurer> response = controller
                .createAdventurer(new CreateAdventurerRequest("Merlin", 0, "MAGE"));

        assertInstanceOf(Mage.class, response.getBody());
    }

    @Test
    void classIsCaseInsensitive() {
        ResponseEntity<Adventurer> response = controller
                .createAdventurer(new CreateAdventurerRequest("Conan", 0, "warrior"));

        assertInstanceOf(Warrior.class, response.getBody());
    }

    @Test
    void missingClassCreatesBaseAdventurer() {
        ResponseEntity<Adventurer> response = controller
                .createAdventurer(new CreateAdventurerRequest("Hero", 0, null));

        assertEquals(Adventurer.class, response.getBody().getClass());
    }

    @Test
    void invalidClassIsRejectedWithBadRequest() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.createAdventurer(new CreateAdventurerRequest("Hero", 0, "DRAGON")));

        // O GlobalExceptionHandler transforma essa exceção em HTTP 400
        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = new GlobalExceptionHandler()
                .handleIllegalArgument(ex);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void createdAdventurerBecomesActive() {
        controller.createAdventurer(new CreateAdventurerRequest("Conan", 0, "WARRIOR"));

        assertEquals("Conan", adventurerService.getActiveAdventurer().getName());
    }

    @Test
    void eachClassDealsDifferentDamageThroughTheApiFlow() {
        CombatService combat = new CombatService(adventurerService, new EnemyService());

        controller.createAdventurer(new CreateAdventurerRequest("Conan", 0, "WARRIOR"));
        assertTrue(combat.executeTurn().contains("dealt 15 damage"));

        controller.createAdventurer(new CreateAdventurerRequest("Merlin", 0, "MAGE"));
        assertTrue(combat.executeTurn().contains("dealt 25 damage"));

        controller.selectActive("Arthur");
        assertTrue(combat.executeTurn().contains("dealt 10 damage"));
    }
}
