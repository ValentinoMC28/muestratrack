package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioRepositorio extends JpaRepository<Servicio, Long> {

    List<Servicio> findAllByOrderByNombreAsc();
}
