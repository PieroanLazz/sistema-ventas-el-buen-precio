package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.UsuarioDAO;
import com.elbuenprecio.sistema.model.Rol;
import com.elbuenprecio.sistema.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LoginControllerTest {

    private UsuarioDAO usuarioDAO;
    private LoginController loginController;

    @BeforeEach
    void setup() {
        usuarioDAO = Mockito.mock(UsuarioDAO.class);
        loginController = new LoginController(usuarioDAO);
    }

    @Test
    public void testAutenticacionExitosa() throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setUsuario("admin");
        usuario.setRol(Rol.ADMIN);
        when(usuarioDAO.autenticar("admin", "1234")).thenReturn(usuario);

        Usuario resultado = loginController.autenticar("admin", "1234");
        assertNotNull(resultado);
        assertEquals("admin", resultado.getUsuario());
    }

    @Test
    public void testAutenticacionFallida() throws SQLException {
        when(usuarioDAO.autenticar("admin", "wrong")).thenThrow(new SecurityException("Usuario o contraseña incorrectos"));

        assertThrows(SecurityException.class, () -> loginController.autenticar("admin", "wrong"));
    }

    @Test
    public void testUsuarioVacioLanzaExcepcion() {
        assertThrows(SecurityException.class, () -> loginController.autenticar("", "1234"));
        assertThrows(SecurityException.class, () -> loginController.autenticar(null, "1234"));
    }

    @Test
    public void testPasswordVaciaLanzaExcepcion() {
        assertThrows(SecurityException.class, () -> loginController.autenticar("admin", ""));
        assertThrows(SecurityException.class, () -> loginController.autenticar("admin", null));
    }

    @Test
    public void testBloqueoPorIntentosFallidos() throws SQLException {
        when(usuarioDAO.autenticar("locked", "wrong")).thenThrow(new SecurityException("Usuario o contraseña incorrectos"));

        for (int i = 0; i < 3; i++) {
            assertThrows(SecurityException.class, () -> loginController.autenticar("locked", "wrong"));
        }

        SecurityException ex = assertThrows(SecurityException.class,
                () -> loginController.autenticar("locked", "wrong"));
        assertTrue(ex.getMessage().contains("bloqueada"));
    }

    @Test
    public void testPermisosAdmin() throws SQLException {
        Usuario admin = new Usuario();
        admin.setRol(Rol.ADMIN);
        com.elbuenprecio.sistema.util.SesionActual.iniciarSesion(admin);

        assertTrue(loginController.tienePermiso("ventas"));
        assertTrue(loginController.tienePermiso("productos"));
        assertTrue(loginController.tienePermiso("reportes"));
        assertTrue(loginController.tienePermiso("usuarios"));
        com.elbuenprecio.sistema.util.SesionActual.cerrarSesion();
    }

    @Test
    public void testPermisosVendedor() throws SQLException {
        Usuario vendedor = new Usuario();
        vendedor.setRol(Rol.VENDEDOR);
        com.elbuenprecio.sistema.util.SesionActual.iniciarSesion(vendedor);

        assertTrue(loginController.tienePermiso("ventas"));
        assertTrue(loginController.tienePermiso("clientes"));
        assertFalse(loginController.tienePermiso("productos"));
        assertFalse(loginController.tienePermiso("reportes"));
        com.elbuenprecio.sistema.util.SesionActual.cerrarSesion();
    }

    @Test
    public void testPermisosAlmacenero() throws SQLException {
        Usuario almacenero = new Usuario();
        almacenero.setRol(Rol.ALMACENERO);
        com.elbuenprecio.sistema.util.SesionActual.iniciarSesion(almacenero);

        assertTrue(loginController.tienePermiso("productos"));
        assertTrue(loginController.tienePermiso("inventario"));
        assertFalse(loginController.tienePermiso("ventas"));
        assertFalse(loginController.tienePermiso("reportes"));
        com.elbuenprecio.sistema.util.SesionActual.cerrarSesion();
    }
}
