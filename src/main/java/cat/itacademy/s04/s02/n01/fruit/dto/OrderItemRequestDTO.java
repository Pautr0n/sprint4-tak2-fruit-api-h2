package cat.itacademy.s04.s02.n01.fruit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderItemRequestDTO(@NotBlank(message = "Fruit's name is mandatory")
                                  String fruitName,
                                  @Positive(message = "Quantity must be positive")
                                  int quantityInKilos) {
}
