package cat.itacademy.s04.s02.n01.fruit.exception;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorDTO(@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
                          LocalDateTime timestamp,

                          int status,

                          String error,

                          String message,

                          String path,

                          Map<String, String> validationErrors) {
}
