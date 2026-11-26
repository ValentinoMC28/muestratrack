package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Historial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialRepositorio extends JpaRepository<Historial, Long> {

    List<Historial> findByMuestraIdOrderByFechaHoraAscIdAsc(Long idMuestra);
}
