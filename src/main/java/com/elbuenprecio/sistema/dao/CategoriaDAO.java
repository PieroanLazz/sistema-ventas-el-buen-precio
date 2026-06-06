package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.Categoria;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad Categoria.
 */
public class CategoriaDAO implements CrudDAO<Categoria, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(CategoriaDAO.class);

    private static final String INSERT = "INSERT INTO categorias (nombre, descripcion, activo) VALUES (?, ?, ?)";
    private static final String UPDATE = "UPDATE categorias SET nombre=?, descripcion=?, activo=? WHERE id=?";
    private static final String DELETE_LOGICO = "UPDATE categorias SET activo=0 WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM categorias WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM categorias WHERE activo=1 ORDER BY nombre";

    @Override
    public boolean crear(Categoria categoria) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());
            ps.setBoolean(3, categoria.isActivo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Categoria categoria) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());
            ps.setBoolean(3, categoria.isActivo());
            ps.setInt(4, categoria.getId());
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
    public Categoria buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearCategoria(rs) : null;
            }
        }
    }

    @Override
    public List<Categoria> listarTodos() throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCategoria(rs));
            }
        }
        return lista;
    }

    private Categoria mapearCategoria(ResultSet rs) throws SQLException {
        return new Categoria(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBoolean("activo")
        );
    }
}
