package cat.itacademy.s04.s02.n01.fruit.dto;

import cat.itacademy.s04.s02.n01.fruit.validation.FutureDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;
import java.util.List;

public record OrderRequestDTO(@NotBlank(message = "El nombre del cliente es obligatorio")
                              String clientName,
                              @FutureDate(message = "La fecha de entrega debe ser como mínimo mañana")
                              LocalDate deliveryDate,
                              @NotEmpty(message = "Debe incluir al menos una fruta")
                              @Valid
                              List<OrderItemRequestDTO> items) {
}
