package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Estado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoRepositorio extends JpaRepository<Estado, Long> {

    Optional<Estado> findByNombre(String nombre);
}
