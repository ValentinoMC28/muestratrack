package com.textrack.muestratrack.servicio;

import com.textrack.muestratrack.dto.CatalogosDto;
import com.textrack.muestratrack.dto.ItemDto;
import com.textrack.muestratrack.dto.ServicioDto;
import com.textrack.muestratrack.dto.UsuarioDto;
import com.textrack.muestratrack.entidad.Usuario;
import com.textrack.muestratrack.entidad.ValorCatalogo;
import com.textrack.muestratrack.repositorio.AcabadoRepositorio;
import com.textrack.muestratrack.repositorio.ClienteRepositorio;
import com.textrack.muestratrack.repositorio.ServicioRepositorio;
import com.textrack.muestratrack.repositorio.TejidoRepositorio;
import com.textrack.muestratrack.repositorio.TipoTelaRepositorio;
import com.textrack.muestratrack.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Entrega al frontend las listas para los desplegables del formulario. */
@Service
public class CatalogoServicio {

    private final ClienteRepositorio clienteRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final TipoTelaRepositorio tipoTelaRepositorio;
    private final TejidoRepositorio tejidoRepositorio;
    private final AcabadoRepositorio acabadoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final BigDecimal limitePesoKg;

    public CatalogoServicio(ClienteRepositorio clienteRepositorio,
                            ServicioRepositorio servicioRepositorio,
                            TipoTelaRepositorio tipoTelaRepositorio,
                            TejidoRepositorio tejidoRepositorio,
                            AcabadoRepositorio acabadoRepositorio,
                            UsuarioRepositorio usuarioRepositorio,
                            @Value("${muestratrack.limite-peso-kg:20}") BigDecimal limitePesoKg) {
        this.clienteRepositorio = clienteRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.tipoTelaRepositorio = tipoTelaRepositorio;
        this.tejidoRepositorio = tejidoRepositorio;
        this.acabadoRepositorio = acabadoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.limitePesoKg = limitePesoKg;
    }

    @Transactional(readOnly = true)
    public CatalogosDto obtener() {
        List<ServicioDto> servicios = new ArrayList<>();
        servicioRepositorio.findAllByOrderByNombreAsc().forEach(s -> servicios.add(new ServicioDto(
                s.getId(), s.getNombre(), s.getArea().getNombre(), s.getResponsable().getNombreCompleto())));

        List<UsuarioDto> usuarios = new ArrayList<>();
        for (Usuario u : usuarioRepositorio.findByActivoOrderByNombreCompletoAsc(Boolean.TRUE)) {
            usuarios.add(new UsuarioDto(
                    u.getId(), u.getNombreCompleto(), u.getRol().getNombre(),
                    u.getArea() == null ? null : u.getArea().getNombre(),
                    u.getArea() == null ? null : u.getArea().getId()));
        }
        return new CatalogosDto(
                items(clienteRepositorio.findByActivoOrderByNombreAsc(Boolean.TRUE)),
                servicios,
                items(tipoTelaRepositorio.findByActivoOrderByNombreAsc(Boolean.TRUE)),
                items(tejidoRepositorio.findByActivoOrderByNombreAsc(Boolean.TRUE)),
                items(acabadoRepositorio.findByActivoOrderByNombreAsc(Boolean.TRUE)),
                usuarios,
                limitePesoKg);
    }

    private static List<ItemDto> items(List<? extends ValorCatalogo> valores) {
        List<ItemDto> resultado = new ArrayList<>();
        for (ValorCatalogo v : valores) {
            resultado.add(new ItemDto(v.getId(), v.getNombre()));
        }
        return resultado;
    }
}
