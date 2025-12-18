package cat.itacademy.s04.s02.n01.fruit.services;

import static org.junit.jupiter.api.Assertions.*;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.mapper.FruitMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import cat.itacademy.s04.s02.n01.fruit.repository.FruitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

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

    void createFruit_ShouldReturnFruitResponse() {
        FruitRequestDTO request = new FruitRequestDTO("Apple", 5);
        Fruit savedFruit = new Fruit(1L, "Apple",5);
        FruitResponseDTO expected = new FruitResponseDTO(1L,"Apple",5);

        // Configurar comportamiento de los mocks
        when(mapper.toEntity(request)).thenReturn(new Fruit(null, "Apple", 5));
        when(repository.save(any(Fruit.class))).thenReturn(savedFruit);
        when(mapper.toDto(savedFruit)).thenReturn(expected);

        // ACT: Ejecutar el método que queremos probar
        FruitResponseDTO result = service.createFruit(request);

        // ASSERT: Verificar que el resultado es correcto
        assertNotNull(result);
        assertEquals("Apple", result.name());
        verify(repository, times(1)).save(any(Fruit.class));  // Verifica que se llamó save()
    }

}