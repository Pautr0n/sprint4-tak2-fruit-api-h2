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
    @DisplayName("✅ POST /providers - Debe crear proveedor y retornar 201 Created")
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
    @DisplayName("❌ POST /providers - Debe retornar 409 Conflict cuando el nombre ya existe")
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
    @DisplayName("❌ POST /providers - Debe retornar 400 Bad Request cuando el nombre está vacío")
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
    @DisplayName("❌ POST /providers - Debe retornar 400 Bad Request cuando el país está vacío")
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
    @DisplayName("❌ POST /providers - Debe retornar 400 Bad Request cuando el nombre es demasiado corto")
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
    @DisplayName("❌ POST /providers - Debe retornar 400 Bad Request cuando ambos campos están vacíos")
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
}
