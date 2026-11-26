package com.textrack.muestratrack.excepcion;

import org.springframework.http.HttpStatus;

import java.util.Map;

/** Error de negocio con el codigo HTTP y los mensajes que debe ver el usuario. */
public class ErrorNegocioException extends RuntimeException {

    private final HttpStatus estado;
    private final transient Map<String, String> errores;

    public ErrorNegocioException(HttpStatus estado, String mensaje) {
        this(estado, mensaje, Map.of());
    }

    public ErrorNegocioException(HttpStatus estado, String mensaje, Map<String, String> errores) {
        super(mensaje);
        this.estado = estado;
        this.errores = errores;
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
