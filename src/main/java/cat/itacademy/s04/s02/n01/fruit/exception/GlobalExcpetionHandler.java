package cat.itacademy.s04.s02.n01.fruit.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExcpetionHandler {

    // Extrae path común para todos los handlers
    private String getRequestPath(WebRequest request) {
        return request.getDescription(false);
    }

    @ExceptionHandler(FruitNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleFruitNotFound(FruitNotFoundException ex, WebRequest request) {
        ApiErrorDTO errorDTO = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Fruit not found",
                ex.getMessage(),
                request.getDescription(false),
                Map.of()
        );
        return new ResponseEntity<>(errorDTO,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidation(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        // Extrae errores de validación por campo
        Map<String, String> validationErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err ->
                validationErrors.put(err.getField(), err.getDefaultMessage())
        );

        ApiErrorDTO error = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Validation Error",
                "Invalid input data",
                getRequestPath(request),
                validationErrors
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDTO> handleConstraintViolation(
            ConstraintViolationException ex,
            WebRequest request) {

        Map<String, String> validationErrors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                validationErrors.put(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                )
        );

        ApiErrorDTO error = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Parameter Validation Error",
                "Invalid URL parameters",
                getRequestPath(request),
                validationErrors
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDTO> handleGenericException(
            Exception ex,
            WebRequest request) {

        ApiErrorDTO error = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "An unexpected error occurred: " + ex.getMessage(),
                getRequestPath(request),
                new HashMap<>()
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ProviderNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleProviderNotFound(ProviderNotFoundException ex, WebRequest request) {
        ApiErrorDTO errorDTO = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Provider not found",
                ex.getMessage(),
                request.getDescription(false),
                Map.of()
        );
        return new ResponseEntity<>(errorDTO, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DuplicateProviderException.class)
    public ResponseEntity<ApiErrorDTO> handleDuplicateProvider(DuplicateProviderException ex, WebRequest request) {
        ApiErrorDTO errorDTO = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Duplicate provider",
                ex.getMessage(),
                request.getDescription(false),
                Map.of()
        );
        return new ResponseEntity<>(errorDTO, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ProviderHasFruitsException.class)
    public ResponseEntity<ApiErrorDTO> handleProviderHasFruits(ProviderHasFruitsException ex, WebRequest request) {
        ApiErrorDTO errorDTO = new ApiErrorDTO(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Provider has associated fruits",
                ex.getMessage(),
                request.getDescription(false),
                Map.of()
        );
        return new ResponseEntity<>(errorDTO, HttpStatus.CONFLICT);
    }
}
