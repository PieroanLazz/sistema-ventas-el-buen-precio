package com.elbuenprecio.sistema.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ConexionDB.
 */
public class ConexionDBTest {

    @Test
    public void testSingletonInstanciaUnica() {
        ConexionDB instancia1 = ConexionDB.getInstancia();
        ConexionDB instancia2 = ConexionDB.getInstancia();
        assertSame(instancia1, instancia2, "Las instancias deben ser la misma (Singleton)");
    }

    @Test
    public void testConexionExitosa() {
        try {
            var conexion = ConexionDB.getInstancia().getConexion();
            assertNotNull(conexion, "La conexión no debe ser nula");
            assertFalse(conexion.isClosed(), "La conexión debe estar abierta");
        } catch (Exception e) {
            // Si no hay BD configurada, la prueba se omite
            fail("No se pudo establecer conexión: " + e.getMessage());
        }
    }
}
