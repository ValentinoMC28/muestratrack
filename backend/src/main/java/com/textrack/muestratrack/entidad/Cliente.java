package com.textrack.muestratrack.entidad;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "cliente")
@AttributeOverride(name = "id", column = @Column(name = "id_cliente"))
public class Cliente extends ValorCatalogo {
}
