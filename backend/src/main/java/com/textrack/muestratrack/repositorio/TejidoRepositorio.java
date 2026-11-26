package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Tejido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TejidoRepositorio extends JpaRepository<Tejido, Long> {

    List<Tejido> findByActivoOrderByNombreAsc(Boolean activo);
}
