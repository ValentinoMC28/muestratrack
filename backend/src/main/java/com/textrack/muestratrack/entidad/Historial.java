package com.textrack.muestratrack.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Registro cronologico que solo se agrega: nunca se edita ni se borra. */
@Entity
@Table(name = "historial")
public class Historial {

    public static final String REGISTRO = "REGISTRO";
    public static final String CAMBIO_ESTADO = "CAMBIO_ESTADO";
    public static final String DERIVACION = "DERIVACION";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_muestra", nullable = false)
    private Muestra muestra;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "tipo_evento", nullable = false, length = 20)
    private String tipoEvento;

    @ManyToOne
    @JoinColumn(name = "id_estado_anterior")
    private Estado estadoAnterior;

    @ManyToOne
    @JoinColumn(name = "id_estado_nuevo")
    private Estado estadoNuevo;

    @ManyToOne
    @JoinColumn(name = "id_area_origen")
    private Area areaOrigen;

    @ManyToOne
    @JoinColumn(name = "id_area_destino")
    private Area areaDestino;

    @Column(name = "detalle", length = 500)
    private String detalle;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Muestra getMuestra() { return muestra; }
    public void setMuestra(Muestra muestra) { this.muestra = muestra; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }
    public Estado getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(Estado estadoAnterior) { this.estadoAnterior = estadoAnterior; }
    public Estado getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(Estado estadoNuevo) { this.estadoNuevo = estadoNuevo; }
    public Area getAreaOrigen() { return areaOrigen; }
    public void setAreaOrigen(Area areaOrigen) { this.areaOrigen = areaOrigen; }
    public Area getAreaDestino() { return areaDestino; }
    public void setAreaDestino(Area areaDestino) { this.areaDestino = areaDestino; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}
