package com.textrack.muestratrack.excepcion;

import com.textrack.muestratrack.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ErrorNegocioException.class)
    public ResponseEntity<ErrorDto> negocio(ErrorNegocioException e) {
        return ResponseEntity.status(e.getEstado()).body(new ErrorDto(e.getMessage(), e.getErrores()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorDto> datosInvalidos(Exception e) {
        LOG.warn("Solicitud no valida: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorDto("Los datos enviados no son válidos. Revisa los campos del formulario.", Map.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> inesperado(Exception e) {
        LOG.error("Error inesperado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorDto("Ocurrió un error inesperado. Intenta de nuevo.", Map.of()));
    }
}
