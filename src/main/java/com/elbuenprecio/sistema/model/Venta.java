package com.elbuenprecio.sistema.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad que representa una venta (cabecera).
 */
public class Venta {

    private Integer id;
    private LocalDateTime fecha;
    private BigDecimal total;
    private MetodoPago metodoPago;
    private Integer idCliente;
    private String nombreCliente;
    private Integer idUsuario;
    private EstadoVenta estado;
    private List<DetalleVenta> listaDetalles;

    public Venta() {
        this.fecha = LocalDateTime.now();
        this.total = BigDecimal.ZERO;
        this.estado = EstadoVenta.COMPLETADA;
        this.listaDetalles = new ArrayList<>();
    }

    public Venta(Integer id, LocalDateTime fecha, BigDecimal total, MetodoPago metodoPago, Integer idCliente, Integer idUsuario, EstadoVenta estado) {
        this.id = id;
        this.fecha = fecha;
        this.total = total;
        this.metodoPago = metodoPago;
        this.idCliente = idCliente;
        this.idUsuario = idUsuario;
        this.estado = estado;
        this.listaDetalles = new ArrayList<>();
    }

    /**
     * Calcula el total de la venta sumando subtotales de los detalles.
     */
    public BigDecimal calcularTotal() {
        this.total = listaDetalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return this.total;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public EstadoVenta getEstado() { return estado; }
    public void setEstado(EstadoVenta estado) { this.estado = estado; }

    public List<DetalleVenta> getListaDetalles() { return listaDetalles; }
    public void setListaDetalles(List<DetalleVenta> listaDetalles) { this.listaDetalles = listaDetalles; }

    /**
     * Agrega un detalle a la lista y recalcula el total.
     */
    public void agregarDetalle(DetalleVenta detalle) {
        this.listaDetalles.add(detalle);
        calcularTotal();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Venta)) return false;
        Venta venta = (Venta) o;
        return Objects.equals(id, venta.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Venta #" + id + " - S/ " + total;
    }
}
