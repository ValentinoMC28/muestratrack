package com.textrack.muestratrack.entidad;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipo_tela")
@AttributeOverride(name = "id", column = @Column(name = "id_tipo_tela"))
public class TipoTela extends ValorCatalogo {
}
