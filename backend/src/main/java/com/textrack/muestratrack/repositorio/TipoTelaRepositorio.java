package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.TipoTela;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoTelaRepositorio extends JpaRepository<TipoTela, Long> {

    List<TipoTela> findByActivoOrderByNombreAsc(Boolean activo);
}
