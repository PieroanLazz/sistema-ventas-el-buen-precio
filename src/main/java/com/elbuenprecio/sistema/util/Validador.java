package com.elbuenprecio.sistema.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Clase utilitaria para validaciones de datos de entrada.
 * Todos los métodos lanzan IllegalArgumentException con mensajes descriptivos en español.
 */
public class Validador {

    private static final Pattern PATRON_DNI = Pattern.compile("\\d{8}");
    private static final Pattern PATRON_RUC = Pattern.compile("\\d{11}");
    private static final Pattern PATRON_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9+\\- ]{6,20}$");

    /**
     * Valida que el DNI tenga exactamente 8 dígitos numéricos.
     *
     * @param dni DNI a validar
     * @return true si el DNI es válido
     * @throws IllegalArgumentException si el DNI no cumple el formato
     */
    public static boolean esDniValido(String dni) {
        if (dni == null || !PATRON_DNI.matcher(dni).matches()) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos numéricos");
        }
        return true;
    }

    /**
     * Valida que el RUC tenga exactamente 11 dígitos numéricos.
     *
     * @param ruc RUC a validar
     * @return true si el RUC es válido
     * @throws IllegalArgumentException si el RUC no cumple el formato
     */
    public static boolean esRucValido(String ruc) {
        if (ruc == null || !PATRON_RUC.matcher(ruc).matches()) {
            throw new IllegalArgumentException("El RUC debe tener exactamente 11 dígitos numéricos");
        }
        return true;
    }

    /**
     * Valida que el email tenga un formato estándar.
     *
     * @param email Email a validar
     * @return true si el email es válido
     * @throws IllegalArgumentException si el email no cumple el formato
     */
    public static boolean esEmailValido(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true;
        }
        if (!PATRON_EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("El formato del email no es válido");
        }
        return true;
    }

    /**
     * Valida que un valor BigDecimal sea positivo (> 0).
     *
     * @param valor Valor a validar
     * @return true si el valor es positivo
     * @throws IllegalArgumentException si el valor es nulo, cero o negativo
     */
    public static boolean esDecimalPositivo(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El valor debe ser un número decimal positivo mayor a cero");
        }
        return true;
    }

    /**
     * Valida que un campo de texto no esté vacío ni sea nulo.
     *
     * @param campo Campo a validar
     * @return true si el campo no está vacío
     * @throws IllegalArgumentException si el campo es nulo o vacío
     */
    public static boolean esCampoVacio(String campo) {
        if (campo == null || campo.trim().isEmpty()) {
            throw new IllegalArgumentException("Este campo no puede estar vacío");
        }
        return true;
    }

    /**
     * Valida que el teléfono tenga un formato válido (6-20 dígitos, guiones o signo +).
     *
     * @param telefono Teléfono a validar
     * @return true si el teléfono es válido
     * @throws IllegalArgumentException si el teléfono no cumple el formato
     */
    public static boolean esTelefonoValido(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            return true;
        }
        if (!PATRON_TELEFONO.matcher(telefono).matches()) {
            throw new IllegalArgumentException("El formato del teléfono no es válido");
        }
        return true;
    }

    /**
     * Valida que la cantidad sea un número entero positivo.
     *
     * @param cantidad Cantidad a validar
     * @return true si la cantidad es válida
     * @throws IllegalArgumentException si la cantidad es negativa o cero
     */
    public static boolean esCantidadPositiva(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero positivo");
        }
        return true;
    }
}
