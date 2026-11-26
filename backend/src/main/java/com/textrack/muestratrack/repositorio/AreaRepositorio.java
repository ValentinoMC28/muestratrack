package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Area;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AreaRepositorio extends JpaRepository<Area, Long> {

    Optional<Area> findByNombre(String nombre);
}
