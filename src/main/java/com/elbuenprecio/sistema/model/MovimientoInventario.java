package com.elbuenprecio.sistema.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad que representa un movimiento de inventario (entrada, salida o merma).
 */
public class MovimientoInventario {

    private Integer id;
    private Integer idProducto;
    private LocalDateTime fecha;
    private TipoMovimiento tipo;
    private int cantidad;
    private String motivo;
    private Integer idUsuario;

    private String nombreProducto;
    private String nombreUsuario;

    public MovimientoInventario() {
        this.fecha = LocalDateTime.now();
    }

    public MovimientoInventario(Integer id, Integer idProducto, LocalDateTime fecha, TipoMovimiento tipo, int cantidad, String motivo, Integer idUsuario) {
        this.id = id;
        this.idProducto = idProducto;
        this.fecha = fecha;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.motivo = motivo;
        this.idUsuario = idUsuario;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public TipoMovimiento getTipo() { return tipo; }
    public void setTipo(TipoMovimiento tipo) { this.tipo = tipo; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MovimientoInventario)) return false;
        MovimientoInventario that = (MovimientoInventario) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return tipo + " - " + nombreProducto + " x" + cantidad;
    }
}
