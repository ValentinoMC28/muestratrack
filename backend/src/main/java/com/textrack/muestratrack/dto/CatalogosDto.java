package com.textrack.muestratrack.dto;

import java.math.BigDecimal;
import java.util.List;

public record CatalogosDto(
        List<ItemDto> clientes,
        List<ServicioDto> servicios,
        List<ItemDto> tiposTela,
        List<ItemDto> tejidos,
        List<ItemDto> acabados,
        List<UsuarioDto> usuarios,
        BigDecimal limitePesoKg) {
}
