package cat.itacademy.s04.s02.n01.fruit.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "providers", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
@Data                       //genera getters, setters, toString, hashCode sin tener que escribir el codigo
@NoArgsConstructor          //Genera constructor sin parametros (obligatorio para JPA)
@AllArgsConstructor         //Genera constructor con todos los argumentos.
public class Provider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String country;

    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Fruit> fruits = new ArrayList<>();
}
