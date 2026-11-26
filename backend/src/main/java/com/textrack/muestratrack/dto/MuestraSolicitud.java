package com.textrack.muestratrack.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos del formulario de registro (US-01). */
public record MuestraSolicitud(
        String numeroGuia,
        LocalDate fechaGuia,
        String numeroOrden,
        Long idCliente,
        String tipoPedido,
        Long idServicio,
        String tipoPrenda,
        String descripcion,
        Integer cantidad,
        Long idTipoTela,
        Long idTejido,
        Long idAcabado,
        BigDecimal pesoKg,
        Boolean tieneMuestraFisica) {
}
