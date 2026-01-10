package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import cat.itacademy.s04.s02.n01.fruit.model.Provider;
import cat.itacademy.s04.s02.n01.fruit.repository.ProviderRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


@Mapper(componentModel = "spring", uses = {ProviderRepository.class})
public interface FruitMapper {

    // 🔧 Entity → DTO (automático)
    FruitResponseDTO toDto(Fruit entity);

    // 🔧 DTO → Entity (con provider lookup)
    @Mapping(target = "provider", source = "providerID", qualifiedByName = "findProvider")
    Fruit toEntity(FruitRequestDTO dto);

    // 🔧 Método custom para providerID → Provider
    @Named("findProvider")
    default Provider findProvider(Long providerID, ProviderRepository providerRepository) {
        return providerRepository.findById(providerID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Proveedor ID " + providerID + " no encontrado"));
    }

    void updateEntity(@MappingTarget Fruit target, FruitRequestDTO source);

}
