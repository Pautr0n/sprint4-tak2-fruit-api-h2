package cat.itacademy.s04.s02.n01.fruit.controllers;


import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.services.FruitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController

@RequestMapping("/fruits")

@RequiredArgsConstructor
public class FruitController {

    private final FruitService service;

    @PostMapping

    public ResponseEntity<FruitResponseDTO> createFruit(@Valid @RequestBody FruitRequestDTO request) {
        FruitResponseDTO createdFruit = service.createFruit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFruit);
    }

    @GetMapping
    public ResponseEntity<List<FruitResponseDTO>> getAllFruits(@RequestParam(required = false) Long providerId) {
        if (providerId != null) {
            return ResponseEntity.ok(service.getFruitsByProviderId(providerId));
        }
        return ResponseEntity.ok(service.getAllFruits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FruitResponseDTO> getFruitById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getFruitById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FruitResponseDTO> updateFruit(@PathVariable Long id, @Valid @RequestBody FruitRequestDTO request) {
        FruitResponseDTO updateFruit = service.updateFruit(id, request);
        return ResponseEntity.ok(updateFruit);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFruit(@PathVariable Long id) {
        service.deleteFruit(id);
        return ResponseEntity.noContent().build();
    }


}
