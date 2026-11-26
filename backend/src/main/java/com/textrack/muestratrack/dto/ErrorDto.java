package com.textrack.muestratrack.dto;

import java.util.Map;

public record ErrorDto(String mensaje, Map<String, String> errores) {
}
