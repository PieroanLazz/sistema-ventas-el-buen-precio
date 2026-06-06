package com.elbuenprecio.sistema.util;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para Validador.
 */
public class ValidadorTest {

    @Test
    public void testDniValido() {
        assertTrue(Validador.esDniValido("12345678"));
    }

    @Test
    public void testDniInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Validador.esDniValido("1234"));
        assertThrows(IllegalArgumentException.class, () -> Validador.esDniValido("123456789"));
        assertThrows(IllegalArgumentException.class, () -> Validador.esDniValido("abcdefgh"));
    }

    @Test
    public void testRucValido() {
        assertTrue(Validador.esRucValido("20123456789"));
    }

    @Test
    public void testRucInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Validador.esRucValido("123"));
        assertThrows(IllegalArgumentException.class, () -> Validador.esRucValido("123456789012"));
    }

    @Test
    public void testEmailValido() {
        assertTrue(Validador.esEmailValido("user@example.com"));
        assertTrue(Validador.esEmailValido(""));
    }

    @Test
    public void testEmailInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Validador.esEmailValido("correo-invalido"));
    }

    @Test
    public void testDecimalPositivo() {
        assertTrue(Validador.esDecimalPositivo(new BigDecimal("10.50")));
    }

    @Test
    public void testDecimalInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Validador.esDecimalPositivo(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> Validador.esDecimalPositivo(new BigDecimal("-5")));
    }

    @Test
    public void testCampoVacio() {
        assertThrows(IllegalArgumentException.class, () -> Validador.esCampoVacio(""));
        assertThrows(IllegalArgumentException.class, () -> Validador.esCampoVacio(null));
    }

    @Test
    public void testCantidadPositiva() {
        assertTrue(Validador.esCantidadPositiva(5));
    }

    @Test
    public void testCantidadInvalidaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Validador.esCantidadPositiva(0));
        assertThrows(IllegalArgumentException.class, () -> Validador.esCantidadPositiva(-1));
    }
}
