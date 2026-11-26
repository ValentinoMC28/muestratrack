package com.textrack.muestratrack.servicio;

import com.textrack.muestratrack.dto.EstadoOpcionDto;
import com.textrack.muestratrack.dto.HistorialDto;
import com.textrack.muestratrack.dto.MuestraDetalleDto;
import com.textrack.muestratrack.dto.MuestraResumenDto;
import com.textrack.muestratrack.dto.MuestraSolicitud;
import com.textrack.muestratrack.dto.RegistroRespuestaDto;
import com.textrack.muestratrack.entidad.Acabado;
import com.textrack.muestratrack.entidad.Area;
import com.textrack.muestratrack.entidad.Cliente;
import com.textrack.muestratrack.entidad.Estado;
import com.textrack.muestratrack.entidad.Historial;
import com.textrack.muestratrack.entidad.Muestra;
import com.textrack.muestratrack.entidad.OrdenServicio;
import com.textrack.muestratrack.entidad.Servicio;
import com.textrack.muestratrack.entidad.Tejido;
import com.textrack.muestratrack.entidad.TipoTela;
import com.textrack.muestratrack.entidad.Usuario;
import com.textrack.muestratrack.excepcion.ErrorNegocioException;
import com.textrack.muestratrack.repositorio.AcabadoRepositorio;
import com.textrack.muestratrack.repositorio.AreaRepositorio;
import com.textrack.muestratrack.repositorio.ClienteRepositorio;
import com.textrack.muestratrack.repositorio.EstadoRepositorio;
import com.textrack.muestratrack.repositorio.HistorialRepositorio;
import com.textrack.muestratrack.repositorio.MuestraRepositorio;
import com.textrack.muestratrack.repositorio.OrdenServicioRepositorio;
import com.textrack.muestratrack.repositorio.ServicioRepositorio;
import com.textrack.muestratrack.repositorio.TejidoRepositorio;
import com.textrack.muestratrack.repositorio.TipoTelaRepositorio;
import com.textrack.muestratrack.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reglas del Sprint 1: registro de muestras (US-01), derivacion por peso (US-03),
 * consulta de estado (US-02) y actualizacion de estado con historial (US-06).
 */
@Service
public class MuestraServicio {

    public static final String ESTADO_INICIAL = "Ingresado";
    public static final String AREA_PRODUCCION = "Producción de tela";
    public static final String ROL_ENCARGADO_AREA = "Encargado de área";

    /** Flujo permitido: cada estado solo puede pasar al siguiente. */
    private static final Map<String, String> SIGUIENTE_ESTADO = Map.of(
            "Ingresado", "En proceso",
            "En proceso", "Finalizado",
            "Finalizado", "Disponible para recoger");

    private final MuestraRepositorio muestraRepositorio;
    private final HistorialRepositorio historialRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final ServicioRepositorio servicioRepositorio;
    private final TipoTelaRepositorio tipoTelaRepositorio;
    private final TejidoRepositorio tejidoRepositorio;
    private final AcabadoRepositorio acabadoRepositorio;
    private final OrdenServicioRepositorio ordenServicioRepositorio;
    private final AreaRepositorio areaRepositorio;
    private final EstadoRepositorio estadoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final BigDecimal limitePesoKg;

    public MuestraServicio(MuestraRepositorio muestraRepositorio,
                           HistorialRepositorio historialRepositorio,
                           ClienteRepositorio clienteRepositorio,
                           ServicioRepositorio servicioRepositorio,
                           TipoTelaRepositorio tipoTelaRepositorio,
                           TejidoRepositorio tejidoRepositorio,
                           AcabadoRepositorio acabadoRepositorio,
                           OrdenServicioRepositorio ordenServicioRepositorio,
                           AreaRepositorio areaRepositorio,
                           EstadoRepositorio estadoRepositorio,
                           UsuarioRepositorio usuarioRepositorio,
                           @Value("${muestratrack.limite-peso-kg:20}") BigDecimal limitePesoKg) {
        this.muestraRepositorio = muestraRepositorio;
        this.historialRepositorio = historialRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.servicioRepositorio = servicioRepositorio;
        this.tipoTelaRepositorio = tipoTelaRepositorio;
        this.tejidoRepositorio = tejidoRepositorio;
        this.acabadoRepositorio = acabadoRepositorio;
        this.ordenServicioRepositorio = ordenServicioRepositorio;
        this.areaRepositorio = areaRepositorio;
        this.estadoRepositorio = estadoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.limitePesoKg = limitePesoKg;
    }

    // ------------------------------------------------------------------ US-01 y US-03

    @Transactional
    public RegistroRespuestaDto registrar(MuestraSolicitud solicitud, Long idUsuario) {
        Usuario usuario = obtenerUsuario(idUsuario);
        validarSolicitud(solicitud);

        Cliente cliente = clienteRepositorio.findById(solicitud.idCliente())
                .orElseThrow(() -> errorCampo("idCliente", "Selecciona el cliente.", "Cliente"));
        Servicio servicio = servicioRepositorio.findById(solicitud.idServicio())
                .orElseThrow(() -> errorCampo("idServicio", "Selecciona el tipo de servicio.", "Tipo de servicio"));
        Estado ingresado = estadoRepositorio.findByNombre(ESTADO_INICIAL)
                .orElseThrow(() -> new IllegalStateException("Falta el estado " + ESTADO_INICIAL));

        Muestra muestra = new Muestra();
        muestra.setNumeroGuia(solicitud.numeroGuia().trim());
        muestra.setFechaGuia(solicitud.fechaGuia());
        muestra.setCliente(cliente);
        muestra.setTipoPedido(solicitud.tipoPedido());
        muestra.setServicio(servicio);
        muestra.setTipoPrenda(limpiar(solicitud.tipoPrenda()));
        muestra.setDescripcion(limpiar(solicitud.descripcion()));
        muestra.setCantidad(solicitud.cantidad());
        muestra.setPesoKg(solicitud.pesoKg());
        muestra.setTieneMuestraFisica(solicitud.tieneMuestraFisica() == null || solicitud.tieneMuestraFisica());
        muestra.setEstado(ingresado);
        muestra.setUrgente(Boolean.FALSE);
        muestra.setFechaIngreso(LocalDateTime.now());

        // Datos tecnicos opcionales: pueden quedar pendientes (escenario 3 de la US-01)
        if (solicitud.idTipoTela() != null) {
            TipoTela tela = tipoTelaRepositorio.findById(solicitud.idTipoTela())
                    .orElseThrow(() -> errorCampo("idTipoTela", "El tipo de tela no existe.", "Tipo de tela"));
            muestra.setTipoTela(tela);
        }
        if (solicitud.idTejido() != null) {
            Tejido tejido = tejidoRepositorio.findById(solicitud.idTejido())
                    .orElseThrow(() -> errorCampo("idTejido", "El tejido no existe.", "Tejido"));
            muestra.setTejido(tejido);
        }
        if (solicitud.idAcabado() != null) {
            Acabado acabado = acabadoRepositorio.findById(solicitud.idAcabado())
                    .orElseThrow(() -> errorCampo("idAcabado", "El acabado no existe.", "Acabado"));
            muestra.setAcabado(acabado);
        }
        if (!esVacio(solicitud.numeroOrden())) {
            String numeroOrden = solicitud.numeroOrden().trim();
            OrdenServicio orden = ordenServicioRepositorio
                    .findFirstByNumeroOrdenAndClienteId(numeroOrden, cliente.getId())
                    .orElseGet(() -> {
                        OrdenServicio nueva = new OrdenServicio();
                        nueva.setNumeroOrden(numeroOrden);
                        nueva.setCliente(cliente);
                        return ordenServicioRepositorio.save(nueva);
                    });
            muestra.setOrden(orden);
        }

        // Area y responsable iniciales segun el servicio; la regla de peso puede derivar a produccion
        Area areaServicio = servicio.getArea();
        Area areaFinal = areaServicio;
        Usuario responsable = servicio.getResponsable();
        boolean porPeso = solicitud.pesoKg().compareTo(limitePesoKg) > 0;
        boolean porProduccion = "PRODUCCION".equals(solicitud.tipoPedido());
        boolean derivada = false;
        if (porPeso || porProduccion) {
            Area produccion = areaRepositorio.findByNombre(AREA_PRODUCCION)
                    .orElseThrow(() -> new IllegalStateException("Falta el area " + AREA_PRODUCCION));
            derivada = !produccion.getId().equals(areaServicio.getId());
            areaFinal = produccion;
            responsable = usuarioRepositorio
                    .findFirstByAreaNombreAndRolNombre(AREA_PRODUCCION, ROL_ENCARGADO_AREA)
                    .orElse(responsable);
        }
        muestra.setAreaActual(areaFinal);
        muestra.setResponsable(responsable);
        muestra = muestraRepositorio.save(muestra);

        registrarHistorial(muestra, usuario, Historial.REGISTRO, null, ingresado, null, areaServicio,
                "Registro de la muestra " + muestra.getNumeroGuia());

        String aviso = null;
        if (derivada) {
            String motivo = porPeso
                    ? "por peso: " + texto(solicitud.pesoKg()) + " kg (límite " + texto(limitePesoKg) + " kg)"
                    : "por ser un pedido de producción";
            registrarHistorial(muestra, usuario, Historial.DERIVACION, null, null, areaServicio, areaFinal,
                    "Derivada a " + areaFinal.getNombre() + " " + motivo);
            String fisica = Boolean.TRUE.equals(muestra.getTieneMuestraFisica()) ? "Sí" : "No";
            String razon = porPeso
                    ? "pesa " + texto(solicitud.pesoKg()) + " kg (más de " + texto(limitePesoKg) + " kg)"
                    : "es un pedido de producción";
            aviso = "Aviso para recepción: La muestra " + muestra.getNumeroGuia() + " " + razon
                    + ". Dirija al cliente al área de producción. Muestra física del cliente: " + fisica + ".";
        }

        return new RegistroRespuestaDto(
                "Muestra " + muestra.getNumeroGuia() + " registrada correctamente.", aviso, armarDetalle(muestra));
    }

    private void validarSolicitud(MuestraSolicitud s) {
        Map<String, String> errores = new LinkedHashMap<>();
        Map<String, String> etiquetas = new LinkedHashMap<>();
        if (esVacio(s.numeroGuia())) {
            errores.put("numeroGuia", "Ingresa el número de guía.");
            etiquetas.put("numeroGuia", "N.° de guía");
        } else if (s.numeroGuia().trim().length() > 30) {
            errores.put("numeroGuia", "El número de guía no puede superar 30 caracteres.");
            etiquetas.put("numeroGuia", "N.° de guía");
        }
        if (s.idCliente() == null) {
            errores.put("idCliente", "Selecciona el cliente.");
            etiquetas.put("idCliente", "Cliente");
        }
        if (!"MUESTRA".equals(s.tipoPedido()) && !"PRODUCCION".equals(s.tipoPedido())) {
            errores.put("tipoPedido", "Selecciona el tipo de pedido.");
            etiquetas.put("tipoPedido", "Tipo de pedido");
        }
        if (s.idServicio() == null) {
            errores.put("idServicio", "Selecciona el tipo de servicio.");
            etiquetas.put("idServicio", "Tipo de servicio");
        }
        if (s.pesoKg() == null || s.pesoKg().compareTo(BigDecimal.ZERO) <= 0) {
            errores.put("pesoKg", "El peso debe ser mayor a 0 kg.");
            etiquetas.put("pesoKg", "Peso (kg)");
        } else if (s.pesoKg().compareTo(new BigDecimal("999999.99")) > 0) {
            errores.put("pesoKg", "El peso ingresado es demasiado grande.");
            etiquetas.put("pesoKg", "Peso (kg)");
        }
        if (s.cantidad() != null && (s.cantidad() <= 0 || s.cantidad() > 999999)) {
            errores.put("cantidad", "La cantidad debe ser un número entre 1 y 999999.");
            etiquetas.put("cantidad", "Cantidad");
        }
        if (s.tipoPrenda() != null && s.tipoPrenda().trim().length() > 60) {
            errores.put("tipoPrenda", "El tipo de prenda no puede superar 60 caracteres.");
            etiquetas.put("tipoPrenda", "Tipo de prenda");
        }
        if (s.descripcion() != null && s.descripcion().trim().length() > 300) {
            errores.put("descripcion", "La descripción no puede superar 300 caracteres.");
            etiquetas.put("descripcion", "Descripción");
        }
        if (s.numeroOrden() != null && s.numeroOrden().trim().length() > 30) {
            errores.put("numeroOrden", "La orden de servicio no puede superar 30 caracteres.");
            etiquetas.put("numeroOrden", "Orden de servicio");
        }
        if (!errores.isEmpty()) {
            throw new ErrorNegocioException(HttpStatus.BAD_REQUEST,
                    "No se registró la muestra. Corrige los campos marcados: " + unir(new ArrayList<>(etiquetas.values())),
                    errores);
        }
    }

    private ErrorNegocioException errorCampo(String campo, String mensajeCampo, String etiqueta) {
        return new ErrorNegocioException(HttpStatus.BAD_REQUEST,
                "No se registró la muestra. Corrige los campos marcados: " + etiqueta + ".",
                Map.of(campo, mensajeCampo));
    }

    // ------------------------------------------------------------------ US-02

    @Transactional(readOnly = true)
    public List<MuestraResumenDto> buscar(String texto) {
        if (esVacio(texto)) {
            throw new ErrorNegocioException(HttpStatus.BAD_REQUEST,
                    "Ingresa un número de guía o el nombre de la empresa.");
        }
        List<Muestra> encontradas = muestraRepositorio.buscar(texto.trim());
        if (encontradas.isEmpty()) {
            throw new ErrorNegocioException(HttpStatus.NOT_FOUND,
                    "No se encontró ninguna muestra con ese dato.");
        }
        List<MuestraResumenDto> resultado = new ArrayList<>();
        for (Muestra m : encontradas) {
            resultado.add(new MuestraResumenDto(
                    m.getId(), m.getNumeroGuia(), m.getCliente().getNombre(), m.getTipoPrenda(),
                    m.getAreaActual().getNombre(), m.getResponsable().getNombreCompleto(),
                    m.getEstado().getNombre(), etiquetaEstado(m.getAreaActual(), m.getEstado()),
                    m.getPesoKg(), m.getFechaIngreso()));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public MuestraDetalleDto detalle(Long id) {
        return armarDetalle(obtenerMuestra(id));
    }

    // ------------------------------------------------------------------ US-06

    @Transactional
    public MuestraDetalleDto cambiarEstado(Long idMuestra, Long idEstadoNuevo, Long idUsuario) {
        Usuario usuario = obtenerUsuario(idUsuario);
        Muestra muestra = obtenerMuestra(idMuestra);
        Area area = muestra.getAreaActual();

        if (usuario.getArea() == null || !usuario.getArea().getId().equals(area.getId())) {
            throw new ErrorNegocioException(HttpStatus.FORBIDDEN,
                    "La muestra está en " + area.getNombre()
                            + ". Solo el personal de esa área puede actualizar su estado.");
        }
        if (idEstadoNuevo == null) {
            throw new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Selecciona un estado válido.");
        }
        List<EstadoOpcionDto> permitidos = estadosPermitidos(muestra);
        EstadoOpcionDto elegido = null;
        for (EstadoOpcionDto opcion : permitidos) {
            if (opcion.id().equals(idEstadoNuevo)) {
                elegido = opcion;
            }
        }
        if (elegido == null) {
            throw new ErrorNegocioException(HttpStatus.BAD_REQUEST,
                    "El estado seleccionado no corresponde a las opciones disponibles para "
                            + area.getNombre() + ". Selecciona un estado válido.");
        }
        Estado anterior = muestra.getEstado();
        Estado nuevo = estadoRepositorio.findById(idEstadoNuevo)
                .orElseThrow(() -> new ErrorNegocioException(HttpStatus.BAD_REQUEST, "Selecciona un estado válido."));
        muestra.setEstado(nuevo);
        muestraRepositorio.save(muestra);
        registrarHistorial(muestra, usuario, Historial.CAMBIO_ESTADO, anterior, nuevo, null, null,
                "Estado en " + area.getNombre() + ": " + etiquetaEstado(area, anterior)
                        + " → " + etiquetaEstado(area, nuevo));
        return armarDetalle(muestra);
    }

    // ------------------------------------------------------------------ apoyo

    /** En laboratorio "En proceso" se muestra como "En desarrollo de color" y en efectos como "En efecto". */
    public static String etiquetaEstado(Area area, Estado estado) {
        if ("En proceso".equals(estado.getNombre())) {
            if ("Laboratorio".equals(area.getNombre())) {
                return "En desarrollo de color";
            }
            if ("Efectos".equals(area.getNombre())) {
                return "En efecto";
            }
        }
        return estado.getNombre();
    }

    private List<EstadoOpcionDto> estadosPermitidos(Muestra muestra) {
        List<EstadoOpcionDto> opciones = new ArrayList<>();
        String siguiente = SIGUIENTE_ESTADO.get(muestra.getEstado().getNombre());
        if (siguiente != null) {
            estadoRepositorio.findByNombre(siguiente).ifPresent(e ->
                    opciones.add(new EstadoOpcionDto(e.getId(), e.getNombre(),
                            etiquetaEstado(muestra.getAreaActual(), e))));
        }
        return opciones;
    }

    private MuestraDetalleDto armarDetalle(Muestra m) {
        List<HistorialDto> historial = new ArrayList<>();
        for (Historial h : historialRepositorio.findByMuestraIdOrderByFechaHoraAscIdAsc(m.getId())) {
            historial.add(new HistorialDto(
                    h.getFechaHora(), h.getUsuario().getNombreCompleto(), h.getTipoEvento(),
                    h.getEstadoAnterior() == null ? null : h.getEstadoAnterior().getNombre(),
                    h.getEstadoNuevo() == null ? null : h.getEstadoNuevo().getNombre(),
                    h.getAreaOrigen() == null ? null : h.getAreaOrigen().getNombre(),
                    h.getAreaDestino() == null ? null : h.getAreaDestino().getNombre(),
                    h.getDetalle()));
        }
        List<String> pendientes = new ArrayList<>();
        if (m.getTipoTela() == null) {
            pendientes.add("Tipo de tela");
        }
        if (m.getTejido() == null) {
            pendientes.add("Tejido");
        }
        if (m.getAcabado() == null) {
            pendientes.add("Acabado solicitado");
        }
        pendientes.add("Receta");
        return new MuestraDetalleDto(
                m.getId(), m.getNumeroGuia(), m.getFechaGuia(),
                m.getOrden() == null ? null : m.getOrden().getNumeroOrden(),
                m.getCliente().getNombre(), m.getTipoPedido(), m.getServicio().getNombre(),
                m.getTipoPrenda(), m.getDescripcion(), m.getCantidad(),
                m.getTipoTela() == null ? null : m.getTipoTela().getNombre(),
                m.getTejido() == null ? null : m.getTejido().getNombre(),
                m.getAcabado() == null ? null : m.getAcabado().getNombre(),
                m.getPesoKg(), Boolean.TRUE.equals(m.getTieneMuestraFisica()), Boolean.TRUE.equals(m.getUrgente()),
                m.getEstado().getNombre(), etiquetaEstado(m.getAreaActual(), m.getEstado()),
                m.getAreaActual().getNombre(), m.getResponsable().getNombreCompleto(),
                m.getFechaIngreso(), pendientes, historial, estadosPermitidos(m));
    }

    private void registrarHistorial(Muestra muestra, Usuario usuario, String tipoEvento,
                                    Estado anterior, Estado nuevo, Area origen, Area destino, String detalle) {
        Historial h = new Historial();
        h.setMuestra(muestra);
        h.setFechaHora(LocalDateTime.now());
        h.setUsuario(usuario);
        h.setTipoEvento(tipoEvento);
        h.setEstadoAnterior(anterior);
        h.setEstadoNuevo(nuevo);
        h.setAreaOrigen(origen);
        h.setAreaDestino(destino);
        h.setDetalle(detalle);
        historialRepositorio.save(h);
    }

    private Usuario obtenerUsuario(Long idUsuario) {
        if (idUsuario == null) {
            throw new ErrorNegocioException(HttpStatus.UNAUTHORIZED, "Selecciona un usuario para continuar.");
        }
        return usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new ErrorNegocioException(HttpStatus.UNAUTHORIZED,
                        "El usuario seleccionado no existe."));
    }

    private Muestra obtenerMuestra(Long id) {
        return muestraRepositorio.findById(id)
                .orElseThrow(() -> new ErrorNegocioException(HttpStatus.NOT_FOUND, "La muestra no existe."));
    }

    private static boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private static String limpiar(String texto) {
        return esVacio(texto) ? null : texto.trim();
    }

    private static String texto(BigDecimal numero) {
        return numero.stripTrailingZeros().toPlainString();
    }

    private static String unir(List<String> etiquetas) {
        if (etiquetas.size() == 1) {
            return etiquetas.get(0) + ".";
        }
        String ultimo = etiquetas.get(etiquetas.size() - 1);
        return String.join(", ", etiquetas.subList(0, etiquetas.size() - 1)) + " y " + ultimo + ".";
    }
}
