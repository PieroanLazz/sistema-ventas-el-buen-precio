package com.elbuenprecio.sistema.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Entidad que representa un producto del catálogo.
 */
public class Producto {

    private Integer id;
    private String nombre;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private int stock;
    private int stockMin;
    private Integer idCategoria;
    private Integer idProveedor;
    private boolean activo;

    private String nombreCategoria;
    private String nombreProveedor;

    public Producto() {
        this.activo = true;
        this.stock = 0;
        this.stockMin = 5;
    }

    public Producto(Integer id, String nombre, BigDecimal precioCompra, BigDecimal precioVenta, int stock, int stockMin, Integer idCategoria, Integer idProveedor, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stock = stock;
        this.stockMin = stockMin;
        this.idCategoria = idCategoria;
        this.idProveedor = idProveedor;
        this.activo = activo;
    }

    /**
     * Verifica si el producto tiene stock bajo (menor o igual al stock mínimo).
     */
    public boolean tieneStockBajo() {
        return stock <= stockMin;
    }

    /**
     * Retorna el estado del stock como un nivel crítico.
     * CRITICO: stock < 10% del stock mínimo o stock == 0
     * BAJO: stock <= stockMin
     * OK: stock > stockMin
     */
    public String getEstadoStock() {
        if (stock == 0 || (stockMin > 0 && stock < stockMin * 0.1)) {
            return "CRITICO";
        } else if (stock <= stockMin) {
            return "BAJO";
        }
        return "OK";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getStockMin() { return stockMin; }
    public void setStockMin(int stockMin) { this.stockMin = stockMin; }

    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }

    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer idProveedor) { this.idProveedor = idProveedor; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public String getNombreProveedor() { return nombreProveedor; }
    public void setNombreProveedor(String nombreProveedor) { this.nombreProveedor = nombreProveedor; }

    @Override
    public String toString() { return nombre + " (Stock: " + stock + ")"; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        Producto producto = (Producto) o;
        return Objects.equals(id, producto.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
