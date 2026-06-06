package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.UsuarioDAO;
import com.elbuenprecio.sistema.model.Usuario;
import com.elbuenprecio.sistema.util.SesionActual;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Controlador para la autenticación y gestión de sesiones de usuario.
 */
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    private static final int MAX_INTENTOS = 3;

    private final UsuarioDAO usuarioDAO;
    private static int intentosFallidos;

    public LoginController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Autentica un usuario en el sistema.
     *
     * @param usuario  Nombre de usuario
     * @param password Contraseña en texto plano
     * @return Usuario autenticado
     * @throws SecurityException si las credenciales son inválidas o la cuenta está bloqueada
     */
    public Usuario autenticar(String usuario, String password) {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new SecurityException("Debe ingresar un nombre de usuario");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new SecurityException("Debe ingresar su contraseña");
        }

        if (intentosFallidos >= MAX_INTENTOS) {
            throw new SecurityException("Cuenta bloqueada temporalmente por múltiples intentos fallidos. Contacte al administrador.");
        }

        try {
            Usuario usuarioAutenticado = usuarioDAO.autenticar(usuario.trim(), password);
            SesionActual.iniciarSesion(usuarioAutenticado);
            intentosFallidos = 0;
            logger.info("Inicio de sesión exitoso: {}", usuario);
            return usuarioAutenticado;
        } catch (SecurityException e) {
            intentosFallidos++;
            logger.warn("Intento de inicio de sesión fallido ({}/{}): {}", intentosFallidos, MAX_INTENTOS, usuario);
            throw e;
        } catch (SQLException e) {
            logger.error("Error de base de datos en autenticación: {}", e.getMessage());
            throw new SecurityException("Error del sistema al autenticar. Intente nuevamente.");
        }
    }

    /**
     * Cierra la sesión del usuario actual.
     */
    public void cerrarSesion() {
        String usuario = SesionActual.getUsuarioLogueado() != null ?
                SesionActual.getUsuarioLogueado().getUsuario() : "desconocido";
        SesionActual.cerrarSesion();
        intentosFallidos = 0;
        logger.info("Sesión cerrada: {}", usuario);
    }
}
