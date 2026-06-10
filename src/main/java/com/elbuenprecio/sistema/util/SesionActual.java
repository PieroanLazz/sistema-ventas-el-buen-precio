package com.elbuenprecio.sistema.util;

import com.elbuenprecio.sistema.model.Usuario;

/**
 * Clase que mantiene la sesión activa del usuario logueado.
 * Thread-safe mediante almacenamiento en ThreadLocal.
 */
public class SesionActual {

    private static final ThreadLocal<Usuario> USUARIO_ACTUAL = new ThreadLocal<>();

    private SesionActual() {}

    public static void iniciarSesion(Usuario usuario) {
        if (usuario != null) {
            usuario.setPasswordHash(null);
        }
        USUARIO_ACTUAL.set(usuario);
    }

    public static Usuario getUsuarioLogueado() {
        return USUARIO_ACTUAL.get();
    }

    public static Integer getIdUsuario() {
        Usuario u = USUARIO_ACTUAL.get();
        return u != null ? u.getId() : null;
    }

    public static boolean haySesionActiva() {
        return USUARIO_ACTUAL.get() != null;
    }

    public static void cerrarSesion() {
        USUARIO_ACTUAL.remove();
    }
}
