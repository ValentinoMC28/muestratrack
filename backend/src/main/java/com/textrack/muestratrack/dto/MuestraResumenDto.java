package com.textrack.muestratrack.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MuestraResumenDto(
        Long id,
        String numeroGuia,
        String cliente,
        String tipoPrenda,
        String area,
        String responsable,
        String estado,
        String estadoEtiqueta,
        BigDecimal pesoKg,
        LocalDateTime fechaIngreso) {
}
