package com.elbuenprecio.sistema.util;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class Validador {

    private static final Pattern PATRON_DNI = Pattern.compile("\\d{8}");
    private static final Pattern PATRON_RUC = Pattern.compile("\\d{11}");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9+\\- ]{6,20}$");
    private static final Pattern PATRON_PASSWORD_MAYUSCULA = Pattern.compile(".*[A-Z].*");
    private static final Pattern PATRON_PASSWORD_MINUSCULA = Pattern.compile(".*[a-z].*");
    private static final Pattern PATRON_PASSWORD_DIGITO = Pattern.compile(".*\\d.*");
    private static final Pattern PATRON_PASSWORD_ESPECIAL = Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");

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
        if (StringUtils.isBlank(email)) {
            return true;
        }
        if (!EmailValidator.getInstance().isValid(email)) {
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
        Preconditions.checkArgument(valor != null && valor.compareTo(BigDecimal.ZERO) > 0,
                "El valor debe ser un número decimal positivo mayor a cero");
        return true;
    }

    public static boolean esCampoVacio(String campo) {
        Preconditions.checkArgument(StringUtils.isNotBlank(campo),
                "Este campo no puede estar vacío");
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
        if (StringUtils.isBlank(telefono)) {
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

    public static boolean esLongitudValida(String valor, int min, int max, String nombreCampo) {
        if (valor == null || valor.length() < min || valor.length() > max) {
            throw new IllegalArgumentException(
                    nombreCampo + " debe tener entre " + min + " y " + max + " caracteres");
        }
        return true;
    }

    public static boolean esPasswordSegura(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        if (!PATRON_PASSWORD_MAYUSCULA.matcher(password).matches()) {
            throw new IllegalArgumentException("La contraseña debe contener al menos una letra mayúscula");
        }
        if (!PATRON_PASSWORD_MINUSCULA.matcher(password).matches()) {
            throw new IllegalArgumentException("La contraseña debe contener al menos una letra minúscula");
        }
        if (!PATRON_PASSWORD_DIGITO.matcher(password).matches()) {
            throw new IllegalArgumentException("La contraseña debe contener al menos un dígito");
        }
        if (!PATRON_PASSWORD_ESPECIAL.matcher(password).matches()) {
            throw new IllegalArgumentException("La contraseña debe contener al menos un carácter especial");
        }
        return true;
    }
}
