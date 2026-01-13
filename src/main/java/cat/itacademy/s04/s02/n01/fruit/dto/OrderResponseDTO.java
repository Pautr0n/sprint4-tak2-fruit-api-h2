package cat.itacademy.s04.s02.n01.fruit.dto;

import java.time.LocalDate;
import java.util.List;

public record OrderResponseDTO(String id, String clientName, LocalDate deliveryDate, List<OrderItemResponseDTO> items) {
}
