package com.kortega90.templatecrudjava25.controller.handle;

import com.kortega90.templatecrudjava25.dto.error.CustomError;
import com.kortega90.templatecrudjava25.dto.error.ValidationError;
import com.kortega90.templatecrudjava25.service.exceptions.DatabaseException;
import com.kortega90.templatecrudjava25.service.exceptions.ForbiddenException;
import com.kortega90.templatecrudjava25.service.exceptions.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;

@ControllerAdvice
public class ControllerExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<CustomError> resourceNotFound(ResourceNotFoundException e, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, e, request);
    }

    @ExceptionHandler(DatabaseException.class)
    public ResponseEntity<CustomError> database(DatabaseException e, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, e, request);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<CustomError> forbidden(ForbiddenException e, HttpServletRequest request) {
        return error(HttpStatus.FORBIDDEN, e, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CustomError> methodArgumentNotValid(MethodArgumentNotValidException e,
                                                              HttpServletRequest request) {
        HttpStatus status = HttpStatus.UNPROCESSABLE_ENTITY;
        ValidationError error = new ValidationError(Instant.now(), status.value(), "Dados invalidos",
                request.getRequestURI());
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            error.addError(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(HttpMessageNotWritableException.class)
    public ResponseEntity<CustomError> serialization(HttpMessageNotWritableException e, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao serializar resposta", request, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CustomError> all(Exception e, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado", request, e.getMessage());
    }

    private ResponseEntity<CustomError> error(HttpStatus status, RuntimeException e, HttpServletRequest request) {
        String details = e.getCause() != null ? e.getCause().getMessage() : null;
        return build(status, e.getMessage(), request, details);
    }

    private ResponseEntity<CustomError> build(HttpStatus status, String message, HttpServletRequest request,
                                              String details) {
        CustomError error = new CustomError(Instant.now(), status.value(), message, request.getRequestURI(), details);
        return ResponseEntity.status(status).body(error);
    }
}
