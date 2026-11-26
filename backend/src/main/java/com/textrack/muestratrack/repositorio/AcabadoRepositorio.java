package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Acabado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcabadoRepositorio extends JpaRepository<Acabado, Long> {

    List<Acabado> findByActivoOrderByNombreAsc(Boolean activo);
}
