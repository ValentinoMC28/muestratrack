package com.textrack.muestratrack.dto;

import java.time.LocalDateTime;

public record HistorialDto(
        LocalDateTime fechaHora,
        String usuario,
        String tipoEvento,
        String estadoAnterior,
        String estadoNuevo,
        String areaOrigen,
        String areaDestino,
        String detalle) {
}
