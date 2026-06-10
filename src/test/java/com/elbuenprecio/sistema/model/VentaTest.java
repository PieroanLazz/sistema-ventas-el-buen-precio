package com.elbuenprecio.sistema.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class VentaTest {

    @Test
    public void testCalcularTotalConDetalles() {
        Venta venta = new Venta();

        DetalleVenta d1 = new DetalleVenta();
        d1.setPrecioUnitario(new BigDecimal("10.00"));
        d1.setCantidad(2);
        d1.calcularSubtotal();

        DetalleVenta d2 = new DetalleVenta();
        d2.setPrecioUnitario(new BigDecimal("25.00"));
        d2.setCantidad(1);
        d2.calcularSubtotal();

        venta.agregarDetalle(d1);
        venta.agregarDetalle(d2);

        assertEquals(0, new BigDecimal("45.00").compareTo(venta.getTotal()));
    }

    @Test
    public void testCalcularTotalSinDetalles() {
        Venta venta = new Venta();
        assertEquals(0, BigDecimal.ZERO.compareTo(venta.getTotal()));
    }

    @Test
    public void testAgregarDetalleRecalculaTotal() {
        Venta venta = new Venta();

        DetalleVenta d = new DetalleVenta();
        d.setPrecioUnitario(new BigDecimal("15.00"));
        d.setCantidad(3);
        d.calcularSubtotal();

        venta.agregarDetalle(d);

        assertEquals(0, new BigDecimal("45.00").compareTo(venta.getTotal()));
    }

    @Test
    public void testEqualsPorId() {
        Venta v1 = new Venta();
        v1.setId(1);
        Venta v2 = new Venta();
        v2.setId(1);
        Venta v3 = new Venta();
        v3.setId(2);

        assertEquals(v1, v2);
        assertNotEquals(v1, v3);
    }
}
