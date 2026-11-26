package com.textrack.muestratrack.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record MuestraDetalleDto(
        Long id,
        String numeroGuia,
        LocalDate fechaGuia,
        String numeroOrden,
        String cliente,
        String tipoPedido,
        String servicio,
        String tipoPrenda,
        String descripcion,
        Integer cantidad,
        String tipoTela,
        String tejido,
        String acabado,
        BigDecimal pesoKg,
        boolean tieneMuestraFisica,
        boolean urgente,
        String estado,
        String estadoEtiqueta,
        String area,
        String responsable,
        LocalDateTime fechaIngreso,
        List<String> pendientes,
        List<HistorialDto> historial,
        List<EstadoOpcionDto> estadosPermitidos) {
}
