package cat.itacademy.s04.s02.n01.fruit.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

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
