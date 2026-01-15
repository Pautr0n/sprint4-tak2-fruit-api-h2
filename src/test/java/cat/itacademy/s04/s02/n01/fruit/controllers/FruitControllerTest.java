package cat.itacademy.s04.s02.n01.fruit.controllers;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.FruitNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.services.FruitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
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

@WebMvcTest(FruitController.class)
class FruitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FruitService fruitService;


    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createFruit_ShouldReturn201AndFruit() throws Exception {
        FruitRequestDTO request = new FruitRequestDTO("Apple", 5, 1L);
        FruitResponseDTO response = new FruitResponseDTO(1L, "Apple", 5, 1L);

        when(fruitService.createFruit(any(FruitRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Apple")))
                .andExpect(jsonPath("$.weightInKilos", is(5)));
    }

    @Test
    void createFruit_ShouldReturn400_WhenNameBlank() throws Exception {
        FruitRequestDTO invalidRequest = new FruitRequestDTO("", 5, 1L);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.name").isNotEmpty());
    }

    @Test
    void createFruit_ShouldReturn400_WhenWeightNotPositive() throws Exception {
        FruitRequestDTO invalidRequest = new FruitRequestDTO("Apple", -5, 1L);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.validationErrors.weightInKilos", is("Weight must be positive")));
    }

    @Test
    void getAllFruits_ShouldReturn200AndList() throws Exception {
        List<FruitResponseDTO> fruits = List.of(
                new FruitResponseDTO(1L, "Apple", 5, 1L),
                new FruitResponseDTO(2L, "Banana", 3, 1L)
        );
        when(fruitService.getAllFruits()).thenReturn(fruits);

        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Apple")))
                .andExpect(jsonPath("$[1].name", is("Banana")));
    }

    @Test
    void getAllFruits_ShouldReturnEmptyList() throws Exception {

        when(fruitService.getAllFruits()).thenReturn(List.of());

        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getFruitById_ShouldReturn200_WhenFound() throws Exception {

        FruitResponseDTO response = new FruitResponseDTO(1L, "Apple", 5, 1L);
        when(fruitService.getFruitById(1L)).thenReturn(response);


        mockMvc.perform(get("/fruits/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Apple")));
    }

    @Test
    void getFruitById_ShouldReturn404_WhenNotFound() throws Exception {

        when(fruitService.getFruitById(999L))
                .thenThrow(new FruitNotFoundException("Fruit not found with id: 999"));


        mockMvc.perform(get("/fruits/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Fruit not found")));
    }

    @Test
    void updateFruit_ShouldReturn200_WhenFound() throws Exception {

        FruitRequestDTO updateRequest = new FruitRequestDTO("Apple Premium", 10, 1L);
        FruitResponseDTO updatedFruit = new FruitResponseDTO(1L, "Apple Premium", 10, 1L);

        when(fruitService.updateFruit(eq(1L), any(FruitRequestDTO.class))).thenReturn(updatedFruit);
        mockMvc.perform(put("/fruits/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name", is("Apple Premium")))
                .andExpect(jsonPath("$.weightInKilos", is(10)));


    }

    @Test
    void updateFruit_ShouldReturn404_WhenNotFound() throws Exception {

        FruitRequestDTO request = new FruitRequestDTO("Updated Apple", 10, 1L);

        when(fruitService.updateFruit(eq(999L), any(FruitRequestDTO.class)))
                .thenThrow(new FruitNotFoundException("Fruit not found with id: 999"));


        mockMvc.perform(put("/fruits/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Fruit not found")));
    }

    @Test
    void deleteFruit_ShouldReturn204_WhenFound() throws Exception {

        mockMvc.perform(delete("/fruits/{id}", 1L))
                .andExpect(status().isNoContent());                  // HTTP 204
    }

    @Test
    void deleteFruit_ShouldReturn404_WhenNotFound() throws Exception {

        doThrow(new FruitNotFoundException("Fruit not found with id: 999"))
                .when(fruitService).deleteFruit(999L);


        mockMvc.perform(delete("/fruits/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Fruit not found")));
    }


    @Test
    void getFruitsByProvider_WhenProviderExists_ShouldReturn200WithFruits() throws Exception {

        Long providerId = 5L;
        FruitResponseDTO fruit1 = new FruitResponseDTO(1L, "Mango", 10, 5L);
        FruitResponseDTO fruit2 = new FruitResponseDTO(2L, "Papaya", 15, 5L);
        FruitResponseDTO fruit3 = new FruitResponseDTO(3L, "Maracuyá", 8, 5L);

        when(fruitService.getFruitsByProviderId(providerId))
                .thenReturn(List.of(fruit1, fruit2, fruit3));


        mockMvc.perform(get("/fruits")
                        .param("providerId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Mango"))
                .andExpect(jsonPath("$[0].weightInKilos").value(10))
                .andExpect(jsonPath("$[0].providerID").value(5))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Papaya"))
                .andExpect(jsonPath("$[1].providerID").value(5))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].name").value("Maracuyá"))
                .andExpect(jsonPath("$[2].providerID").value(5));

        verify(fruitService).getFruitsByProviderId(5L);
    }

    @Test
    void getFruitsByProvider_WhenProviderHasNoFruits_ShouldReturn200WithEmptyList() throws Exception {

        Long providerId = 10L;
        when(fruitService.getFruitsByProviderId(providerId)).thenReturn(List.of());


        mockMvc.perform(get("/fruits")
                        .param("providerId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(fruitService).getFruitsByProviderId(10L);
    }

    @Test
    void getFruitsByProvider_WhenProviderDoesNotExist_ShouldReturn404NotFound() throws Exception {

        Long nonExistentProviderId = 999L;
        when(fruitService.getFruitsByProviderId(nonExistentProviderId))
                .thenThrow(new ProviderNotFoundException("Provider not found with id: 999"));


        mockMvc.perform(get("/fruits")
                        .param("providerId", "999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Provider not found"))
                .andExpect(jsonPath("$.message").value("Provider not found with id: 999"));

        verify(fruitService).getFruitsByProviderId(999L);
    }

    @Test
    void getAllFruits_WithoutProviderIdParam_ShouldReturnAllFruits() throws Exception {

        FruitResponseDTO fruit1 = new FruitResponseDTO(1L, "Manzana", 5, 1L);
        FruitResponseDTO fruit2 = new FruitResponseDTO(2L, "Banana", 3, 2L);
        FruitResponseDTO fruit3 = new FruitResponseDTO(3L, "Naranja", 7, 1L);

        when(fruitService.getAllFruits()).thenReturn(List.of(fruit1, fruit2, fruit3));


        mockMvc.perform(get("/fruits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3));

        verify(fruitService).getAllFruits();
        verify(fruitService, never()).getFruitsByProviderId(any());
    }

    @Test
    void getFruitsByProvider_WithInvalidProviderId_ShouldReturn400BadRequest() throws Exception {

        mockMvc.perform(get("/fruits")
                        .param("providerId", "abc"))
                .andExpect(status().isBadRequest());

        verify(fruitService, never()).getFruitsByProviderId(any());
        verify(fruitService, never()).getAllFruits();
    }


}