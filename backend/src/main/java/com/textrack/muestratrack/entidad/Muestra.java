package com.textrack.muestratrack.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Registro central del sistema: todo lo demas cuelga de la muestra. */
@Entity
@Table(name = "muestra")
public class Muestra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_muestra")
    private Long id;

    @Column(name = "numero_guia", nullable = false, length = 30)
    private String numeroGuia;

    @Column(name = "fecha_guia")
    private LocalDate fechaGuia;

    @ManyToOne
    @JoinColumn(name = "id_orden")
    private OrdenServicio orden;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    /** MUESTRA o PRODUCCION. */
    @Column(name = "tipo_pedido", nullable = false, length = 12)
    private String tipoPedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_servicio", nullable = false)
    private Servicio servicio;

    @Column(name = "tipo_prenda", length = 60)
    private String tipoPrenda;

    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name = "cantidad")
    private Integer cantidad;

    @ManyToOne
    @JoinColumn(name = "id_tipo_tela")
    private TipoTela tipoTela;

    @ManyToOne
    @JoinColumn(name = "id_tejido")
    private Tejido tejido;

    @ManyToOne
    @JoinColumn(name = "id_acabado")
    private Acabado acabado;

    @Column(name = "peso_kg", nullable = false, precision = 8, scale = 2)
    private BigDecimal pesoKg;

    @Convert(converter = SiNoConverter.class)
    @Column(name = "tiene_muestra_fisica", nullable = false, length = 1)
    private Boolean tieneMuestraFisica = Boolean.TRUE;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_area_actual", nullable = false)
    private Area areaActual;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_responsable", nullable = false)
    private Usuario responsable;

    @Convert(converter = SiNoConverter.class)
    @Column(name = "urgente", nullable = false, length = 1)
    private Boolean urgente = Boolean.FALSE;

    @Column(name = "codigo_identificacion", length = 40)
    private String codigoIdentificacion;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDateTime fechaIngreso;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroGuia() { return numeroGuia; }
    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }
    public LocalDate getFechaGuia() { return fechaGuia; }
    public void setFechaGuia(LocalDate fechaGuia) { this.fechaGuia = fechaGuia; }
    public OrdenServicio getOrden() { return orden; }
    public void setOrden(OrdenServicio orden) { this.orden = orden; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public String getTipoPedido() { return tipoPedido; }
    public void setTipoPedido(String tipoPedido) { this.tipoPedido = tipoPedido; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
    public String getTipoPrenda() { return tipoPrenda; }
    public void setTipoPrenda(String tipoPrenda) { this.tipoPrenda = tipoPrenda; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public TipoTela getTipoTela() { return tipoTela; }
    public void setTipoTela(TipoTela tipoTela) { this.tipoTela = tipoTela; }
    public Tejido getTejido() { return tejido; }
    public void setTejido(Tejido tejido) { this.tejido = tejido; }
    public Acabado getAcabado() { return acabado; }
    public void setAcabado(Acabado acabado) { this.acabado = acabado; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal pesoKg) { this.pesoKg = pesoKg; }
    public Boolean getTieneMuestraFisica() { return tieneMuestraFisica; }
    public void setTieneMuestraFisica(Boolean tieneMuestraFisica) { this.tieneMuestraFisica = tieneMuestraFisica; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Area getAreaActual() { return areaActual; }
    public void setAreaActual(Area areaActual) { this.areaActual = areaActual; }
    public Usuario getResponsable() { return responsable; }
    public void setResponsable(Usuario responsable) { this.responsable = responsable; }
    public Boolean getUrgente() { return urgente; }
    public void setUrgente(Boolean urgente) { this.urgente = urgente; }
    public String getCodigoIdentificacion() { return codigoIdentificacion; }
    public void setCodigoIdentificacion(String codigoIdentificacion) { this.codigoIdentificacion = codigoIdentificacion; }
    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }
}
