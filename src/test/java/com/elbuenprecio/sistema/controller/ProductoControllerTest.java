package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.CategoriaDAO;
import com.elbuenprecio.sistema.dao.ProductoDAO;
import com.elbuenprecio.sistema.dao.ProveedorDAO;
import com.elbuenprecio.sistema.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProductoControllerTest {

    private ProductoDAO productoDAO;
    private CategoriaDAO categoriaDAO;
    private ProveedorDAO proveedorDAO;
    private ProductoController productoController;

    @BeforeEach
    void setup() {
        productoDAO = Mockito.mock(ProductoDAO.class);
        categoriaDAO = Mockito.mock(CategoriaDAO.class);
        proveedorDAO = Mockito.mock(ProveedorDAO.class);
        productoController = new ProductoController(productoDAO, categoriaDAO, proveedorDAO);
    }

    @Test
    public void testCrearProductoValido() throws SQLException {
        Producto p = crearProductoValido();
        when(productoDAO.crear(p)).thenReturn(true);

        assertDoesNotThrow(() -> productoController.crearProducto(p));
        verify(productoDAO).crear(p);
    }

    @Test
    public void testCrearProductoPrecioVentaMenorLanzaExcepcion() throws SQLException {
        Producto p = crearProductoValido();
        p.setPrecioVenta(new BigDecimal("3.00"));
        p.setPrecioCompra(new BigDecimal("5.00"));

        assertThrows(IllegalArgumentException.class, () -> productoController.crearProducto(p));
        verify(productoDAO, never()).crear(any());
    }

    @Test
    public void testCrearProductoNullLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> productoController.crearProducto(null));
    }

    @Test
    public void testDesactivarProductoExistente() throws SQLException {
        Producto p = crearProductoValido();
        p.setId(1);
        when(productoDAO.buscarPorId(1)).thenReturn(p);
        when(productoDAO.eliminarLogico(1)).thenReturn(true);

        assertDoesNotThrow(() -> productoController.desactivarProducto(1));
        verify(productoDAO).eliminarLogico(1);
    }

    @Test
    public void testDesactivarProductoInexistenteLanzaExcepcion() throws SQLException {
        when(productoDAO.buscarPorId(999)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> productoController.desactivarProducto(999));
        verify(productoDAO, never()).eliminarLogico(anyInt());
    }

    @Test
    public void testActualizarProductoSinIdLanzaExcepcion() {
        Producto p = crearProductoValido();
        p.setId(null);

        assertThrows(IllegalArgumentException.class, () -> productoController.actualizarProducto(p));
    }

    private Producto crearProductoValido() {
        Producto p = new Producto();
        p.setNombre("Producto Test");
        p.setPrecioCompra(new BigDecimal("5.00"));
        p.setPrecioVenta(new BigDecimal("10.00"));
        p.setStock(20);
        p.setStockMin(5);
        p.setIdCategoria(1);
        return p;
    }
}
