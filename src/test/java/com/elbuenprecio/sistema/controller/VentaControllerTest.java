package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.model.DetalleVenta;
import com.elbuenprecio.sistema.model.MetodoPago;
import com.elbuenprecio.sistema.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para VentaController.
 */
public class VentaControllerTest {

    private VentaController ventaController;

    @BeforeEach
    void setup() {
        ventaController = new VentaController();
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
        assertEquals(0, new BigDecimal("40.00").compareTo(total),
                "El total debe ser 40.00 (2x10 + 1x20)");
    }

    @Test
    public void testStockInsuficienteLanzaExcepcion() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Producto con stock bajo");
        p.setPrecioVenta(new BigDecimal("15.00"));
        p.setStock(3);

        assertThrows(IllegalArgumentException.class, () -> {
            ventaController.agregarProductoACarrito(p, 5);
        }, "Debe lanzar excepción si el stock es insuficiente");
    }

    @Test
    public void testAgregarProductoAlCarrito() {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Test");
        p.setPrecioVenta(new BigDecimal("25.00"));
        p.setStock(10);

        ventaController.agregarProductoACarrito(p, 3);
        List<DetalleVenta> carrito = ventaController.getCarrito();

        assertFalse(carrito.isEmpty(), "El carrito no debe estar vacío");
        assertEquals(1, carrito.size(), "Debe haber un item en el carrito");
        assertEquals(3, carrito.get(0).getCantidad(), "La cantidad debe ser 3");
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

        assertTrue(ventaController.getCarrito().isEmpty(), "El carrito debe estar vacío después de limpiar");
    }
}
