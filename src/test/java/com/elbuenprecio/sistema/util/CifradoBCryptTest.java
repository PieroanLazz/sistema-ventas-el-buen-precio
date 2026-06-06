package com.elbuenprecio.sistema.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para CifradoBCrypt.
 */
public class CifradoBCryptTest {

    @Test
    public void testHashYVerificacionExitosa() {
        String password = "Admin1234";
        String hash = CifradoBCrypt.hashearPassword(password);
        assertNotNull(hash, "El hash no debe ser nulo");
        assertTrue(CifradoBCrypt.verificarPassword(password, hash),
                "La verificación debe ser exitosa con la misma contraseña");
    }

    @Test
    public void testVerificacionFallida() {
        String password = "Admin1234";
        String hash = CifradoBCrypt.hashearPassword(password);
        assertFalse(CifradoBCrypt.verificarPassword("OtraPassword", hash),
                "La verificación debe fallar con una contraseña diferente");
    }

    @Test
    public void testHashLanzaExcepcionSiVacio() {
        assertThrows(IllegalArgumentException.class, () -> {
            CifradoBCrypt.hashearPassword("");
        }, "Debe lanzar excepción si la contraseña está vacía");
    }
}
