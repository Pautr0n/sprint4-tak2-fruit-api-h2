package cat.itacademy.s04.s02.n01.fruit.controllers;


import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.services.FruitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Indica que esta clase es un controlador REST (los métodos devuelven JSON)
@RestController
// Prefijo común para todos los endpoints de esta clase: /fruits
@RequestMapping("/fruits")
// Genera un constructor con todos los campos final e inyecta FruitService automáticamente
@RequiredArgsConstructor
public class FruitController {

    private final FruitService service;

    // Indica que este método se ejecuta cuando llega una petición HTTP POST a /fruits
    @PostMapping
    // @Valid activa las validaciones Bean Validation sobre FruitRequestDTO
    // @RequestBody indica que el JSON del cuerpo se convierte a FruitRequestDTO
    public ResponseEntity<FruitResponseDTO> createFruit(@Valid @RequestBody FruitRequestDTO request) {
        // Llama al servicio para crear la fruta a partir del DTO de entrada
        FruitResponseDTO createdFruit = service.createFruit(request);
        // Devuelve HTTP 201 Created con el DTO de respuesta en el cuerpo
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFruit);
    }

    @GetMapping
    public ResponseEntity<List<FruitResponseDTO>> getAllFruits(
            @RequestParam(required = false) Long providerId) {
        if (providerId != null) {
            return ResponseEntity.ok(service.getFruitsByProviderId(providerId));
        }
        return ResponseEntity.ok(service.getAllFruits());
    }

    // Indica que este método responde a GET /fruits/{id}
    @GetMapping("/{id}")
    // @PathVariable vincula el valor {id} de la URL con el parámetro Long id
    public ResponseEntity<FruitResponseDTO> getFruitById(@PathVariable Long id){
        return ResponseEntity.ok(service.getFruitById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FruitResponseDTO> updateFruit(
            @PathVariable Long id,
            @Valid @RequestBody FruitRequestDTO request){
        FruitResponseDTO updateFruit = service.updateFruit(id,request);
        return ResponseEntity.ok(updateFruit);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFruit(@PathVariable Long id){
        service.deleteFruit(id);
        // Devuelve HTTP 204 No Content (sin cuerpo de respuesta)
        return ResponseEntity.noContent().build();
    }


}
