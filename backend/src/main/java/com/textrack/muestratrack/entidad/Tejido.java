package com.textrack.muestratrack.entidad;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "tejido")
@AttributeOverride(name = "id", column = @Column(name = "id_tejido"))
public class Tejido extends ValorCatalogo {
}
