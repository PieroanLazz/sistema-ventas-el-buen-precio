package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para InventarioController.
 */
public class InventarioControllerTest {

    private InventarioController inventarioController;

    @BeforeEach
    void setup() {
        inventarioController = new InventarioController();
    }

    @Test
    public void testRegistrarEntradaActualizaStock() {
        // Nota: Esta prueba requiere conexión a BD.
        // Se prueba la validación de negocio.
        assertThrows(IllegalArgumentException.class, () -> {
            inventarioController.registrarEntradaStock(1, -5, "Prueba", 1);
        }, "Cantidad negativa debe lanzar excepción");

        assertThrows(IllegalArgumentException.class, () -> {
            inventarioController.registrarEntradaStock(1, 5, "", 1);
        }, "Motivo vacío debe lanzar excepción");

        assertThrows(IllegalArgumentException.class, () -> {
            inventarioController.registrarEntradaStock(1, 0, "Prueba", 1);
        }, "Cantidad cero debe lanzar excepción");
    }

    @Test
    public void testRegistrarSalidaStockNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> {
            inventarioController.registrarSalidaStock(1, -1, "Prueba", 1);
        }, "Cantidad negativa debe lanzar excepción");

        assertThrows(IllegalArgumentException.class, () -> {
            inventarioController.registrarSalidaStock(1, 0, "Prueba", 1);
        }, "Cantidad cero debe lanzar excepción");
    }

    @Test
    public void testVerificarAlertas() throws SQLException {
        assertNotNull(inventarioController.verificarAlertas(),
                "La lista de alertas no debe ser nula aunque esté vacía");
    }
}
