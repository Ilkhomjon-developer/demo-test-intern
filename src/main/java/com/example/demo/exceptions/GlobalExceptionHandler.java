package com.example.demo.exceptions;

import com.example.demo.dto.GenericResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<?> handleUnauthorized(UnauthorizedException e) {
        return GenericResponse.error(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<?> handleForbidden(ForbiddenException e) {
        return GenericResponse.error(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<?> handleBadRequest(BadRequestException e) {
        return GenericResponse.error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException e) {
        return GenericResponse.error(
                HttpStatus.BAD_REQUEST,
                "missing_field"
        );
    }

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<?> handleNotFound(CardNotFoundException e) {
        return GenericResponse.error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(CardExsistException.class)
    public ResponseEntity<?> handleExsist(CardExsistException e) {
        return GenericResponse.error(HttpStatus.OK, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponse<Void>> handleException(Exception e) {
        e.printStackTrace(); // Consoleda to'liq xatolikni ko'rish uchun
        return GenericResponse.error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                e.getMessage()
        );
    }


}
