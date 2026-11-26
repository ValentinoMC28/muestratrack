package com.textrack.muestratrack.dto;

/** Respuesta del registro: la muestra creada y, si corresponde, el aviso de derivacion (US-03). */
public record RegistroRespuestaDto(String mensaje, String aviso, MuestraDetalleDto muestra) {
}
