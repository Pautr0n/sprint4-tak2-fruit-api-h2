package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import cat.itacademy.s04.s02.n01.fruit.repository.ProviderRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ProviderMapper {

    // 🔧 Entity → Response DTO (automático)
    @Mapping(target = "fruitsCount", source = ".", qualifiedByName = "countFruits")
    ProviderResponseDTO toResponseDTO(Provider provider);

    // 🔧 Request DTO → Entity (simple)
    Provider toEntity(ProviderRequestDTO dto);

    // 🔧 Conteo frutas para ResponseDTO
    @Named("countFruits")
    default long countFruits(Provider provider, ProviderRepository providerRepository) {
        return providerRepository.countFruitsByProviderId(provider.getId());
    }
}
