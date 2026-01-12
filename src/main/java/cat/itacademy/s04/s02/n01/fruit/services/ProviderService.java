package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.DuplicateProviderException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderHasFruitsException;
import cat.itacademy.s04.s02.n01.fruit.exception.ProviderNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.ProviderMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import cat.itacademy.s04.s02.n01.fruit.repository.ProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final ProviderMapper providerMapper;

    /**
     * Crea un nuevo proveedor en el sistema.
     *
     * @param request DTO con los datos del proveedor (name, country)
     * @return ProviderResponseDTO con los datos del proveedor creado
     * @throws DuplicateProviderException si ya existe un proveedor con ese nombre
     */
    public ProviderResponseDTO createProvider(ProviderRequestDTO request) {
        // 1️⃣ Validar que no existe un proveedor con ese nombre
        if (providerRepository.existsByName(request.name())) {
            throw new DuplicateProviderException(
                    "Provider with name '" + request.name() + "' already exists"
            );
        }

        // 2️⃣ Convertir DTO a entidad usando el mapper
        Provider provider = providerMapper.toEntity(request);

        // 3️⃣ Guardar en la base de datos
        provider = providerRepository.save(provider);

        // 4️⃣ Convertir la entidad guardada a DTO de respuesta
        return providerMapper.toResponseDTO(provider);
    }

    /**
     * Obtiene todos los proveedores registrados en el sistema.
     *
     * @return Lista de ProviderResponseDTO (vacía si no hay proveedores)
     */
    @Transactional(readOnly = true)
    public List<ProviderResponseDTO> getAllProviders() {
        return providerRepository.findAll()
                .stream()
                .map(providerMapper::toResponseDTO)
                .toList();
    }

    /**
     * Obtiene un proveedor específico por su ID.
     *
     * @param id ID del proveedor a buscar
     * @return ProviderResponseDTO con los datos del proveedor
     * @throws ProviderNotFoundException si no existe un proveedor con ese ID
     */
    @Transactional(readOnly = true)
    public ProviderResponseDTO getProviderById(Long id) {
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(
                        "Provider not found with id: " + id
                ));

        return providerMapper.toResponseDTO(provider);
    }

    /**
     * Actualiza los datos de un proveedor existente.
     *
     * @param id ID del proveedor a actualizar
     * @param request DTO con los nuevos datos (name, country)
     * @return ProviderResponseDTO con los datos actualizados
     * @throws ProviderNotFoundException si no existe un proveedor con ese ID
     * @throws DuplicateProviderException si el nuevo nombre ya está en uso por otro proveedor
     */
    public ProviderResponseDTO updateProvider(Long id, ProviderRequestDTO request) {
        // 1️⃣ Buscar el proveedor existente
        Provider existingProvider = providerRepository.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(
                        "Provider not found with id: " + id
                ));

        // 2️⃣ Validar nombre duplicado SOLO si cambió el nombre
        if (!existingProvider.getName().equals(request.name())) {
            if (providerRepository.existsByName(request.name())) {
                throw new DuplicateProviderException(
                        "Provider with name '" + request.name() + "' already exists"
                );
            }
        }

        // 3️⃣ Actualizar los campos del proveedor
        existingProvider.setName(request.name());
        existingProvider.setCountry(request.country());

        // 4️⃣ Guardar cambios en la base de datos
        Provider updatedProvider = providerRepository.save(existingProvider);

        // 5️⃣ Mapear y retornar el DTO de respuesta
        return providerMapper.toResponseDTO(updatedProvider);
    }

    /**
     * Elimina un proveedor del sistema.
     * Solo se permite si el proveedor no tiene frutas asociadas.
     *
     * @param id ID del proveedor a eliminar
     * @throws ProviderNotFoundException si no existe un proveedor con ese ID
     * @throws ProviderHasFruitsException si el proveedor tiene frutas asociadas
     */
    public void deleteProvider(Long id) {
        // 1️⃣ Verificar que el proveedor existe
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(
                        "Provider not found with id: " + id
                ));

        // 2️⃣ Verificar que no tiene frutas asociadas
        long fruitsCount = providerRepository.countFruitsByProviderId(id);
        if (fruitsCount > 0) {
            throw new ProviderHasFruitsException(
                    "Cannot delete provider '" + provider.getName() +
                            "' because it has " + fruitsCount + " associated fruit(s)"
            );
        }

        // 3️⃣ Eliminar el proveedor
        providerRepository.deleteById(id);
    }

}
