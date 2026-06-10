package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.ClienteDAO;
import com.elbuenprecio.sistema.dao.DetalleVentaDAO;
import com.elbuenprecio.sistema.dao.ProductoDAO;
import com.elbuenprecio.sistema.dao.VentaDAO;
import com.elbuenprecio.sistema.model.DetalleVenta;
import com.elbuenprecio.sistema.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class VentaControllerTest {

    private VentaDAO ventaDAO;
    private ProductoDAO productoDAO;
    private DetalleVentaDAO detalleVentaDAO;
    private ClienteDAO clienteDAO;
    private VentaController ventaController;

    @BeforeEach
    void setup() {
        ventaDAO = Mockito.mock(VentaDAO.class);
        productoDAO = Mockito.mock(ProductoDAO.class);
        detalleVentaDAO = Mockito.mock(DetalleVentaDAO.class);
        clienteDAO = Mockito.mock(ClienteDAO.class);
        ventaController = new VentaController(ventaDAO, productoDAO, detalleVentaDAO, clienteDAO);
    }

    @Test
    public void testCalcularTotalCorrecto() {
        Producto p1 = new Producto();
        p1.setId(1);
        p1.setNombre("Producto 1");
        p1.setPrecioVenta(new BigDecimal("10.00"));
        p1.setStock(50);

        Producto p2 = new Producto();
        p2.setId(2);
        p2.setNombre("Producto 2");
        p2.setPrecioVenta(new BigDecimal("20.00"));
        p2.setStock(50);

        ventaController.agregarProductoACarrito(p1, 2);
        ventaController.agregarProductoACarrito(p2, 1);

        BigDecimal total = ventaController.calcularTotalVenta();
        assertEquals(0, new BigDecimal("40.00").compareTo(total));
    }

    @Test
    public void testStockInsuficienteLanzaExcepcion() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Producto con stock bajo");
        p.setPrecioVenta(new BigDecimal("15.00"));
        p.setStock(3);

        assertThrows(IllegalArgumentException.class, () ->
                ventaController.agregarProductoACarrito(p, 5));
    }

    @Test
    public void testAgregarProductoAlCarrito() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Test");
        p.setPrecioVenta(new BigDecimal("25.00"));
        p.setStock(10);

        ventaController.agregarProductoACarrito(p, 3);
        java.util.List<DetalleVenta> carrito = ventaController.getCarrito();

        assertFalse(carrito.isEmpty());
        assertEquals(1, carrito.size());
        assertEquals(3, carrito.get(0).getCantidad());
    }

    @Test
    public void testLimpiarCarrito() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Test");
        p.setPrecioVenta(new BigDecimal("25.00"));
        p.setStock(10);

        ventaController.agregarProductoACarrito(p, 1);
        ventaController.limpiarCarrito();

        assertTrue(ventaController.getCarrito().isEmpty());
    }

    @Test
    public void testAgregarProductoNullLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                ventaController.agregarProductoACarrito(null, 1));
    }

    @Test
    public void testAgregarProductoCantidadCeroLanzaExcepcion() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Test");
        p.setPrecioVenta(new BigDecimal("10.00"));
        p.setStock(10);

        assertThrows(IllegalArgumentException.class, () ->
                ventaController.agregarProductoACarrito(p, 0));
    }

    @Test
    public void testAgregarProductoDuplicadoSumaCantidad() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Test");
        p.setPrecioVenta(new BigDecimal("10.00"));
        p.setStock(10);

        ventaController.agregarProductoACarrito(p, 2);
        ventaController.agregarProductoACarrito(p, 3);

        assertEquals(1, ventaController.getCarrito().size());
        assertEquals(5, ventaController.getCarrito().get(0).getCantidad());
    }
}
