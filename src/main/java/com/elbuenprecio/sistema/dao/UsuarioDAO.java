package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.Usuario;
import com.elbuenprecio.sistema.model.Rol;
import com.elbuenprecio.sistema.util.CifradoBCrypt;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad Usuario.
 * Gestiona autenticación y operaciones CRUD de usuarios.
 */
public class UsuarioDAO implements CrudDAO<Usuario, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioDAO.class);

    private static final String INSERT = "INSERT INTO usuarios (nombre, usuario, password_hash, rol, activo) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE usuarios SET nombre=?, usuario=?, rol=?, activo=? WHERE id=?";
    private static final String DELETE_LOGICO = "UPDATE usuarios SET activo=0 WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM usuarios WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM usuarios WHERE activo=1";
    private static final String SELECT_BY_USERNAME = "SELECT * FROM usuarios WHERE usuario=?";
    private static final String EXISTE_USUARIO = "SELECT COUNT(*) FROM usuarios WHERE usuario=?";

    /**
     * Autentica un usuario con su nombre de usuario y contraseña.
     *
     * @param usuario       Nombre de usuario
     * @param passwordPlano Contraseña en texto plano
     * @return Usuario autenticado
     * @throws SQLException       si ocurre un error de base de datos
     * @throws SecurityException  si las credenciales son inválidas
     */
    public Usuario autenticar(String usuario, String passwordPlano) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USERNAME)) {

            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashAlmacenado = rs.getString("password_hash");
                    if (!rs.getBoolean("activo")) {
                        throw new SecurityException("El usuario se encuentra desactivado. Contacte al administrador.");
                    }
                    if (CifradoBCrypt.verificarPassword(passwordPlano, hashAlmacenado)) {
                        logger.info("Autenticación exitosa para usuario: {}", usuario);
                        return mapearUsuario(rs);
                    }
                }
                throw new SecurityException("Usuario o contraseña incorrectos");
            }
        } catch (SQLException e) {
            logger.error("Error en autenticación: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Cambia la contraseña de un usuario.
     *
     * @param idUsuario       ID del usuario
     * @param nuevaPassword   Nueva contraseña en texto plano
     * @return true si se cambió correctamente
     * @throws SQLException si ocurre un error de base de datos
     */
    public boolean cambiarPassword(int idUsuario, String nuevaPassword) throws SQLException {
        String hash = CifradoBCrypt.hashearPassword(nuevaPassword);
        String sql = "UPDATE usuarios SET password_hash=? WHERE id=?";
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, idUsuario);
            int afectados = ps.executeUpdate();
            logger.info("Contraseña cambiada para usuario ID: {}", idUsuario);
            return afectados > 0;
        }
    }

    /**
     * Verifica si ya existe un usuario con el nombre dado.
     *
     * @param usuario Nombre de usuario a verificar
     * @return true si ya existe
     * @throws SQLException si ocurre un error de base de datos
     */
    public boolean existeUsuario(String usuario) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(EXISTE_USUARIO)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Lista solo usuarios activos.
     */
    public List<Usuario> listarActivos() throws SQLException {
        return listarTodos();
    }

    @Override
    public boolean crear(Usuario usuario) throws SQLException {
        String hash = CifradoBCrypt.hashearPassword(usuario.getPasswordHash());
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getUsuario());
            ps.setString(3, hash);
            ps.setString(4, usuario.getRol().name().toLowerCase());
            ps.setBoolean(5, usuario.isActivo());
            int afectados = ps.executeUpdate();
            logger.info("Usuario creado: {}", usuario.getUsuario());
            return afectados > 0;
        }
    }

    @Override
    public boolean actualizar(Usuario usuario) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getUsuario());
            ps.setString(3, usuario.getRol().name().toLowerCase());
            ps.setBoolean(4, usuario.isActivo());
            ps.setInt(5, usuario.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminarLogico(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(DELETE_LOGICO)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Usuario buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearUsuario(rs) : null;
            }
        }
    }

    @Override
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        }
        return lista;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setUsuario(rs.getString("usuario"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(Rol.valueOf(rs.getString("rol").toUpperCase()));
        u.setActivo(rs.getBoolean("activo"));
        if (rs.getTimestamp("fecha_creacion") != null) {
            u.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        }
        return u;
    }
}
