package cat.itacademy.s04.s02.n01.fruit.controllers;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.services.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
