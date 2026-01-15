package cat.itacademy.s04.s02.n01.fruit.validation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FutureDateValidator.class)
@Documented
public @interface FutureDate {

    String message() default "Delivery date must be at least tomorrow, or later.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
