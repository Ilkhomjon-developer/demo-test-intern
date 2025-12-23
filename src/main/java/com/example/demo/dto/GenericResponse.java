package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Data
@Builder
@AllArgsConstructor
public class GenericResponse<T> {

    private boolean success;
    private int statusCode;
    private String message;
    private T data;

    // --- ResponseEntity bilan qaytaruvchi methodlar ---
    public static <T> ResponseEntity<GenericResponse<T>> empty() {
        return success(HttpStatus.NO_CONTENT, null);
    }

    public static <T> ResponseEntity<GenericResponse<T>> success(HttpStatus status, T data) {
        GenericResponse<T> body = GenericResponse.<T>builder()
                .success(true)
                .statusCode(status.value())
                .message("SUCCESS!")
                .data(data)
                .build();
        return ResponseEntity.status(status).body(body);
    }

    public static <T> ResponseEntity<GenericResponse<T>> error(HttpStatus status, String message) {
        GenericResponse<T> body = GenericResponse.<T>builder()
                .success(false)
                .statusCode(status.value())
                .message(message)
                .data(null)
                .build();
        return ResponseEntity.status(status).body(body);
    }

    public static <T> ResponseEntity<GenericResponse<T>> badRequest() {
        return error(HttpStatus.BAD_REQUEST, HttpStatus.BAD_REQUEST.getReasonPhrase());
    }

    public static <T> ResponseEntity<GenericResponse<T>> internalServerError() {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
    }
}
