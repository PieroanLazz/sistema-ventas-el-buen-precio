package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.Cliente;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad Cliente.
 */
public class ClienteDAO implements CrudDAO<Cliente, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(ClienteDAO.class);

    private static final String INSERT = "INSERT INTO clientes (nombre, apellido, dni, telefono, email, direccion, activo) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE clientes SET nombre=?, apellido=?, dni=?, telefono=?, email=?, direccion=?, activo=? WHERE id=?";
    private static final String DELETE_LOGICO = "UPDATE clientes SET activo=0 WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM clientes WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM clientes WHERE activo=1 ORDER BY apellido, nombre";
    private static final String SELECT_BY_DNI = "SELECT * FROM clientes WHERE dni=?";
    private static final String SELECT_BY_NOMBRE = "SELECT * FROM clientes WHERE activo=1 AND (nombre LIKE ? OR apellido LIKE ?) ORDER BY apellido, nombre";

    /**
     * Busca un cliente por su DNI.
     *
     * @param dni DNI del cliente
     * @return Cliente encontrado o null
     * @throws SQLException si ocurre un error de base de datos
     */
    public Cliente buscarPorDni(String dni) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_DNI)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearCliente(rs) : null;
            }
        }
    }

    /**
     * Busca clientes por nombre o apellido.
     *
     * @param nombre Texto a buscar
     * @return Lista de clientes que coinciden
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Cliente> buscarPorNombre(String nombre) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        if (nombre == null || nombre.trim().isEmpty()) {
            return lista;
        }
        String busqueda = nombre.trim().replaceAll("[%_]", "\\\\$0");
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_NOMBRE)) {
            String patron = "%" + busqueda + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCliente(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public boolean crear(Cliente cliente) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getDni());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getEmail());
            ps.setString(6, cliente.getDireccion());
            ps.setBoolean(7, cliente.isActivo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getDni());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getEmail());
            ps.setString(6, cliente.getDireccion());
            ps.setBoolean(7, cliente.isActivo());
            ps.setInt(8, cliente.getId());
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
    public Cliente buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearCliente(rs) : null;
            }
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("apellido"),
                rs.getString("dni"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("direccion"),
                rs.getBoolean("activo")
        );
    }
}
