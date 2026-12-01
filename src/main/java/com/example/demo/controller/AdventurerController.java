package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.entities.Adventurer;
import com.example.demo.model.entities.Mage;
import com.example.demo.model.entities.Warrior;
import com.example.demo.service.AdventurerService;

@RestController
@RequestMapping("/adventurer")
public class AdventurerController {

    public record CreateAdventurerRequest(String name, int coins, String characterClass) {}

    private final AdventurerService adventurerService;

    public AdventurerController(AdventurerService adventurerService) {
        this.adventurerService = adventurerService;
    }

    @GetMapping("/status")
    public ResponseEntity<Adventurer> getStatus() {
        return ResponseEntity.ok(adventurerService.getActiveAdventurer());
    }

    @GetMapping
    public ResponseEntity<List<Adventurer>> getAllAdventurers() {
        return ResponseEntity.ok(adventurerService.findAll());
    }

    @GetMapping("/alive")
    public ResponseEntity<List<Adventurer>> getAliveAdventurers() {
        return ResponseEntity.ok(adventurerService.findAliveAdventurers());
    }

    @GetMapping("/{name}")
    public ResponseEntity<Adventurer> getByName(@PathVariable String name) {
        return ResponseEntity.ok(adventurerService.findByName(name));
    }

    @PostMapping
    public ResponseEntity<Adventurer> createAdventurer(@RequestBody CreateAdventurerRequest request) {
        Adventurer adventurer = buildAdventurer(request);
        return ResponseEntity.ok(adventurerService.registerAdventurer(adventurer));
    }

    private Adventurer buildAdventurer(CreateAdventurerRequest request) {
        String characterClass = request.characterClass() == null
                ? "ADVENTURER"
                : request.characterClass().trim().toUpperCase();

        return switch (characterClass) {
            case "ADVENTURER" -> new Adventurer(request.name(), request.coins());
            case "WARRIOR" -> new Warrior(request.name(), request.coins());
            case "MAGE" -> new Mage(request.name(), request.coins());
            default -> throw new IllegalArgumentException(
                    "Invalid characterClass '" + request.characterClass()
                            + "'. Use ADVENTURER, WARRIOR or MAGE.");
        };
    }

    @PostMapping("/select/{name}")
    public ResponseEntity<Adventurer> selectActive(@PathVariable String name) {
        return ResponseEntity.ok(adventurerService.selectActiveAdventurer(name));
    }
}
