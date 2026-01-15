package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.ProviderRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.ProviderResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProviderMapper {

    @Mapping(target = "fruitsCount", expression = "java(countFruits(provider))")
    ProviderResponseDTO toResponseDTO(Provider provider);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fruits", ignore = true)
    Provider toEntity(ProviderRequestDTO dto);

    default long countFruits(Provider provider) {
        if (provider.getFruits() == null) {
            return 0L;
        }
        return provider.getFruits().size();
    }
}
