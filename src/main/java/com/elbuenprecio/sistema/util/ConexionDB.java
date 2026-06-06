package com.elbuenprecio.sistema.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Clase Singleton que gestiona la conexión a la base de datos MySQL.
 * Retorna una nueva conexión cada vez que se requiere.
 */
public class ConexionDB {

    private static final Logger logger = LoggerFactory.getLogger(ConexionDB.class);

    private static ConexionDB instancia;
    private final String url;
    private final String usuario;
    private final String password;

    /**
     * Constructor privado que lee la configuración desde db.properties.
     *
     * @throws RuntimeException si no se puede cargar la configuración
     */
    private ConexionDB() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("No se encontró el archivo db.properties en resources");
            }
            props.load(input);
            this.url = props.getProperty("db.url");
            this.usuario = props.getProperty("db.usuario");
            this.password = props.getProperty("db.password");
            
            // Cargar el driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            logger.info("Configuración de base de datos cargada exitosamente");
        } catch (Exception e) {
            logger.error("Error al cargar db.properties: {}", e.getMessage());
            throw new RuntimeException("Error al cargar la configuración de base de datos", e);
        }
    }

    /**
     * Retorna la instancia única de ConexionDB (thread-safe).
     *
     * @return instancia única de ConexionDB
     */
    public static synchronized ConexionDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    /**
     * Obtiene una nueva conexión a la base de datos.
     *
     * @return Connection activa
     * @throws SQLException si no se puede establecer la conexión
     */
    public Connection getConexion() throws SQLException {
        try {
            Connection conexion = DriverManager.getConnection(url, usuario, password);
            try (var stmt = conexion.createStatement()) {
                stmt.execute("SET NAMES utf8mb4");
            }
            logger.info("Conexión a base de datos establecida exitosamente");
            return conexion;
        } catch (SQLException e) {
            logger.error("Error al conectar a la base de datos: {}", e.getMessage());
            throw new SQLException("Error al conectar a la base de datos MySQL: " + e.getMessage(), e);
        }
    }
}
