package cat.itacademy.s04.s02.n01.fruit.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @NotBlank(message = "Fruit name is mandatory")
    private String fruitName;

    @Positive(message = "Quantity must be positive")
    private int quantityInKilos;

}
