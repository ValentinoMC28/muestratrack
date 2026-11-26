package com.textrack.muestratrack.controlador;

import com.textrack.muestratrack.dto.CambioEstadoSolicitud;
import com.textrack.muestratrack.dto.MuestraDetalleDto;
import com.textrack.muestratrack.dto.MuestraResumenDto;
import com.textrack.muestratrack.dto.MuestraSolicitud;
import com.textrack.muestratrack.dto.RegistroRespuestaDto;
import com.textrack.muestratrack.servicio.MuestraServicio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API de muestras. Hasta el Sprint 2 (login, US-08) el usuario activo llega en el
 * encabezado X-Usuario-Id, elegido en la barra superior de la aplicacion.
 */
@RestController
@RequestMapping("/api/muestras")
public class MuestraControlador {

    private static final String ENCABEZADO_USUARIO = "X-Usuario-Id";

    private final MuestraServicio muestraServicio;

    public MuestraControlador(MuestraServicio muestraServicio) {
        this.muestraServicio = muestraServicio;
    }

    @PostMapping
    public ResponseEntity<RegistroRespuestaDto> registrar(
            @RequestHeader(name = ENCABEZADO_USUARIO, required = false) Long idUsuario,
            @RequestBody MuestraSolicitud solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(muestraServicio.registrar(solicitud, idUsuario));
    }

    @GetMapping
    public List<MuestraResumenDto> buscar(@RequestParam(name = "q", required = false) String texto) {
        return muestraServicio.buscar(texto);
    }

    @GetMapping("/{id}")
    public MuestraDetalleDto detalle(@PathVariable("id") Long id) {
        return muestraServicio.detalle(id);
    }

    @PostMapping("/{id}/estado")
    public MuestraDetalleDto cambiarEstado(
            @PathVariable("id") Long id,
            @RequestHeader(name = ENCABEZADO_USUARIO, required = false) Long idUsuario,
            @RequestBody CambioEstadoSolicitud solicitud) {
        return muestraServicio.cambiarEstado(id, solicitud.idEstadoNuevo(), idUsuario);
    }
}
