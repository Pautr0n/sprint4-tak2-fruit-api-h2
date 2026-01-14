package cat.itacademy.s04.s02.n01.fruit.model;

import cat.itacademy.s04.s02.n01.fruit.validation.FutureDate;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    private String clientName;

    @FutureDate(message = "La fecha de entrega debe ser como mínimo mañana")
    private LocalDate deliveryDate;

    @NotEmpty(message = "Debe incluir al menos una fruta")
    @Valid
    private List<OrderItem> items;
}
