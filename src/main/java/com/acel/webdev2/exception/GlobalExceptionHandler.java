
package com.acel.webdev2.exception;

import com.acel.webdev2.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {

        List<ErrorResponse.FieldErrorItem> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorResponse.FieldErrorItem(
                        error.getField(), error.getDefaultMessage()))
                .toList();

        return org.springframework.http.ResponseEntity
                .badRequest()
                .body(new ErrorResponse(400, "Validation failed", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleUnreadableRequest(
            HttpMessageNotReadableException ex) {
        return org.springframework.http.ResponseEntity
                .badRequest()
                .body(new ErrorResponse(400, "Request body is invalid.", null));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleConflict(
            DataIntegrityViolationException ex) {
        return org.springframework.http.ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(409,
                        "The change conflicts with existing related records.", null));
    }

    @ExceptionHandler(TaskNotFoundException.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleNotFound(TaskNotFoundException ex) {

        return org.springframework.http.ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(404, ex.getMessage(), null));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleInvalidQuery(
            IllegalArgumentException ex) {
        return org.springframework.http.ResponseEntity
                .badRequest()
                .body(new ErrorResponse(400, ex.getMessage(), null));
    }

    @ExceptionHandler(Exception.class)
    public org.springframework.http.ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {

        logger.error("Unexpected request failure", ex);

        return org.springframework.http.ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(500, "An unexpected error occurred.", null));
    }
}
