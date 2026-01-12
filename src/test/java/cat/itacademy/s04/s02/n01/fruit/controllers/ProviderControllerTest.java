package cat.itacademy.s04.s02.n01.fruit.controllers;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.DuplicateProviderException;
import cat.itacademy.s04.s02.n01.fruit.services.ProviderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProviderController.class)
@DisplayName("ProviderController - POST /providers Tests")
public class ProviderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProviderService providerService;

    @Test
    void createProvider_WithValidData_ShouldReturn201Created() throws Exception {
        // Arrange
        ProviderRequestDTO request = new ProviderRequestDTO("FrutasDelSur", "España");
        ProviderResponseDTO response = new ProviderResponseDTO(1L, "FrutasDelSur", "España", 0L);

        when(providerService.createProvider(any(ProviderRequestDTO.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("FrutasDelSur"))
                .andExpect(jsonPath("$.Country").value("España"))
                .andExpect(jsonPath("$.fruitsCount").value(0));

        // Verify
        verify(providerService).createProvider(any(ProviderRequestDTO.class));
    }

    @Test
    void createProvider_WithDuplicateName_ShouldReturn409Conflict() throws Exception {
        // Arrange
        ProviderRequestDTO request = new ProviderRequestDTO("FrutasDelSur", "España");

        when(providerService.createProvider(any(ProviderRequestDTO.class)))
                .thenThrow(new DuplicateProviderException("Provider with name 'FrutasDelSur' already exists"));

        // Act & Assert
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Duplicate provider"))
                .andExpect(jsonPath("$.message").value("Provider with name 'FrutasDelSur' already exists"));

        verify(providerService).createProvider(any(ProviderRequestDTO.class));
    }

    @Test
    void createProvider_WithBlankName_ShouldReturn400BadRequest() throws Exception {
        // Arrange
        ProviderRequestDTO request = new ProviderRequestDTO("", "España");

        // Act & Assert
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.name").exists());

        // Verify: NO se debe llamar al servicio si la validación falla
        verify(providerService, never()).createProvider(any());
    }

    @Test
    void createProvider_WithBlankCountry_ShouldReturn400BadRequest() throws Exception {
        // Arrange
        ProviderRequestDTO request = new ProviderRequestDTO("FrutasDelSur", "");

        // Act & Assert
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.country").exists());

        verify(providerService, never()).createProvider(any());
    }

    @Test
    void createProvider_WithNameTooShort_ShouldReturn400BadRequest() throws Exception {
        // Arrange
        ProviderRequestDTO request = new ProviderRequestDTO("A", "España");

        // Act & Assert
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.name").exists());

        verify(providerService, never()).createProvider(any());
    }

    @Test
    void createProvider_WithBothFieldsBlank_ShouldReturn400BadRequest() throws Exception {
        // Arrange
        ProviderRequestDTO request = new ProviderRequestDTO("", "");

        // Act & Assert
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.country").exists());

        verify(providerService, never()).createProvider(any());
    }

    @Test
    @DisplayName("✅ GET /providers - Debe retornar lista vacía cuando no hay proveedores")
    void getAllProviders_WhenNoProviders_ShouldReturn200WithEmptyList() throws Exception {
        // Arrange
        when(providerService.getAllProviders()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/providers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(providerService).getAllProviders();
    }

    @Test
    @DisplayName("✅ GET /providers - Debe retornar lista de proveedores cuando existen")
    void getAllProviders_WhenProvidersExist_ShouldReturn200WithProviderList() throws Exception {
        // Arrange
        ProviderResponseDTO provider1 = new ProviderResponseDTO(1L, "FrutasDelSur", "España", 2L);
        ProviderResponseDTO provider2 = new ProviderResponseDTO(2L, "TropicalFruits", "Colombia", 5L);
        ProviderResponseDTO provider3 = new ProviderResponseDTO(3L, "NordicBerries", "Suecia", 0L);

        when(providerService.getAllProviders()).thenReturn(List.of(provider1, provider2, provider3));

        // Act & Assert
        mockMvc.perform(get("/providers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                // Verificar primer proveedor
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("FrutasDelSur"))
                .andExpect(jsonPath("$[0].Country").value("España"))
                .andExpect(jsonPath("$[0].fruitsCount").value(2))
                // Verificar segundo proveedor
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("TropicalFruits"))
                .andExpect(jsonPath("$[1].Country").value("Colombia"))
                .andExpect(jsonPath("$[1].fruitsCount").value(5))
                // Verificar tercer proveedor
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].name").value("NordicBerries"))
                .andExpect(jsonPath("$[2].Country").value("Suecia"))
                .andExpect(jsonPath("$[2].fruitsCount").value(0));

        verify(providerService).getAllProviders();
    }

    @Test
    @DisplayName("✅ GET /providers - Debe retornar proveedor con conteo correcto de frutas")
    void getAllProviders_ShouldIncludeFruitsCount() throws Exception {
        // Arrange
        ProviderResponseDTO providerWithFruits = new ProviderResponseDTO(
                10L,
                "MegaFrutas",
                "Brasil",
                15L  // 15 frutas asociadas
        );

        when(providerService.getAllProviders()).thenReturn(List.of(providerWithFruits));

        // Act & Assert
        mockMvc.perform(get("/providers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fruitsCount").value(15))
                .andExpect(jsonPath("$[0].fruitsCount").isNumber());

        verify(providerService).getAllProviders();
    }
}
