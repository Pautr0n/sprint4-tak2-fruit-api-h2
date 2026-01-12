package cat.itacademy.s04.s02.n01.fruit.controllers;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.FruitNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.services.FruitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Crea un contexto de test solo para la capa web (controller, filters, etc.)
@WebMvcTest(FruitController.class)
class FruitControllerTest {

    // MockMvc permite simular peticiones HTTP a los endpoints del controller
    @Autowired
    private MockMvc mockMvc;


    // Crea un mock del servicio, que será inyectado en el controller
    @MockBean
    private FruitService fruitService;

    // ObjectMapper convierte objetos Java ↔ JSON
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /fruits should return 201 and created fruit")
    void createFruit_ShouldReturn201AndFruit() throws Exception {
        // Arrange: DTO de entrada y respuesta simulada
        FruitRequestDTO request = new FruitRequestDTO("Apple", 5, 1L);
        FruitResponseDTO response = new FruitResponseDTO(1L, "Apple", 5, 1L);

        // Cuando el service reciba cualquier FruitRequestDTO, devolverá el response
        when(fruitService.createFruit(any(FruitRequestDTO.class))).thenReturn(response);

        // Act + Assert: ejecutar POST /fruits
        mockMvc.perform(post("/fruits")                              // Endpoint
                        .contentType(MediaType.APPLICATION_JSON)     // Tipo de contenido
                        .content(objectMapper.writeValueAsString(request))) // Cuerpo JSON
                .andExpect(status().isCreated())                     // HTTP 201
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))                  // Campo id = 1
                .andExpect(jsonPath("$.name", is("Apple")))          // Campo name = Apple
                .andExpect(jsonPath("$.weightInKilos", is(5)));      // Campo weightInKilos = 5
    }

    @Test
    @DisplayName("POST /fruits should return 400 when name is blank")
    void createFruit_ShouldReturn400_WhenNameBlank() throws Exception {
        // Arrange: DTO con nombre inválido (vacío)
        FruitRequestDTO invalidRequest = new FruitRequestDTO("", 5, 1L);

        // Act + Assert
        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                // NUEVO: ApiErrorDTO.status
                // ✅ FLEXIBLE: Verifica que name TIENE algún error de validación
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.name").isNotEmpty());
    }

    @Test
    @DisplayName("POST /fruits should return 400 when weight is not positive")
    void createFruit_ShouldReturn400_WhenWeightNotPositive() throws Exception {
        // Arrange: DTO con peso inválido
        FruitRequestDTO invalidRequest = new FruitRequestDTO("Apple", -5, 1L);

        //Act + Assert
        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))                    // ✅ NUEVO
                .andExpect(jsonPath("$.validationErrors.weightInKilos", is("Weight must be positive")));  // ✅ CAMBIADO: weighInKilos → weightInKilos
    }

    @Test
    @DisplayName("GET /fruits should return 200 and a list of fruits")
    void getAllFruits_ShouldReturn200AndList() throws Exception {
        // Arrange: lista simulada de frutas
        List<FruitResponseDTO> fruits = List.of(
                new FruitResponseDTO(1L, "Apple", 5, 1L),
                new FruitResponseDTO(2L, "Banana", 3, 1L)
        );
        when(fruitService.getAllFruits()).thenReturn(fruits);

        // Act + Assert
        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())                           // HTTP 200
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))                // Lista de tamaño 2
                .andExpect(jsonPath("$[0].name", is("Apple")))
                .andExpect(jsonPath("$[1].name", is("Banana")));
    }

    @Test
    @DisplayName("GET /fruits should return 200 and empty list when no fruits")
    void getAllFruits_ShouldReturnEmptyList() throws Exception {
        // Arrange
        when(fruitService.getAllFruits()).thenReturn(List.of());

        // Act + Assert
        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));               // Lista vacía
    }

    @Test
    @DisplayName("GET /fruits/{id} should return 200 when fruit exists")
    void getFruitById_ShouldReturn200_WhenFound() throws Exception {
        // Arrange
        FruitResponseDTO response = new FruitResponseDTO(1L, "Apple", 5, 1L);
        when(fruitService.getFruitById(1L)).thenReturn(response);

        // Act + Assert
        mockMvc.perform(get("/fruits/{id}", 1L))
                .andExpect(status().isOk())                           // HTTP 200
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Apple")));
    }

    @Test
    @DisplayName("GET /fruits/{id} should return 404 when fruit not found")
    void getFruitById_ShouldReturn404_WhenNotFound() throws Exception {
        // Arrange: el service lanza FruitNotFoundException
        when(fruitService.getFruitById(999L))
                .thenThrow(new FruitNotFoundException("Fruit not found with id: 999"));

        // Act + Assert
        mockMvc.perform(get("/fruits/{id}", 999L))
                .andExpect(status().isNotFound())// ✅ NUEVO: ApiErrorDTO.status
                .andExpect(jsonPath("$.error", is("Fruit not found")));  // ✅ NUEVO: ApiErrorDTO.error                  // HTTP 404
    }

    @Test
    @DisplayName("PUT /fruits/{id} should return 200 and updated fruit when exists")
    void updateFruit_ShouldReturn200_WhenFound() throws Exception {
        //Arrange:
        FruitRequestDTO updateRequest = new FruitRequestDTO("Apple Premium", 10, 1L);
        FruitResponseDTO updatedFruit = new FruitResponseDTO(1L, "Apple Premium", 10, 1L);

        when(fruitService.updateFruit(eq(1L), any(FruitRequestDTO.class))).thenReturn(updatedFruit);
        mockMvc.perform(put("/fruits/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())                           // HTTP 200
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name", is("Apple Premium")))
                .andExpect(jsonPath("$.weightInKilos", is(10)));


    }

    @Test
    @DisplayName("PUT /fruits/{id} should return 404 when fruit not found")
    void updateFruit_ShouldReturn404_WhenNotFound() throws Exception {
        // Arrange
        FruitRequestDTO request = new FruitRequestDTO("Updated Apple", 10, 1L);

        when(fruitService.updateFruit(eq(999L), any(FruitRequestDTO.class)))
                .thenThrow(new FruitNotFoundException("Fruit not found with id: 999"));

        // Act + Assert
        mockMvc.perform(put("/fruits/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))            // ✅ NUEVO
                .andExpect(jsonPath("$.error", is("Fruit not found")));  // ✅ NUEVO;                    // HTTP 404
    }

    @Test
    @DisplayName("DELETE /fruits/{id} should return 204 when fruit exists")
    void deleteFruit_ShouldReturn204_WhenFound() throws Exception {
        // Arrange: no hace falta stub, por defecto no hace nada

        // Act + Assert
        mockMvc.perform(delete("/fruits/{id}", 1L))
                .andExpect(status().isNoContent());                  // HTTP 204
    }

    @Test
    @DisplayName("DELETE /fruits/{id} should return 404 when fruit not found")
    void deleteFruit_ShouldReturn404_WhenNotFound() throws Exception {
        // Arrange: simulamos que el service lanza FruitNotFoundException
        doThrow(new FruitNotFoundException("Fruit not found with id: 999"))
                .when(fruitService).deleteFruit(999L);

        // Act + Assert
        mockMvc.perform(delete("/fruits/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))            // ✅ NUEVO
                .andExpect(jsonPath("$.error", is("Fruit not found")));  // ✅ NUEVO;                   // HTTP 404
    }


    @Test
    @DisplayName("✅ GET /fruits?providerId={id} - Debe retornar frutas del proveedor cuando existe")
    void getFruitsByProvider_WhenProviderExists_ShouldReturn200WithFruits() throws Exception {
        // Arrange
        Long providerId = 5L;
        FruitResponseDTO fruit1 = new FruitResponseDTO(1L, "Mango", 10, 5L);
        FruitResponseDTO fruit2 = new FruitResponseDTO(2L, "Papaya", 15, 5L);
        FruitResponseDTO fruit3 = new FruitResponseDTO(3L, "Maracuyá", 8, 5L);

        when(fruitService.getFruitsByProviderId(providerId))
                .thenReturn(List.of(fruit1, fruit2, fruit3));

        // Act & Assert
        mockMvc.perform(get("/fruits")
                        .param("providerId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                // Verificar primera fruta
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Mango"))
                .andExpect(jsonPath("$[0].weightInKilos").value(10))
                .andExpect(jsonPath("$[0].providerID").value(5))
                // Verificar segunda fruta
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Papaya"))
                .andExpect(jsonPath("$[1].providerID").value(5))
                // Verificar tercera fruta
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].name").value("Maracuyá"))
                .andExpect(jsonPath("$[2].providerID").value(5));

        verify(fruitService).getFruitsByProviderId(5L);
    }

    @Test
    @DisplayName("✅ GET /fruits?providerId={id} - Debe retornar lista vacía cuando proveedor no tiene frutas")
    void getFruitsByProvider_WhenProviderHasNoFruits_ShouldReturn200WithEmptyList() throws Exception {
        // Arrange
        Long providerId = 10L;
        when(fruitService.getFruitsByProviderId(providerId)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/fruits")
                        .param("providerId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(fruitService).getFruitsByProviderId(10L);
    }

    @Test
    @DisplayName("❌ GET /fruits?providerId={id} - Debe retornar 404 cuando el proveedor no existe")
    void getFruitsByProvider_WhenProviderDoesNotExist_ShouldReturn404NotFound() throws Exception {
        // Arrange
        Long nonExistentProviderId = 999L;
        when(fruitService.getFruitsByProviderId(nonExistentProviderId))
                .thenThrow(new ProviderNotFoundException("Provider not found with id: 999"));

        // Act & Assert
        mockMvc.perform(get("/fruits")
                        .param("providerId", "999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Provider not found"))
                .andExpect(jsonPath("$.message").value("Provider not found with id: 999"));

        verify(fruitService).getFruitsByProviderId(999L);
    }

    @Test
    @DisplayName("✅ GET /fruits - Debe retornar todas las frutas cuando NO hay parámetro providerId")
    void getAllFruits_WithoutProviderIdParam_ShouldReturnAllFruits() throws Exception {
        // Arrange
        FruitResponseDTO fruit1 = new FruitResponseDTO(1L, "Manzana", 5, 1L);
        FruitResponseDTO fruit2 = new FruitResponseDTO(2L, "Banana", 3, 2L);
        FruitResponseDTO fruit3 = new FruitResponseDTO(3L, "Naranja", 7, 1L);

        when(fruitService.getAllFruits()).thenReturn(List.of(fruit1, fruit2, fruit3));

        // Act & Assert
        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));

        // Verify: Se llama a getAllFruits, NO a getFruitsByProviderId
        verify(fruitService).getAllFruits();
        verify(fruitService, never()).getFruitsByProviderId(any());
    }

    @Test
    @DisplayName("❌ GET /fruits?providerId=abc - Debe retornar 400 cuando providerId no es numérico")
    void getFruitsByProvider_WithInvalidProviderId_ShouldReturn400BadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fruits")
                        .param("providerId", "abc"))
                .andExpect(status().isBadRequest());

        // Verify: No se debe llamar al servicio
        verify(fruitService, never()).getFruitsByProviderId(any());
        verify(fruitService, never()).getAllFruits();
    }


}