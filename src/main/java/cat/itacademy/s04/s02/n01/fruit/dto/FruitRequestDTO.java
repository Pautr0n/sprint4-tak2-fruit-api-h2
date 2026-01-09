package cat.itacademy.s04.s02.n01.fruit.dto;

import jakarta.validation.constraints.*;

public record FruitRequestDTO(@NotNull(message = "Name must be provided")
                              @NotBlank(message = "Name cannot be blank")
                              @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
                              String name,
                              @NotNull(message = "Weight cannot be null")
                              @Positive(message = "Weight must be positive")
                              @Max(value = 1000, message = "Weight cannot exceed 1000 kg")
                              int weightInKilos,
                              @Positive
                              Long providerID) {
}
