package cat.itacademy.s04.s02.n01.fruit.dto;

import cat.itacademy.s04.s02.n01.fruit.validation.FutureDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;
import java.util.List;

public record OrderRequestDTO(@NotBlank(message = "Client name is mandatory")
                              String clientName,
                              @FutureDate(message = "Delivery date must be at least tomorrow")
                              LocalDate deliveryDate,
                              @NotEmpty(message = "The order must include at least 1 item")
                              @Valid
                              List<OrderItemRequestDTO> items) {
}
