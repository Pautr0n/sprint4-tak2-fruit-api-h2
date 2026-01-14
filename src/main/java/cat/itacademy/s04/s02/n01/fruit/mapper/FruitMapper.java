package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface FruitMapper {

    // 🔧 Entity → DTO (automático)
    @Mapping(source = "provider.id", target = "providerID")
    FruitResponseDTO toDto(Fruit entity);

    // 🔧 DTO → Entity (con provider lookup)
    @Mapping(target = "provider", ignore = true)
    Fruit toEntity(FruitRequestDTO dto);

    void updateEntity(@MappingTarget Fruit target, FruitRequestDTO source);

}
