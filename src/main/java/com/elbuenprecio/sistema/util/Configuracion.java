package com.elbuenprecio.sistema.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

/**
 * Clase que gestiona la configuración de la aplicación desde archivos properties.
 */
public class Configuracion {

    private static final Logger logger = LoggerFactory.getLogger(Configuracion.class);
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = Configuracion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
                logger.info("Archivo db.properties cargado correctamente");
            } else {
                logger.warn("No se encontró db.properties, usando valores por defecto");
            }
        } catch (Exception e) {
            logger.error("Error al cargar db.properties: {}", e.getMessage());
        }
    }

    /**
     * Retorna la URL de conexión a la base de datos.
     */
    public static String getDbUrl() {
        return properties.getProperty("db.url", "jdbc:mysql://localhost:3306/elbuen_precio_db?useSSL=false&serverTimezone=America/Lima");
    }

    /**
     * Retorna el usuario de la base de datos.
     */
    public static String getDbUsuario() {
        return properties.getProperty("db.usuario", "app_elbuen_precio");
    }

    /**
     * Retorna la contraseña de la base de datos.
     */
    public static String getDbPassword() {
        return properties.getProperty("db.password", "app_password");
    }

    /**
     * Retorna el nombre de la aplicación.
     */
    public static String getAppNombre() {
        return "El Buen Precio - Sistema de Gestión";
    }
}
