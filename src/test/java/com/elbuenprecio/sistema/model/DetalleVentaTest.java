package com.elbuenprecio.sistema.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class DetalleVentaTest {

    @Test
    public void testCalcularSubtotal() {
        DetalleVenta d = new DetalleVenta();
        d.setPrecioUnitario(new BigDecimal("12.50"));
        d.setCantidad(4);
        BigDecimal subtotal = d.calcularSubtotal();

        assertEquals(0, new BigDecimal("50.00").compareTo(subtotal));
        assertEquals(0, new BigDecimal("50.00").compareTo(d.getSubtotal()));
    }

    @Test
    public void testCalcularSubtotalCantidadUno() {
        DetalleVenta d = new DetalleVenta();
        d.setPrecioUnitario(new BigDecimal("99.99"));
        d.setCantidad(1);
        d.calcularSubtotal();

        assertEquals(0, new BigDecimal("99.99").compareTo(d.getSubtotal()));
    }

    @Test
    public void testToString() {
        DetalleVenta d = new DetalleVenta();
        d.setNombreProducto("Arroz");
        d.setCantidad(2);
        d.setSubtotal(new BigDecimal("15.00"));

        String str = d.toString();
        assertTrue(str.contains("Arroz"));
        assertTrue(str.contains("2"));
    }
}
