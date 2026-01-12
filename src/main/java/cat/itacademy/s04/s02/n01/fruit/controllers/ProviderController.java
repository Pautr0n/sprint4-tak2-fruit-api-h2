package cat.itacademy.s04.s02.n01.fruit.controllers;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.services.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/providers")
@RequiredArgsConstructor
public class ProviderController {
    private final ProviderService providerService;

    /**
     * Crea un nuevo proveedor en el sistema.
     *
     * POST /providers
     *
     * @param request DTO con los datos del proveedor (name, country)
     * @return ResponseEntity con ProviderResponseDTO y HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<ProviderResponseDTO> createProvider(@Valid @RequestBody ProviderRequestDTO request) {
        ProviderResponseDTO createdProvider = providerService.createProvider(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProvider);
    }

    /**
     * Obtiene todos los proveedores registrados en el sistema.
     *
     * GET /providers
     *
     * @return ResponseEntity con lista de ProviderResponseDTO y HTTP 200 OK
     */
    @GetMapping
    public ResponseEntity<List<ProviderResponseDTO>> getAllProviders() {
        List<ProviderResponseDTO> providers = providerService.getAllProviders();
        return ResponseEntity.ok(providers);
    }

    /**
     * Actualiza los datos de un proveedor existente.
     *
     * PUT /providers/{id}
     *
     * @param id ID del proveedor a actualizar
     * @param request DTO con los nuevos datos (name, country)
     * @return ResponseEntity con ProviderResponseDTO actualizado y HTTP 200 OK
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProviderResponseDTO> updateProvider(
            @PathVariable Long id,
            @Valid @RequestBody ProviderRequestDTO request) {
        ProviderResponseDTO updatedProvider = providerService.updateProvider(id, request);
        return ResponseEntity.ok(updatedProvider);
    }

    /**
     * Elimina un proveedor del sistema.
     * Solo se permite si el proveedor no tiene frutas asociadas.
     *
     * DELETE /providers/{id}
     *
     * @param id ID del proveedor a eliminar
     * @return ResponseEntity vacío con HTTP 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProvider(@PathVariable Long id) {
        providerService.deleteProvider(id);
        return ResponseEntity.noContent().build();
    }

}
