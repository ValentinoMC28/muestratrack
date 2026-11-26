package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepositorio extends JpaRepository<Cliente, Long> {

    List<Cliente> findByActivoOrderByNombreAsc(Boolean activo);
}
