package cat.itacademy.s04.s02.n01.fruit.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Anotación personalizada para validar que una fecha sea como mínimo mañana.
 * Esta anotación se puede aplicar a campos de tipo LocalDate.
 * <p>
 * RELACIÓN: Esta anotación está vinculada a FutureDateValidator mediante
 * el atributo validatedBy de @Constraint.
 */

// @Target indica DÓNDE se puede usar esta anotación
// ElementType.FIELD significa que solo se puede aplicar a atributos de clase
@Target({ElementType.FIELD})

// @Retention indica CUÁNDO estará disponible esta anotación
// RetentionPolicy.RUNTIME significa que estará disponible en tiempo de ejecución
// Esto permite que Spring pueda leerla y aplicar la validación cuando se ejecuta la app
@Retention(RetentionPolicy.RUNTIME)

// @Constraint vincula esta anotación con la clase que contiene la lógica de validación
// validatedBy especifica QUÉ clase se encargará de validar (FutureDateValidator)
// Esta es la CONEXIÓN CLAVE entre la anotación y el validador
@Constraint(validatedBy = FutureDateValidator.class)

// @Documented indica que esta anotación aparecerá en la documentación JavaDoc
@Documented
public @interface FutureDate {
    // message(): Mensaje de error que se mostrará si la validación falla
    // El valor 'default' es el mensaje por defecto, pero puede ser sobrescrito
    // cuando uses la anotación: @FutureDate(message = "Otro mensaje")
    String message() default "Delivery date must be at least tomorrow, or later.";

    // groups(): Permite agrupar validaciones para ejecutarlas en diferentes contextos
    // Por ejemplo, podrías tener un grupo "CreacionOrder" y otro "ActualizacionOrder"
    // y aplicar diferentes validaciones según el caso
    Class<?>[] groups() default {};

    // payload(): Permite transportar metadata adicional sobre la validación
    // Se usa en casos avanzados para añadir información de severidad del error
    // Por ejemplo, si quieres categorizar errores como WARNING, ERROR, etc.
    Class<? extends Payload>[] payload() default {};
}
