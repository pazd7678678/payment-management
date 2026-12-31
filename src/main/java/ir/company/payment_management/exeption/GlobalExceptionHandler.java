package ir.company.payment_management.exeption;

import com.github.mfathi91.time.PersianDate;
import com.github.mfathi91.time.PersianDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DecimalStyle;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {




    String persianDate = DateTimeFormatter
            .ofPattern("yyyy/MM/dd HH:mm:ss")
            .format(PersianDateTime.now());

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handlePaymentNotFound(
            PaymentNotFoundException ex) {

        Map<String, Object> response = Map.of(
                "message", ex.getMessage(),
                "status", HttpStatus.CONFLICT.value(),
                "timestamp",persianDate
        );
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }
    @ExceptionHandler(DuplicatePaymentException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicatePaymentException(
            DuplicatePaymentException ex) {

        Map<String, Object> response = Map.of(
                "message", ex.getMessage(),
                "status", HttpStatus.CONFLICT.value(),
                "timestamp",persianDate
        );
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }
    @ExceptionHandler(InvalidPaymentStateException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidPaymentSateException(
            InvalidPaymentStateException ex) {

        Map<String, Object> response = Map.of(
                "message", ex.getMessage(),
                "status", HttpStatus.CONFLICT.value(),
                "timestamp",persianDate
        );
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }





    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String , Object>> handleValidationException(
            MethodArgumentNotValidException ex
    ){
        Map<String , String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField() , error.getDefaultMessage()));
        Map<String , Object> response = Map.of(
                "status" , HttpStatus.BAD_REQUEST.value(),
                "message" , "validation failed",
                "errors",errors,
                "timestamp",persianDate
        );
        return  ResponseEntity.badRequest().body(response);
    }
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String , Object>> handleOptimisticLocking(
            ObjectOptimisticLockingFailureException ex
    ){
        Map<String , Object> response = Map.of(
                "message","Payment was modified by another request.please retry.",
                "status",HttpStatus.CONFLICT.value(),
                "timeStamp",persianDate
        );
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    public ResponseEntity<Map<String, Object>> handleGeneralException(

            Exception ex) {
        Map<String, Object> response = Map.of(
                "message", "Internal Server Error",
                "status", HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "timestamp",persianDate

        );
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

}
