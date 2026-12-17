package com.reto.cuentas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class IllegalArgumentAdvice {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorBody> manejarArgumentoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorBody(LocalDateTime.now(), "ERROR_VALIDACION",
                        "Solicitud invalida", ex.getMessage()));
    }
}
