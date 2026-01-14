package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.FruitNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.FruitMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import cat.itacademy.s04.s02.n01.fruit.repository.FruitRepository;
import cat.itacademy.s04.s02.n01.fruit.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FruitService {

    private final FruitRepository fruitRepository;
    private final FruitMapper mapper;
    private final ProviderRepository providerRepository;

    /**
     * Crea una nueva fruta en el sistema.
     *
     * @param request DTO con los datos de la fruta (name, weightInKilos, providerID)
     * @return FruitResponseDTO con los datos de la fruta creada
     */
    public FruitResponseDTO createFruit(FruitRequestDTO request) {
        Provider provider = providerRepository.findById(request.providerID())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider not found"));

        Fruit newFruit = mapper.toEntity(request);
        newFruit.setProvider(provider);
        newFruit = fruitRepository.save(newFruit);
        return mapper.toDto(newFruit);
    }

    /**
     * Obtiene todas las frutas registradas en el sistema.
     *
     * @return Lista de FruitResponseDTO (vacía si no hay frutas)
     */
    @Transactional(readOnly = true)
    public List<FruitResponseDTO> getAllFruits() {
        return fruitRepository.findAll().stream().map(mapper::toDto).toList();
    }

    /**
     * Obtiene una fruta específica por su ID.
     *
     * @param id ID de la fruta a buscar
     * @return FruitResponseDTO con los datos de la fruta
     * @throws FruitNotFoundException si no existe una fruta con ese ID
     */
    @Transactional(readOnly = true)
    public FruitResponseDTO getFruitById(Long id) {
        Fruit fruit = fruitRepository.findById(id).orElseThrow(() -> new FruitNotFoundException("Fruit not found with id: " + id));
        return mapper.toDto(fruit);
    }

    /**
     * Actualiza los datos de una fruta existente.
     *
     * @param id      ID de la fruta a actualizar
     * @param request DTO con los nuevos datos (name, weightInKilos, providerID)
     * @return FruitResponseDTO con los datos actualizados
     * @throws FruitNotFoundException si no existe una fruta con ese ID
     */
    public FruitResponseDTO updateFruit(Long id, FruitRequestDTO request) {
        Fruit fruit = fruitRepository.findById(id).orElseThrow(() -> new FruitNotFoundException("Fruit not found with id: " + id));
        mapper.updateEntity(fruit, request);
        Fruit updatedFruit = fruitRepository.save(fruit);
        return mapper.toDto(updatedFruit);
    }

    /**
     * Elimina una fruta del sistema.
     *
     * @param id ID de la fruta a eliminar
     * @throws FruitNotFoundException si no existe una fruta con ese ID
     */
    public void deleteFruit(Long id) {
        if (!fruitRepository.existsById(id)) {
            throw new FruitNotFoundException("Fruit not found with id: " + id);
        }
        fruitRepository.deleteById(id);
    }

    /**
     * Obtiene todas las frutas de un proveedor específico.
     *
     * @param providerId ID del proveedor
     * @return Lista de FruitResponseDTO del proveedor (vacía si no tiene frutas)
     * @throws ProviderNotFoundException si no existe un proveedor con ese ID
     */
    @Transactional(readOnly = true)
    public List<FruitResponseDTO> getFruitsByProviderId(Long providerId) {
        // Verificar que el proveedor existe
        if (!providerRepository.existsById(providerId)) {
            throw new ProviderNotFoundException("Provider not found with id: " + providerId);
        }

        // Obtener y mapear las frutas del proveedor
        return fruitRepository.findByProviderId(providerId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }
}
