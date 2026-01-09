package cat.itacademy.s04.s02.n01.fruit.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity                     //Indica que esta clase representa una Tabla en la base de datos
@Table(name = "fruits")     //Podemos usar esta anotación para indicar nombre de la tabla si diferente de la clase, y el schema.
@Data                       //genera getters, setters, toString, hashCode sin tener que escribir el codigo
@NoArgsConstructor          //Genera constructor sin parametros (obligatorio para JPA)
@AllArgsConstructor         //Genera constructor con todos los argumentos.
public class Fruit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) //indica que la columna no puede ser null.
    String name;

    @Column(nullable = false) //indica que la columna no puede ser null.
    int weightInKilos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

}
