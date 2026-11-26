package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.OrdenServicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrdenServicioRepositorio extends JpaRepository<OrdenServicio, Long> {

    Optional<OrdenServicio> findFirstByNumeroOrdenAndClienteId(String numeroOrden, Long idCliente);
}
