package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.UsuarioDAO;
import com.elbuenprecio.sistema.model.Rol;
import com.elbuenprecio.sistema.model.Usuario;
import com.elbuenprecio.sistema.util.SesionActual;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    private static final int MAX_INTENTOS = 3;

    private final UsuarioDAO usuarioDAO;
    private final Map<String, Integer> intentosPorUsuario = new ConcurrentHashMap<>();

    private static final Map<Rol, Set<String>> PERMISOS_POR_ROL = Map.of(
            Rol.ADMIN, Set.of("ventas", "productos", "clientes", "proveedores", "inventario", "reportes", "usuarios", "cierre_caja"),
            Rol.VENDEDOR, Set.of("ventas", "clientes", "cierre_caja"),
            Rol.ALMACENERO, Set.of("productos", "inventario", "proveedores")
    );

    public LoginController(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public LoginController() {
        this(new UsuarioDAO());
    }

    public Usuario autenticar(String usuario, String password) {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new SecurityException("Debe ingresar un nombre de usuario");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new SecurityException("Debe ingresar su contraseña");
        }

        String usuarioTrim = usuario.trim();
        int intentos = intentosPorUsuario.getOrDefault(usuarioTrim, 0);
        if (intentos >= MAX_INTENTOS) {
            throw new SecurityException("Cuenta bloqueada temporalmente por múltiples intentos fallidos. Contacte al administrador.");
        }

        try {
            Usuario usuarioAutenticado = usuarioDAO.autenticar(usuarioTrim, password);
            SesionActual.iniciarSesion(usuarioAutenticado);
            intentosPorUsuario.remove(usuarioTrim);
            logger.info("Inicio de sesión exitoso: {}", usuarioTrim);
            return usuarioAutenticado;
        } catch (SecurityException e) {
            intentosPorUsuario.merge(usuarioTrim, 1, Integer::sum);
            int nuevosIntentos = intentosPorUsuario.get(usuarioTrim);
            logger.warn("Intento de inicio de sesión fallido ({}/{}): {}", nuevosIntentos, MAX_INTENTOS, usuarioTrim);
            throw e;
        } catch (SQLException e) {
            logger.error("Error de base de datos en autenticación: {}", e.getMessage());
            throw new SecurityException("Error del sistema al autenticar. Intente nuevamente.");
        }
    }

    public boolean tienePermiso(String modulo) {
        Usuario usuario = SesionActual.getUsuarioLogueado();
        if (usuario == null || usuario.getRol() == null) {
            return false;
        }
        Set<String> permisos = PERMISOS_POR_ROL.get(usuario.getRol());
        return permisos != null && permisos.contains(modulo);
    }

    public void cerrarSesion() {
        String usuario = SesionActual.getUsuarioLogueado() != null ?
                SesionActual.getUsuarioLogueado().getUsuario() : "desconocido";
        SesionActual.cerrarSesion();
        logger.info("Sesión cerrada: {}", usuario);
    }
}
