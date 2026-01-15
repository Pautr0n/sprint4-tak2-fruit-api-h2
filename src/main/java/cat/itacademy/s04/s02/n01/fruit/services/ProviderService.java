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

    public ProviderResponseDTO createProvider(ProviderRequestDTO request) {
        if (providerRepository.existsByName(request.name())) {
            throw new DuplicateProviderException(
                    "Provider with name '" + request.name() + "' already exists"
            );
        }

        Provider provider = providerMapper.toEntity(request);

        provider = providerRepository.save(provider);

        return providerMapper.toResponseDTO(provider);
    }

    @Transactional(readOnly = true)
    public List<ProviderResponseDTO> getAllProviders() {
        return providerRepository.findAll()
                .stream()
                .map(providerMapper::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProviderResponseDTO getProviderById(Long id) {
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(
                        "Provider not found with id: " + id
                ));

        return providerMapper.toResponseDTO(provider);
    }

    public ProviderResponseDTO updateProvider(Long id, ProviderRequestDTO request) {
        Provider existingProvider = providerRepository.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(
                        "Provider not found with id: " + id
                ));

        if (!existingProvider.getName().equals(request.name())) {
            if (providerRepository.existsByName(request.name())) {
                throw new DuplicateProviderException(
                        "Provider with name '" + request.name() + "' already exists"
                );
            }
        }

        existingProvider.setName(request.name());
        existingProvider.setCountry(request.country());

        Provider updatedProvider = providerRepository.save(existingProvider);

        return providerMapper.toResponseDTO(updatedProvider);
    }

    public void deleteProvider(Long id) {
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new ProviderNotFoundException(
                        "Provider not found with id: " + id
                ));

        long fruitsCount = providerRepository.countFruitsByProviderId(id);
        if (fruitsCount > 0) {
            throw new ProviderHasFruitsException(
                    "Cannot delete provider '" + provider.getName() +
                            "' because it has " + fruitsCount + " associated fruit(s)"
            );
        }

        providerRepository.deleteById(id);
    }

}
