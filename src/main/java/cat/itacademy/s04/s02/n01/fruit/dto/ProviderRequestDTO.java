package cat.itacademy.s04.s02.n01.fruit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProviderRequestDTO(@NotNull(message = "Name must be provided")
                                 @NotBlank(message = "Name cannot be blank")
                                 @Size(min = 2, max = 80, message = "Name must be between 2 and 50 characters")
                                 String name,
                                 @NotNull(message = "Country cannot be null")
                                 @NotBlank(message = "Country cannot be blank")
                                 String country) {
}
