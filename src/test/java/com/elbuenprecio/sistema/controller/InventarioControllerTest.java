package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.MovimientoInventarioDAO;
import com.elbuenprecio.sistema.dao.ProductoDAO;
import com.elbuenprecio.sistema.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class InventarioControllerTest {

    private MovimientoInventarioDAO movimientoDAO;
    private ProductoDAO productoDAO;
    private InventarioController inventarioController;

    @BeforeEach
    void setup() {
        movimientoDAO = Mockito.mock(MovimientoInventarioDAO.class);
        productoDAO = Mockito.mock(ProductoDAO.class);
        inventarioController = new InventarioController(movimientoDAO, productoDAO);
    }

    @Test
    public void testRegistrarEntradaCantidadNegativaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                inventarioController.registrarEntradaStock(1, -5, "Prueba", 1));
    }

    @Test
    public void testRegistrarEntradaMotivoVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                inventarioController.registrarEntradaStock(1, 5, "", 1));
    }

    @Test
    public void testRegistrarEntradaCantidadCeroLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                inventarioController.registrarEntradaStock(1, 0, "Prueba", 1));
    }

    @Test
    public void testRegistrarEntradaProductoExistente() throws SQLException {
        Producto p = new Producto();
        p.setId(1);
        p.setStock(10);
        when(productoDAO.buscarPorId(1)).thenReturn(p);

        assertDoesNotThrow(() ->
                inventarioController.registrarEntradaStock(1, 5, "Reposición", 1));
        verify(movimientoDAO).registrarMovimiento(any());
    }

    @Test
    public void testRegistrarEntradaProductoInexistente() throws SQLException {
        when(productoDAO.buscarPorId(999)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                inventarioController.registrarEntradaStock(999, 5, "Prueba", 1));
        verify(movimientoDAO, never()).registrarMovimiento(any());
    }

    @Test
    public void testRegistrarSalidaStockInsuficiente() throws SQLException {
        Producto p = new Producto();
        p.setId(1);
        p.setStock(3);
        when(productoDAO.buscarPorId(1)).thenReturn(p);

        assertThrows(IllegalArgumentException.class, () ->
                inventarioController.registrarSalidaStock(1, 5, "Venta", 1));
        verify(movimientoDAO, never()).registrarMovimiento(any());
    }

    @Test
    public void testRegistrarSalidaStockSuficiente() throws SQLException {
        Producto p = new Producto();
        p.setId(1);
        p.setStock(10);
        when(productoDAO.buscarPorId(1)).thenReturn(p);

        assertDoesNotThrow(() ->
                inventarioController.registrarSalidaStock(1, 5, "Venta", 1));
        verify(movimientoDAO).registrarMovimiento(any());
    }

    @Test
    public void testRegistrarMermaStockInsuficiente() throws SQLException {
        Producto p = new Producto();
        p.setId(1);
        p.setStock(2);
        when(productoDAO.buscarPorId(1)).thenReturn(p);

        assertThrows(IllegalArgumentException.class, () ->
                inventarioController.registrarMerma(1, 5, "Vencimiento", 1));
    }
}
