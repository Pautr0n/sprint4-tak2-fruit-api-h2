package cat.itacademy.s04.s02.n01.fruit.services;

import cat.itacademy.s04.s02.n01.fruit.dto.FruitRequestDTO;
import cat.itacademy.s04.s02.n01.fruit.dto.FruitResponseDTO;
import cat.itacademy.s04.s02.n01.fruit.exception.FruitNotFoundException;
import cat.itacademy.s04.s02.n01.fruit.mapper.FruitMapper;
import cat.itacademy.s04.s02.n01.fruit.model.Fruit;
import cat.itacademy.s04.s02.n01.fruit.repository.FruitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FruitService {
    private final FruitRepository repository;
    private final FruitMapper mapper;

    public FruitResponseDTO createFruit(FruitRequestDTO request) {
        Fruit newFruit = new Fruit();
        newFruit.setName(request.name());
        newFruit.setWeightInKilos(request.weightInKilos());
        Fruit savedFruit = repository.save(newFruit);
        return mapper.toDto(newFruit);
    }

    public List<FruitResponseDTO> getAllFruits() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    public FruitResponseDTO getFruitById(Long id) {
        Fruit fruit = repository.findById(id).orElseThrow(() -> new FruitNotFoundException("Fruit not found with id: " + id));
        return mapper.toDto(fruit);
    }

    public FruitResponseDTO updateFruit(long id, FruitRequestDTO request) {
        Fruit fruit = repository.findById(id).orElseThrow(() -> new FruitNotFoundException("Fruit not found with id: " + id));
        fruit.setName(request.name());
        fruit.setWeightInKilos(request.weightInKilos());
        return mapper.toDto(repository.save(fruit));
    }

    public void deleteFruit(Long id) {
        if (!repository.existsById(id)) {
            throw new FruitNotFoundException("Fruit not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
