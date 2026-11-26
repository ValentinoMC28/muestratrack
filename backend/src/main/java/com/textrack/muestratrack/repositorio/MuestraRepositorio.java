package com.textrack.muestratrack.repositorio;

import com.textrack.muestratrack.entidad.Muestra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MuestraRepositorio extends JpaRepository<Muestra, Long> {

    /** Busca por numero de guia o por nombre de la empresa, sin distinguir mayusculas. */
    @Query("select m from Muestra m "
            + "where lower(m.numeroGuia) like lower(concat('%', :texto, '%')) "
            + "or lower(m.cliente.nombre) like lower(concat('%', :texto, '%')) "
            + "order by m.fechaIngreso desc, m.id desc")
    List<Muestra> buscar(@Param("texto") String texto);
}
