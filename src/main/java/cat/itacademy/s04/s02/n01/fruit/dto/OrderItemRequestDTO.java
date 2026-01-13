package cat.itacademy.s04.s02.n01.fruit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderItemRequestDTO(@NotBlank(message = "El nombre de la fruta es obligatorio")
                               String fruitName,
                                  @Positive(message = "La cantidad debe ser positiva")
                           int quantityInKilos) {
}
