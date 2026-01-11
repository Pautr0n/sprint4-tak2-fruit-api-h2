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
    @Mapping(target = "fruitsCount", expression = "java(countFruits(provider))")
    ProviderResponseDTO toResponseDTO(Provider provider);

    // 🔧 Request DTO → Entity (simple, sin fruits)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fruits", ignore = true)
    Provider toEntity(ProviderRequestDTO dto);

    // 🔧 Conteo de frutas
    default long countFruits(Provider provider) {
        if (provider.getFruits() == null) {
            return 0L;
        }
        return provider.getFruits().size();
    }
}
