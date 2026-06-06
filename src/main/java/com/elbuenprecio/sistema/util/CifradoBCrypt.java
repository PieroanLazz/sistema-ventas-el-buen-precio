package com.elbuenprecio.sistema.util;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clase utilitaria para el hash y verificación de contraseñas usando BCrypt.
 * Costo configurado en 12 por seguridad.
 */
public class CifradoBCrypt {

    private static final Logger logger = LoggerFactory.getLogger(CifradoBCrypt.class);
    private static final int COSTO = 12;

    /**
     * Genera un hash BCrypt para la contraseña en texto plano.
     *
     * @param passwordPlano Contraseña en texto plano
     * @return Hash BCrypt de la contraseña
     * @throws IllegalArgumentException si la contraseña es nula o vacía
     */
    public static String hashearPassword(String passwordPlano) {
        if (passwordPlano == null || passwordPlano.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        logger.debug("Generando hash BCrypt con costo {}", COSTO);
        return BCrypt.hashpw(passwordPlano, BCrypt.gensalt(COSTO));
    }

    /**
     * Verifica si una contraseña en texto plano corresponde a un hash BCrypt.
     *
     * @param passwordPlano Contraseña en texto plano
     * @param passwordHash  Hash BCrypt almacenado
     * @return true si la contraseña coincide, false en caso contrario
     */
    public static boolean verificarPassword(String passwordPlano, String passwordHash) {
        if (passwordPlano == null || passwordHash == null) {
            return false;
        }
        return BCrypt.checkpw(passwordPlano, passwordHash);
    }
}
