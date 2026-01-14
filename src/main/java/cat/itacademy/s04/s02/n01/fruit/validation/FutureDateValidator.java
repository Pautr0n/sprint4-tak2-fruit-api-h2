package cat.itacademy.s04.s02.n01.fruit.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;


// ConstraintValidator es una interfaz genérica que recibe dos tipos:
// 1er tipo: La anotación que estamos validando (FutureDate)
// 2do tipo: El tipo de dato que vamos a validar (LocalDate)

public class FutureDateValidator implements ConstraintValidator<FutureDate, LocalDate> {

    @Override
    public boolean isValid(LocalDate localDate, ConstraintValidatorContext context) {
        if (localDate == null) {
            return false;
        }
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        return localDate.isEqual(tomorrow) || localDate.isAfter(tomorrow);
    }
}
