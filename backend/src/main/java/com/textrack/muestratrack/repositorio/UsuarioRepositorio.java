package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    List<Usuario> findByActivoOrderByNombreCompletoAsc(Boolean activo);

    Optional<Usuario> findFirstByAreaNombreAndRolNombre(String nombreArea, String nombreRol);
}
