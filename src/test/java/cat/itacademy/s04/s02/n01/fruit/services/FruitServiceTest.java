package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.FruitNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.FruitMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import cat.itacademy.s04.s02.n01.fruit.repository.FruitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.bind.annotation.ExceptionHandler;
import jakarta.validation.ConstraintViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)         //activa mockito para tests
class FruitServiceTest {

    @Mock                                   //Crea mocks falsos para dependencias
    private FruitRepository repository;

    @Mock
    private FruitMapper mapper;             //Crea mocks falsos para dependencias

    @InjectMocks
    private FruitService service;           //inyecta los mocks en el servicio real

    @Test
    void createFruit_ShouldReturnFruitResponse() {
        FruitRequestDTO request = new FruitRequestDTO("Apple", 5);
        Fruit savedFruit = new Fruit(1L, "Apple", 5);
        FruitResponseDTO expected = new FruitResponseDTO(1L, "Apple", 5);

        // Configurar comportamiento de los mocks
        when(repository.save(any(Fruit.class))).thenReturn(savedFruit);
        when(mapper.toDto(any(Fruit.class))).thenReturn(expected);

        // ACT: Ejecutar el método que queremos probar
        FruitResponseDTO result = service.createFruit(request);

        // ASSERT: Verificar que el resultado es correcto
        assertNotNull(result);
        assertEquals("Apple", result.name());
        verify(repository, times(1)).save(any(Fruit.class));  // Verifica que se llamó save()
    }

    @Test
    void getAllFruits_ShouldReturnEmptyList_WhenNoFruits() {
        // ARRANGE: Configurar mock para devolver lista vacía
        when(repository.findAll()).thenReturn(List.of());

        // ACT: Ejecutar método
        List<FruitResponseDTO> result = service.getAllFruits();

        // ASSERT: Verificar resultado esperado
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllFruits_ShouldReturnAllFruits_WhenFruitsExist() {
        // ARRANGE
        Fruit fruit1 = new Fruit(1L, "Apple", 5);
        Fruit fruit2 = new Fruit(2L, "Banana", 3);
        List<Fruit> fruits = List.of(fruit1, fruit2);  // ← Iterable

        //cuando service.getAllFruits() llame a repository.findAll() devolverà esto:
        when(repository.findAll()).thenReturn(fruits);
        //cuando service.getAllFruits() haga el .map(mapper::toDto) devolverá esto:
        when(mapper.toDto(fruit1)).thenReturn(new FruitResponseDTO(1L, "Apple", 5));
        when(mapper.toDto(fruit2)).thenReturn(new FruitResponseDTO(2L, "Banana", 3));

        // ACT
        List<FruitResponseDTO> result = service.getAllFruits();

        // ASSERT
        assertEquals(2, result.size());
        assertEquals("Apple", result.get(0).name());
    }

    @Test
    void getFruitById_ShouldThrowException_WhenNotFound() {
        // ARRANGE: Configurar mock para que NO encuentre la fruta
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT: Verificar que lanza la excepción correcta
        FruitNotFoundException exception = assertThrows(
                FruitNotFoundException.class,
                () -> service.getFruitById(999L)  // ← Ejecuta y espera excepción
        );

        // Verificar mensaje de la excepción
        assertEquals("Fruit not found with id: 999", exception.getMessage());
    }

    @Test
    void getFruitById_ShouldReturnFruitResponseDTO_WhenFound(){
        Fruit requestedFruit = new Fruit(1L, "Apple", 5);
        FruitResponseDTO expected = new FruitResponseDTO(1L, "Apple", 5);

        //ARRANGE: Configurar mock para que encuentre la fruta
        when(repository.findById(1L)).thenReturn(Optional.of(requestedFruit));
        when(mapper.toDto(requestedFruit)).thenReturn(expected);

        //ACT & ASSERT Llamar al método y verificar que devuelve el objeto correcto.
        FruitResponseDTO response = service.getFruitById(1L);
        assertEquals(expected, response);
    }

    @Test
    void updateFruit_ShouldThrowException_WhenNotFound() {
        // ARRANGE
        Long fruitId = 999L;
        FruitRequestDTO request = new FruitRequestDTO("Banana", 3);

        when(repository.findById(fruitId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        FruitNotFoundException exception = assertThrows(
                FruitNotFoundException.class,
                () -> service.updateFruit(fruitId, request)
        );
        assertEquals("Fruit not found with id: 999", exception.getMessage());
    }

    @Test
    void updateFruit_ShouldUpdateFruit_WhenFound(){
        // ARRANGE
        Long fruitId = 1L;
        FruitRequestDTO request = new FruitRequestDTO("Updated Apple", 10);
        Fruit existingFruit = new Fruit(fruitId, "Apple", 5);
        Fruit updatedFruit = new Fruit(fruitId, "Updated Apple", 10);
        FruitResponseDTO expected = new FruitResponseDTO(fruitId, "Updated Apple", 10);

        when(repository.findById(fruitId)).thenReturn(Optional.of(existingFruit));
        when(repository.save(any(Fruit.class))).thenReturn(updatedFruit);
        when(mapper.toDto(updatedFruit)).thenReturn(expected);

        // ACT
        FruitResponseDTO result = service.updateFruit(fruitId, request);

        // ASSERT
        assertEquals("Updated Apple", result.name());
        assertEquals(10, result.weightInKilos());
        verify(repository).save(existingFruit);
    }

    @Test
    void deleteFruit_ShouldDelete_WhenFound() {
        // ARRANGE
        Long fruitId = 1L;
        when(repository.existsById(fruitId)).thenReturn(true);

        // ACT
        service.deleteFruit(fruitId);

        // ASSERT: Verificar que se llamó deleteById
        verify(repository).deleteById(fruitId);
    }

    @Test
    void deleteFruit_ShouldThrowException_WhenNotFound() {
        // ARRANGE
        Long fruitId = 999L;
        when(repository.existsById(any(Long.class))).thenReturn(false);

        // ACT & ASSERT
        FruitNotFoundException exception = assertThrows(
                FruitNotFoundException.class,
                () -> service.deleteFruit(fruitId)
        );
        assertEquals("Fruit not found with id: 999", exception.getMessage());
        verify(repository, never()).deleteById(anyLong());  // ← NO se llamó delete
    }

}