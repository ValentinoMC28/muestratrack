package com.textrack.muestratrack.entidad;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Guarda los booleanos como CHAR(1): 'S' o 'N', como indica la guia de dominio. */
@Converter
public class SiNoConverter implements AttributeConverter<Boolean, String> {

    @Override
    public String convertToDatabaseColumn(Boolean valor) {
        return Boolean.TRUE.equals(valor) ? "S" : "N";
    }

    @Override
    public Boolean convertToEntityAttribute(String valor) {
        return "S".equals(valor);
    }
}
