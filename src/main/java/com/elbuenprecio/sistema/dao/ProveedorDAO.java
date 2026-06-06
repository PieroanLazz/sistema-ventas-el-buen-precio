package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad Proveedor.
 */
public class ProveedorDAO implements CrudDAO<Proveedor, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(ProveedorDAO.class);

    private static final String INSERT = "INSERT INTO proveedores (razon_social, ruc, telefono, email, direccion, activo) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE proveedores SET razon_social=?, ruc=?, telefono=?, email=?, direccion=?, activo=? WHERE id=?";
    private static final String DELETE_LOGICO = "UPDATE proveedores SET activo=0 WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM proveedores WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM proveedores WHERE activo=1 ORDER BY razon_social";
    private static final String SELECT_BY_RUC = "SELECT * FROM proveedores WHERE ruc=?";

    /**
     * Busca un proveedor por su RUC.
     *
     * @param ruc RUC del proveedor
     * @return Proveedor encontrado o null
     * @throws SQLException si ocurre un error de base de datos
     */
    public Proveedor buscarPorRuc(String ruc) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_RUC)) {
            ps.setString(1, ruc);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearProveedor(rs) : null;
            }
        }
    }

    @Override
    public boolean crear(Proveedor proveedor) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, proveedor.getRazonSocial());
            ps.setString(2, proveedor.getRuc());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setString(5, proveedor.getDireccion());
            ps.setBoolean(6, proveedor.isActivo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Proveedor proveedor) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, proveedor.getRazonSocial());
            ps.setString(2, proveedor.getRuc());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setString(5, proveedor.getDireccion());
            ps.setBoolean(6, proveedor.isActivo());
            ps.setInt(7, proveedor.getId());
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
    public Proveedor buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearProveedor(rs) : null;
            }
        }
    }

    @Override
    public List<Proveedor> listarTodos() throws SQLException {
        List<Proveedor> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProveedor(rs));
            }
        }
        return lista;
    }

    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getInt("id"),
                rs.getString("razon_social"),
                rs.getString("ruc"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("direccion"),
                rs.getBoolean("activo")
        );
    }
}
