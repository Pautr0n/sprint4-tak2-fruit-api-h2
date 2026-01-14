package cat.itacademy.s04.s02.n01.fruit.model;

import cat.itacademy.s04.s02.n01.fruit.validation.FutureDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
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

    @NotBlank(message = "Client name is mandatory")
    private String clientName;

    @FutureDate(message = "Delivery date must be at least tomorrow")
    private LocalDate deliveryDate;

    @NotEmpty(message = "The order must include at least 1 item")
    @Valid
    private List<OrderItem> items;
}
