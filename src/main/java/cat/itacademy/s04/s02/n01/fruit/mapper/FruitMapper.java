package cat.itacademy.s04.s02.n01.fruit.mapper;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import org.springframework.stereotype.Component;

@Component
public class FruitMapper {

    public Fruit toEntity(FruitRequestDTO dto){
        return new Fruit(null, dto.name(), dto.weightInKilos());
    }

    public FruitResponseDTO toDto(Fruit entity){
        return new FruitResponseDTO(entity.getId(), entity.getName(), entity.getWeightInKilos());
    }

}
