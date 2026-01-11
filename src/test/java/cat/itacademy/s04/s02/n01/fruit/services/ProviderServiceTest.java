package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.DuplicateProviderException;
import cat.itacademy.s04.s02.n01.fruit.mapper.ProviderMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import cat.itacademy.s04.s02.n01.fruit.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProviderServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private ProviderMapper providerMapper;

    @InjectMocks
    private ProviderService providerService; // ⚠️ Esta clase NO EXISTE aún

    private ProviderRequestDTO validRequest;
    private Provider providerEntity;
    private ProviderResponseDTO expectedResponse;

    @BeforeEach
    void setUp() {
        // Datos de entrada válidos
        validRequest = new ProviderRequestDTO("FrutasDelSur", "España");

        // Entidad simulada que devolvería el repository
        providerEntity = new Provider();
        providerEntity.setId(1L);
        providerEntity.setName("FrutasDelSur");
        providerEntity.setCountry("España");

        // DTO de respuesta esperado
        expectedResponse = new ProviderResponseDTO(1L, "FrutasDelSur", "España", 0L);
    }

    @Test
    void createProvider_WithValidData_ShouldReturnProviderResponseDTO() {
        // Arrange: Configuramos los mocks
        when(providerRepository.existsByName(validRequest.name())).thenReturn(false);
        when(providerMapper.toEntity(validRequest)).thenReturn(providerEntity);
        when(providerRepository.save(any(Provider.class))).thenReturn(providerEntity);
        when(providerMapper.toResponseDTO(providerEntity)).thenReturn(expectedResponse);

        // Act: Ejecutamos el método que queremos probar
        ProviderResponseDTO result = providerService.createProvider(validRequest);

        // Assert: Verificamos el resultado
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("FrutasDelSur", result.name());
        assertEquals("España", result.Country());
        assertEquals(0L, result.fruitsCount());

        // Verify: Verificamos que se llamaron los métodos correctos
        verify(providerRepository).existsByName("FrutasDelSur");
        verify(providerMapper).toEntity(validRequest);
        verify(providerRepository).save(any(Provider.class));
        verify(providerMapper).toResponseDTO(providerEntity);
    }

    @Test
    void createProvider_WithDuplicateName_ShouldThrowDuplicateProviderException() {
        // Arrange: Simulamos que el nombre ya existe
        when(providerRepository.existsByName(validRequest.name())).thenReturn(true);

        // Act & Assert: Verificamos que se lanza la excepción esperada
        DuplicateProviderException exception = assertThrows(
                DuplicateProviderException.class,
                () -> providerService.createProvider(validRequest)
        );

        // Verificamos el mensaje de la excepción
        assertTrue(exception.getMessage().contains("FrutasDelSur"));

        // Verify: NO se debe llamar a save() si el nombre ya existe
        verify(providerRepository).existsByName("FrutasDelSur");
        verify(providerRepository, never()).save(any());
        verify(providerMapper, never()).toEntity(any());
    }
}

