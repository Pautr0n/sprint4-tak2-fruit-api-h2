package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.DuplicateProviderException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderHasFruitsException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.ProviderMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import cat.itacademy.s04.s02.n01.fruit.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
        assertEquals("España", result.country());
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

    @Test
    void getAllProviders_WhenNoProviders_ShouldReturnEmptyList() {
        // Arrange: Repositorio vacío
        when(providerRepository.findAll()).thenReturn(List.of());

        // Act
        List<ProviderResponseDTO> result = providerService.getAllProviders();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify
        verify(providerRepository).findAll();
    }

    @Test
    void getAllProviders_WhenProvidersExist_ShouldReturnProviderList() {
        // Arrange: Creamos 3 proveedores simulados
        Provider provider1 = new Provider();
        provider1.setId(1L);
        provider1.setName("FrutasDelSur");
        provider1.setCountry("España");
        provider1.setFruits(new ArrayList<>());

        Provider provider2 = new Provider();
        provider2.setId(2L);
        provider2.setName("TropicalFruits");
        provider2.setCountry("Colombia");
        provider2.setFruits(new ArrayList<>());

        Provider provider3 = new Provider();
        provider3.setId(3L);
        provider3.setName("NordicBerries");
        provider3.setCountry("Suecia");
        provider3.setFruits(new ArrayList<>());

        List<Provider> providers = List.of(provider1, provider2, provider3);

        // DTOs de respuesta esperados
        ProviderResponseDTO dto1 = new ProviderResponseDTO(1L, "FrutasDelSur", "España", 0L);
        ProviderResponseDTO dto2 = new ProviderResponseDTO(2L, "TropicalFruits", "Colombia", 0L);
        ProviderResponseDTO dto3 = new ProviderResponseDTO(3L, "NordicBerries", "Suecia", 0L);

        // Configuramos los mocks
        when(providerRepository.findAll()).thenReturn(providers);
        when(providerMapper.toResponseDTO(provider1)).thenReturn(dto1);
        when(providerMapper.toResponseDTO(provider2)).thenReturn(dto2);
        when(providerMapper.toResponseDTO(provider3)).thenReturn(dto3);

        // Act
        List<ProviderResponseDTO> result = providerService.getAllProviders();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());

        // Verificamos el primer proveedor
        assertEquals(1L, result.get(0).id());
        assertEquals("FrutasDelSur", result.get(0).name());
        assertEquals("España", result.get(0).country());

        // Verificamos el segundo proveedor
        assertEquals(2L, result.get(1).id());
        assertEquals("TropicalFruits", result.get(1).name());
        assertEquals("Colombia", result.get(1).country());

        // Verificamos el tercer proveedor
        assertEquals(3L, result.get(2).id());
        assertEquals("NordicBerries", result.get(2).name());
        assertEquals("Suecia", result.get(2).country());

        // Verify
        verify(providerRepository).findAll();
        verify(providerMapper, times(3)).toResponseDTO(any(Provider.class));
    }

    @Test
    void getProviderById_WhenIdExists_ShouldReturnProvider() {
        // Arrange
        Long providerId = 1L;
        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setName("FrutasDelSur");
        provider.setCountry("España");
        provider.setFruits(new ArrayList<>());

        ProviderResponseDTO expectedResponse = new ProviderResponseDTO(
                1L,
                "FrutasDelSur",
                "España",
                0L
        );

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerMapper.toResponseDTO(provider)).thenReturn(expectedResponse);

        // Act
        ProviderResponseDTO result = providerService.getProviderById(providerId);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("FrutasDelSur", result.name());
        assertEquals("España", result.country());
        assertEquals(0L, result.fruitsCount());

        // Verify
        verify(providerRepository).findById(providerId);
        verify(providerMapper).toResponseDTO(provider);
    }

    @Test
    void getProviderById_WhenIdDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        Long nonExistentId = 999L;
        when(providerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        ProviderNotFoundException exception = assertThrows(
                ProviderNotFoundException.class,
                () -> providerService.getProviderById(nonExistentId)
        );

        // Verificamos que el mensaje contiene el ID
        assertTrue(exception.getMessage().contains("999"));

        // Verify: NO se debe llamar al mapper si no existe
        verify(providerRepository).findById(nonExistentId);
        verify(providerMapper, never()).toResponseDTO(any());
    }

    @Test
    void getProviderById_WhenProviderHasFruits_ShouldReturnWithFruitsCount() {
        // Arrange
        Long providerId = 5L;

        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setName("TropicalFruits");
        provider.setCountry("Colombia");

        // Simulamos 3 frutas asociadas
        Fruit fruit1 = new Fruit();
        fruit1.setId(1L);
        fruit1.setName("Mango");

        Fruit fruit2 = new Fruit();
        fruit2.setId(2L);
        fruit2.setName("Papaya");

        Fruit fruit3 = new Fruit();
        fruit3.setId(3L);
        fruit3.setName("Maracuyá");

        provider.setFruits(List.of(fruit1, fruit2, fruit3));

        ProviderResponseDTO expectedResponse = new ProviderResponseDTO(
                5L,
                "TropicalFruits",
                "Colombia",
                3L  // 3 frutas asociadas
        );

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerMapper.toResponseDTO(provider)).thenReturn(expectedResponse);

        // Act
        ProviderResponseDTO result = providerService.getProviderById(providerId);

        // Assert
        assertNotNull(result);
        assertEquals(5L, result.id());
        assertEquals("TropicalFruits", result.name());
        assertEquals("Colombia", result.country());
        assertEquals(3L, result.fruitsCount());  // ¡Verifica el conteo!

        // Verify
        verify(providerRepository).findById(providerId);
        verify(providerMapper).toResponseDTO(provider);
    }

    @Test
    void updateProvider_WithValidData_ShouldReturnUpdatedProvider() {
        // Arrange
        Long providerId = 1L;
        ProviderRequestDTO updateRequest = new ProviderRequestDTO("FrutasDelNorte", "Francia");

        // Proveedor existente en BD
        Provider existingProvider = new Provider();
        existingProvider.setId(providerId);
        existingProvider.setName("FrutasDelSur");
        existingProvider.setCountry("España");
        existingProvider.setFruits(new ArrayList<>());

        // Proveedor después de la actualización
        Provider updatedProvider = new Provider();
        updatedProvider.setId(providerId);
        updatedProvider.setName("FrutasDelNorte");
        updatedProvider.setCountry("Francia");
        updatedProvider.setFruits(new ArrayList<>());

        ProviderResponseDTO expectedResponse = new ProviderResponseDTO(
                1L,
                "FrutasDelNorte",
                "Francia",
                0L
        );

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(existingProvider));
        when(providerRepository.existsByName("FrutasDelNorte")).thenReturn(false);
        when(providerRepository.save(existingProvider)).thenReturn(updatedProvider);
        when(providerMapper.toResponseDTO(updatedProvider)).thenReturn(expectedResponse);

        // Act
        ProviderResponseDTO result = providerService.updateProvider(providerId, updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("FrutasDelNorte", result.name());
        assertEquals("Francia", result.country());

        // Verify
        verify(providerRepository).findById(providerId);
        verify(providerRepository).existsByName("FrutasDelNorte");
        verify(providerRepository).save(existingProvider);
        verify(providerMapper).toResponseDTO(updatedProvider);
    }

    @Test
    void updateProvider_WhenIdDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        Long nonExistentId = 999L;
        ProviderRequestDTO updateRequest = new ProviderRequestDTO("NuevoNombre", "Italia");

        when(providerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        ProviderNotFoundException exception = assertThrows(
                ProviderNotFoundException.class,
                () -> providerService.updateProvider(nonExistentId, updateRequest)
        );

        assertTrue(exception.getMessage().contains("999"));

        // Verify: NO se deben ejecutar más operaciones
        verify(providerRepository).findById(nonExistentId);
        verify(providerRepository, never()).existsByName(any());
        verify(providerRepository, never()).save(any());
    }

    @Test
    void updateProvider_WhenNewNameAlreadyExists_ShouldThrowDuplicateException() {
        // Arrange
        Long providerId = 1L;
        ProviderRequestDTO updateRequest = new ProviderRequestDTO("NombreExistente", "Portugal");

        // Proveedor que queremos actualizar
        Provider existingProvider = new Provider();
        existingProvider.setId(providerId);
        existingProvider.setName("FrutasDelSur");
        existingProvider.setCountry("España");

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(existingProvider));
        when(providerRepository.existsByName("NombreExistente")).thenReturn(true);

        // Act & Assert
        DuplicateProviderException exception = assertThrows(
                DuplicateProviderException.class,
                () -> providerService.updateProvider(providerId, updateRequest)
        );

        assertTrue(exception.getMessage().contains("NombreExistente"));

        // Verify: NO se debe guardar
        verify(providerRepository).findById(providerId);
        verify(providerRepository).existsByName("NombreExistente");
        verify(providerRepository, never()).save(any());
    }

    @Test
    void updateProvider_WhenKeepingSameName_ShouldAllowUpdate() {
        // Arrange
        Long providerId = 1L;
        ProviderRequestDTO updateRequest = new ProviderRequestDTO("FrutasDelSur", "Italia");

        Provider existingProvider = new Provider();
        existingProvider.setId(providerId);
        existingProvider.setName("FrutasDelSur");
        existingProvider.setCountry("España");
        existingProvider.setFruits(new ArrayList<>());

        Provider updatedProvider = new Provider();
        updatedProvider.setId(providerId);
        updatedProvider.setName("FrutasDelSur");
        updatedProvider.setCountry("Italia");
        updatedProvider.setFruits(new ArrayList<>());

        ProviderResponseDTO expectedResponse = new ProviderResponseDTO(
                1L,
                "FrutasDelSur",
                "Italia",
                0L
        );

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(existingProvider));
        // NO llamamos a existsByName porque el nombre no cambió
        when(providerRepository.save(existingProvider)).thenReturn(updatedProvider);
        when(providerMapper.toResponseDTO(updatedProvider)).thenReturn(expectedResponse);

        // Act
        ProviderResponseDTO result = providerService.updateProvider(providerId, updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("FrutasDelSur", result.name());
        assertEquals("Italia", result.country());

        // Verify: NO se debe validar duplicado porque el nombre no cambió
        verify(providerRepository).findById(providerId);
        verify(providerRepository, never()).existsByName(any());
        verify(providerRepository).save(existingProvider);
    }

    @Test
    void deleteProvider_WhenProviderHasNoFruits_ShouldDeleteSuccessfully() {
        // Arrange
        Long providerId = 1L;

        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setName("FrutasDelSur");
        provider.setCountry("España");
        provider.setFruits(new ArrayList<>()); // Sin frutas

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerRepository.countFruitsByProviderId(providerId)).thenReturn(0L);
        doNothing().when(providerRepository).deleteById(providerId);

        // Act
        providerService.deleteProvider(providerId);

        // Assert & Verify
        verify(providerRepository).findById(providerId);
        verify(providerRepository).countFruitsByProviderId(providerId);
        verify(providerRepository).deleteById(providerId);
    }

    @Test
    void deleteProvider_WhenIdDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        Long nonExistentId = 999L;

        when(providerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        ProviderNotFoundException exception = assertThrows(
                ProviderNotFoundException.class,
                () -> providerService.deleteProvider(nonExistentId)
        );

        assertTrue(exception.getMessage().contains("999"));

        // Verify: NO se deben ejecutar más operaciones
        verify(providerRepository).findById(nonExistentId);
        verify(providerRepository, never()).countFruitsByProviderId(any());
        verify(providerRepository, never()).deleteById(any());
    }

    @Test
    void deleteProvider_WhenProviderHasFruits_ShouldThrowProviderHasFruitsException() {
        // Arrange
        Long providerId = 5L;

        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setName("TropicalFruits");
        provider.setCountry("Colombia");

        // Simulamos 3 frutas asociadas
        Fruit fruit1 = new Fruit();
        fruit1.setId(1L);
        fruit1.setName("Mango");

        Fruit fruit2 = new Fruit();
        fruit2.setId(2L);
        fruit2.setName("Papaya");

        Fruit fruit3 = new Fruit();
        fruit3.setId(3L);
        fruit3.setName("Maracuyá");

        provider.setFruits(List.of(fruit1, fruit2, fruit3));

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerRepository.countFruitsByProviderId(providerId)).thenReturn(3L);

        // Act & Assert
        ProviderHasFruitsException exception = assertThrows(
                ProviderHasFruitsException.class,
                () -> providerService.deleteProvider(providerId)
        );

        // Verificamos que el mensaje es descriptivo
        assertTrue(exception.getMessage().contains("3"));
        assertTrue(exception.getMessage().contains("TropicalFruits") ||
                exception.getMessage().contains(String.valueOf(providerId)));

        // Verify: NO se debe eliminar
        verify(providerRepository).findById(providerId);
        verify(providerRepository).countFruitsByProviderId(providerId);
        verify(providerRepository, never()).deleteById(any());
    }

    @Test
    void deleteProvider_WhenProviderHasEmptyFruitsList_ShouldDeleteSuccessfully() {
        // Arrange
        Long providerId = 10L;

        Provider provider = new Provider();
        provider.setId(providerId);
        provider.setName("EmptyProvider");
        provider.setCountry("Portugal");
        provider.setFruits(new ArrayList<>()); // Lista inicializada pero vacía

        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerRepository.countFruitsByProviderId(providerId)).thenReturn(0L);
        doNothing().when(providerRepository).deleteById(providerId);

        // Act
        providerService.deleteProvider(providerId);

        // Assert & Verify
        verify(providerRepository).findById(providerId);
        verify(providerRepository).countFruitsByProviderId(providerId);
        verify(providerRepository).deleteById(providerId);
    }
}

