package cat.itacademy.s04.s02.n01.fruit.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

/**
 * Validador personalizado que implementa la lógica de validación para @FutureDate.
 *
 * RELACIÓN CON @FutureDate:
 * 1. Esta clase está referenciada en @FutureDate mediante @Constraint(validatedBy = FutureDateValidator.class)
 * 2. Spring automáticamente instancia esta clase cuando encuentra la anotación @FutureDate
 * 3. El método isValid() se ejecuta automáticamente durante la validación del objeto
 *
 * CÓMO FUNCIONA:
 * - Cuando envías un OrderRequestDTO con @Valid, Spring busca todos los campos anotados
 * - Si encuentra @FutureDate en el campo deliveryDate, busca el validador asociado (esta clase)
 * - Llama al método isValid() pasando el valor del campo (la fecha) y el contexto
 * - Si isValid() devuelve false, se lanza MethodArgumentNotValidException
 */

// ConstraintValidator es una interfaz genérica que recibe dos tipos:
// 1er tipo: La anotación que estamos validando (FutureDate)
// 2do tipo: El tipo de dato que vamos a validar (LocalDate)

public class FutureDateValidator implements ConstraintValidator<FutureDate, LocalDate> {

    /**
     * Metodo que contiene la lógica de validación personalizada.
     *
     * @param localDate - El valor del campo que tiene la anotación @FutureDate
     *               En nuestro caso, es el valor de OrderRequestDTO.deliveryDate
     *
     * @param context - Proporciona información adicional sobre la validación
     *                  Permite personalizar el mensaje de error o añadir más contexto
     *
     * @return true si la validación es exitosa, false si falla
     *
     * FLUJO DE EJECUCIÓN:
     * 1. Spring llama automáticamente a este metodo cuando valida el DTO
     * 2. Si devuelve true -> La validación pasa, el request continúa
     * 3. Si devuelve false -> Se lanza una excepción de validación
     *    y el GlobalExceptionHandler captura el error y devuelve HTTP 400
     */
    @Override
    public boolean isValid(LocalDate localDate, ConstraintValidatorContext context) {
        if (localDate == null) {
            return false;
        }
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        return localDate.isEqual(tomorrow) || localDate.isAfter(tomorrow);
    }
}
