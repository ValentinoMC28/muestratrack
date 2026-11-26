package com.textrack.muestratrack.config;

import com.textrack.muestratrack.dto.MuestraSolicitud;
import com.textrack.muestratrack.entidad.Acabado;
import com.textrack.muestratrack.entidad.Area;
import com.textrack.muestratrack.entidad.Cliente;
import com.textrack.muestratrack.entidad.Estado;
import com.textrack.muestratrack.entidad.Rol;
import com.textrack.muestratrack.entidad.Servicio;
import com.textrack.muestratrack.entidad.Tejido;
import com.textrack.muestratrack.entidad.TipoTela;
import com.textrack.muestratrack.entidad.Usuario;
import com.textrack.muestratrack.entidad.ValorCatalogo;
import com.textrack.muestratrack.repositorio.AcabadoRepositorio;
import com.textrack.muestratrack.repositorio.AreaRepositorio;
import com.textrack.muestratrack.repositorio.ClienteRepositorio;
import com.textrack.muestratrack.repositorio.EstadoRepositorio;
import com.textrack.muestratrack.repositorio.RolRepositorio;
import com.textrack.muestratrack.repositorio.ServicioRepositorio;
import com.textrack.muestratrack.repositorio.TejidoRepositorio;
import com.textrack.muestratrack.repositorio.TipoTelaRepositorio;
import com.textrack.muestratrack.repositorio.UsuarioRepositorio;
import com.textrack.muestratrack.servicio.MuestraServicio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de prueba para la demostracion (T-00.4). Solo se cargan si la base esta vacia,
 * asi que reiniciar la aplicacion no duplica nada.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);
    private static final String SIN_LOGIN = "SIN-LOGIN-SPRINT-1";

    private final AreaRepositorio areas;
    private final EstadoRepositorio estados;
    private final RolRepositorio roles;
    private final UsuarioRepositorio usuarios;
    private final ServicioRepositorio servicios;
    private final ClienteRepositorio clientes;
    private final TipoTelaRepositorio tiposTela;
    private final TejidoRepositorio tejidos;
    private final AcabadoRepositorio acabados;
    private final MuestraServicio muestraServicio;

    public DatosIniciales(AreaRepositorio areas, EstadoRepositorio estados, RolRepositorio roles,
                          UsuarioRepositorio usuarios, ServicioRepositorio servicios,
                          ClienteRepositorio clientes, TipoTelaRepositorio tiposTela,
                          TejidoRepositorio tejidos, AcabadoRepositorio acabados,
                          MuestraServicio muestraServicio) {
        this.areas = areas;
        this.estados = estados;
        this.roles = roles;
        this.usuarios = usuarios;
        this.servicios = servicios;
        this.clientes = clientes;
        this.tiposTela = tiposTela;
        this.tejidos = tejidos;
        this.acabados = acabados;
        this.muestraServicio = muestraServicio;
    }

    @Override
    public void run(String... args) {
        if (areas.count() > 0) {
            LOG.info("La base ya tiene datos; no se cargan los de prueba.");
            return;
        }
        LOG.info("Cargando datos de prueba...");

        Area recepcion = areas.save(new Area("Recepción"));
        Area laboratorio = areas.save(new Area("Laboratorio"));
        Area tenido = areas.save(new Area("Teñido"));
        Area efectos = areas.save(new Area("Efectos"));
        Area produccion = areas.save(new Area("Producción de tela"));
        areas.save(new Area("Despacho"));

        for (String nombre : new String[]{"Ingresado", "En proceso", "Finalizado",
                "Disponible para recoger", "Enviado", "No procesable"}) {
            estados.save(new Estado(nombre));
        }

        Rol rolRecepcion = roles.save(new Rol("Encargado de recepción"));
        Rol rolEncargado = roles.save(new Rol("Encargado de área"));
        Rol rolTecnico = roles.save(new Rol("Técnico de área"));
        roles.save(new Rol("Personal de despacho"));
        Rol rolJefa = roles.save(new Rol("Jefa de Planta"));

        Usuario marcos = usuario("Marcos Quispe", "mquispe", rolRecepcion, recepcion);
        Usuario rosa = usuario("Rosa Huamán", "rhuaman", rolEncargado, laboratorio);
        Usuario carlos = usuario("Carlos Mena", "cmena", rolEncargado, tenido);
        Usuario lucia = usuario("Lucía Paredes", "lparedes", rolEncargado, efectos);
        Usuario jorge = usuario("Jorge Salas", "jsalas", rolEncargado, produccion);
        usuario("Diego Ramos", "dramos", rolTecnico, laboratorio);
        usuario("Ing. Becerra", "becerra", rolJefa, null);

        servicio("Desarrollo de color (lab dip)", laboratorio, rosa);
        servicio("Teñido de muestra", tenido, carlos);
        servicio("Efectos de lavado", efectos, lucia);
        servicio("Lavado de tela", produccion, jorge);

        for (String nombre : new String[]{"Textil San Gabriel", "Confecciones Andinas",
                "Exportadora Pacífico", "Hilados del Sur", "Moda Sur SAC"}) {
            clientes.save(activo(new Cliente(), nombre));
        }
        for (String nombre : new String[]{"Algodón pima", "Poliéster", "Algodón-poliéster", "Lino", "Viscosa"}) {
            tiposTela.save(activo(new TipoTela(), nombre));
        }
        for (String nombre : new String[]{"Jersey", "Rib", "Piqué", "Franela", "Felpa"}) {
            tejidos.save(activo(new Tejido(), nombre));
        }
        for (String nombre : new String[]{"Suavizado", "Enzimático", "Chroma wash", "Degradé", "Tie dye"}) {
            acabados.save(activo(new Acabado(), nombre));
        }

        cargarMuestras(marcos);
        LOG.info("Datos de prueba cargados.");
    }

    /** Las muestras se registran con las mismas reglas de la aplicacion, para que el historial sea real. */
    private void cargarMuestras(Usuario recepcionista) {
        Long idUsuario = recepcionista.getId();
        Long sanGabriel = idCliente("Textil San Gabriel");
        Long andinas = idCliente("Confecciones Andinas");
        Long pacifico = idCliente("Exportadora Pacífico");
        Long hilados = idCliente("Hilados del Sur");
        Long lab = idServicio("Desarrollo de color (lab dip)");
        Long tenidoServicio = idServicio("Teñido de muestra");
        Long efectos = idServicio("Efectos de lavado");
        Long lavado = idServicio("Lavado de tela");
        LocalDate hoy = LocalDate.now();

        muestraServicio.registrar(solicitud("T001-004521", hoy, "OS-2026-0101", sanGabriel, "MUESTRA", lab,
                "Polo", "Color azul petróleo, pedido de exportación", 30, "5.5"), idUsuario);
        muestraServicio.registrar(solicitud("T001-004522", hoy, "OS-2026-0101", sanGabriel, "MUESTRA", lab,
                "Polo", "Mismo diseño, lote grande", 400, "24.5"), idUsuario);
        muestraServicio.registrar(solicitud("T001-004530", hoy, "OS-2026-0107", andinas, "MUESTRA", tenidoServicio,
                "Camisa", "Teñido en prenda", 12, "8"), idUsuario);
        muestraServicio.registrar(solicitud("T001-004531", hoy, "OS-2026-0110", pacifico, "MUESTRA", efectos,
                "Jean", "Efecto degradé", 8, "12"), idUsuario);
        muestraServicio.registrar(solicitud("T001-004540", hoy, "OS-2026-0115", hilados, "MUESTRA", lavado,
                "Tela cruda", "Lavado previo", null, "18"), idUsuario);
    }

    private MuestraSolicitud solicitud(String guia, LocalDate fecha, String orden, Long idCliente,
                                       String tipoPedido, Long idServicio, String prenda,
                                       String descripcion, Integer cantidad, String peso) {
        return new MuestraSolicitud(guia, fecha, orden, idCliente, tipoPedido, idServicio, prenda,
                descripcion, cantidad, null, null, null, new BigDecimal(peso), Boolean.TRUE);
    }

    private Long idCliente(String nombre) {
        for (Cliente c : clientes.findAll()) {
            if (nombre.equals(c.getNombre())) {
                return c.getId();
            }
        }
        throw new IllegalStateException("Falta el cliente " + nombre);
    }

    private Long idServicio(String nombre) {
        for (Servicio s : servicios.findAll()) {
            if (nombre.equals(s.getNombre())) {
                return s.getId();
            }
        }
        throw new IllegalStateException("Falta el servicio " + nombre);
    }

    private Usuario usuario(String nombreCompleto, String nombreUsuario, Rol rol, Area area) {
        Usuario u = new Usuario();
        u.setNombreCompleto(nombreCompleto);
        u.setNombreUsuario(nombreUsuario);
        u.setContrasenaHash(SIN_LOGIN);
        u.setRol(rol);
        u.setArea(area);
        u.setActivo(Boolean.TRUE);
        return usuarios.save(u);
    }

    private Servicio servicio(String nombre, Area area, Usuario responsable) {
        Servicio s = new Servicio();
        s.setNombre(nombre);
        s.setArea(area);
        s.setResponsable(responsable);
        return servicios.save(s);
    }

    private static <T extends ValorCatalogo> T activo(T valor, String nombre) {
        valor.setNombre(nombre);
        valor.setActivo(Boolean.TRUE);
        return valor;
    }
}
