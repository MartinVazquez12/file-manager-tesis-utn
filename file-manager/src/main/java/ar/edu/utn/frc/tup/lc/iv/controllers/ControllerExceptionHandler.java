package ar.edu.utn.frc.tup.lc.iv.controllers;

import ar.edu.utn.frc.tup.lc.iv.dtos.common.ErrorApi;
import ar.edu.utn.frc.tup.lc.iv.exceptions.CustomException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.sql.Timestamp;
import java.time.ZonedDateTime;

/**
 * Global exception handler
 * for the application controllers.
 * This class handles specific exceptions
 * and general exceptions thrown within controllers,
 * providing appropriate HTTP responses with error details.
 */
@ControllerAdvice
@AllArgsConstructor
public class ControllerExceptionHandler {

    /**
     * Handles CustomException by returning an ErrorApi
     * with the exception message and status.
     *
     * @param e the CustomException thrown
     * @return ResponseEntity with ErrorApi and the exception's status
     */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorApi> handleCustomException(CustomException e) {
        ErrorApi error = buildError(e.getMessage(), e.getStatus());
        return ResponseEntity.status(e.getStatus()).body(error);
    }

    /**
     * Handles general exceptions (Exception.class).
     * Builds and returns an ErrorApi response
     * with the exception message and a 500 Internal Server Error status.
     *
     * @param e the Exception thrown
     * @return a ResponseEntity containing the ErrorApi and a 500 status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> handleError(Exception e) {
        ErrorApi error = buildError(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Handles validation exceptions by returning a 400 Bad Request
     * with an ErrorApi containing validation details.
     *
     * @param e the MethodArgumentNotValidException thrown
     * @return ResponseEntity with ErrorApi and 400 status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        ErrorApi error = buildError(e.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Helper method to build an ErrorApi object
     * with the provided message and status.
     *
     * @param message the error message
     * @param status  the HTTP status
     * @return an ErrorApi object containing the error details
     */
    private ErrorApi buildError(String message, HttpStatus status) {
        return ErrorApi.builder()
                .timestamp(String.valueOf(Timestamp.from(ZonedDateTime.now().toInstant())))
                .error(status.getReasonPhrase())
                .status(status.value())
                .message(message)
                .build();
    }
}
