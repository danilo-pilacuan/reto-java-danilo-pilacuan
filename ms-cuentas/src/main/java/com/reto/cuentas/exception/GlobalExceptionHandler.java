package com.reto.cuentas.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorBody> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return construir(HttpStatus.NOT_FOUND, "RECURSO_NO_ENCONTRADO", ex.getMessage(),
                "Verifique el identificador solicitado");
    }

    @ExceptionHandler(SaldoNoDisponibleException.class)
    public ResponseEntity<ErrorBody> manejarSaldoNoDisponible(SaldoNoDisponibleException ex) {
        return construir(HttpStatus.CONFLICT, "SALDO_NO_DISPONIBLE", ex.getMessage(),
                "El retiro excede el saldo disponible de la cuenta");
    }

    @ExceptionHandler(ConflictoNegocioException.class)
    public ResponseEntity<ErrorBody> manejarConflicto(ConflictoNegocioException ex) {
        return construir(HttpStatus.CONFLICT, "CONFLICTO_NEGOCIO", ex.getMessage(),
                "La operacion entra en conflicto con el estado actual");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> manejarValidacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return construir(HttpStatus.BAD_REQUEST, "ERROR_VALIDACION", "Solicitud invalida", detalle);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> manejarGenerico(Exception ex) {
        log.error("Error interno no controlado", ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                "Error interno del servidor", "Contacte al administrador");
    }

    private ResponseEntity<ErrorBody> construir(HttpStatus status, String codigo, String mensaje,
                                                String detalle) {
        return ResponseEntity.status(status)
                .body(new ErrorBody(LocalDateTime.now(), codigo, mensaje, detalle));
    }
}
