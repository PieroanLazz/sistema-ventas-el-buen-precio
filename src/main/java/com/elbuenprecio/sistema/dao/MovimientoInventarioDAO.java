package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.MovimientoInventario;
import com.elbuenprecio.sistema.model.TipoMovimiento;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad MovimientoInventario.
 * Registra movimientos de stock con transaccionalidad.
 */
public class MovimientoInventarioDAO implements ReadableDAO<MovimientoInventario, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(MovimientoInventarioDAO.class);
    private final ProductoDAO productoDAO;

    public MovimientoInventarioDAO() {
        this.productoDAO = new ProductoDAO();
    }

    public MovimientoInventarioDAO(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    private static final String INSERT = "INSERT INTO movimientos_inventario (id_producto, fecha, tipo, cantidad, motivo, id_usuario) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_PRODUCTO = "SELECT m.*, p.nombre AS nombre_producto, u.nombre AS nombre_usuario FROM movimientos_inventario m JOIN productos p ON m.id_producto = p.id JOIN usuarios u ON m.id_usuario = u.id WHERE m.id_producto = ? ORDER BY m.fecha DESC";
    private static final String SELECT_BY_PERIODO = "SELECT m.*, p.nombre AS nombre_producto, u.nombre AS nombre_usuario FROM movimientos_inventario m JOIN productos p ON m.id_producto = p.id JOIN usuarios u ON m.id_usuario = u.id WHERE m.fecha BETWEEN ? AND ? ORDER BY m.fecha DESC";
    private static final String SELECT_ALL = "SELECT m.*, p.nombre AS nombre_producto, u.nombre AS nombre_usuario FROM movimientos_inventario m JOIN productos p ON m.id_producto = p.id JOIN usuarios u ON m.id_usuario = u.id ORDER BY m.fecha DESC LIMIT 200";

    private static final String SELECT_BY_ID = "SELECT m.*, p.nombre AS nombre_producto, u.nombre AS nombre_usuario FROM movimientos_inventario m JOIN productos p ON m.id_producto = p.id JOIN usuarios u ON m.id_usuario = u.id WHERE m.id = ?";

    /**
     * Registra un movimiento de inventario y actualiza el stock del producto
     * en una sola transacción.
     *
     * @param movimiento Movimiento de inventario a registrar
     * @throws SQLException si ocurre un error durante la transacción
     */
    public void registrarMovimiento(MovimientoInventario movimiento) throws SQLException {
        Connection conn = null;
        try {
            conn = ConexionDB.getInstancia().getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
                ps.setInt(1, movimiento.getIdProducto());
                ps.setTimestamp(2, Timestamp.valueOf(movimiento.getFecha()));
                ps.setString(3, movimiento.getTipo().name().toLowerCase());
                ps.setInt(4, movimiento.getCantidad());
                ps.setString(5, movimiento.getMotivo());
                ps.setInt(6, movimiento.getIdUsuario());
                ps.executeUpdate();
            }

            int signo;
            switch (movimiento.getTipo()) {
                case ENTRADA -> signo = 1;
                case SALIDA, MERMA -> signo = -1;
                default -> throw new SQLException("Tipo de movimiento inválido: " + movimiento.getTipo());
            }

        this.productoDAO.actualizarStock(movimiento.getIdProducto(), signo * movimiento.getCantidad(), conn);

            conn.commit();
            logger.info("Movimiento {} registrado: producto={}, cantidad={}", movimiento.getTipo(), movimiento.getIdProducto(), movimiento.getCantidad());
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Error al hacer rollback: {}", ex.getMessage());
                }
            }
            throw new SQLException("Error al registrar movimiento de inventario: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.error("Error al cerrar conexión: {}", e.getMessage());
                }
            }
        }
    }

    @Override
    public MovimientoInventario buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearMovimiento(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lista movimientos de un producto específico.
     *
     * @param idProducto ID del producto
     * @return Lista de movimientos
     * @throws SQLException si ocurre un error
     */
    public List<MovimientoInventario> listarPorProducto(int idProducto) throws SQLException {
        List<MovimientoInventario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PRODUCTO)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMovimiento(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista movimientos en un período de tiempo.
     *
     * @param inicio Fecha y hora de inicio
     * @param fin    Fecha y hora de fin
     * @return Lista de movimientos
     * @throws SQLException si ocurre un error
     */
    public List<MovimientoInventario> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        List<MovimientoInventario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_PERIODO)) {
            ps.setTimestamp(1, Timestamp.valueOf(inicio));
            ps.setTimestamp(2, Timestamp.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMovimiento(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista todos los movimientos (hasta 200).
     */
    @Override
    public List<MovimientoInventario> listarTodos() throws SQLException {
        List<MovimientoInventario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearMovimiento(rs));
            }
        }
        return lista;
    }

    private MovimientoInventario mapearMovimiento(ResultSet rs) throws SQLException {
        MovimientoInventario m = new MovimientoInventario();
        m.setId(rs.getInt("id"));
        m.setIdProducto(rs.getInt("id_producto"));
        java.sql.Timestamp ts = rs.getTimestamp("fecha");
        if (ts != null) {
            m.setFecha(ts.toLocalDateTime());
        }
        m.setTipo(TipoMovimiento.valueOf(rs.getString("tipo").toUpperCase()));
        m.setCantidad(rs.getInt("cantidad"));
        m.setMotivo(rs.getString("motivo"));
        m.setIdUsuario(rs.getInt("id_usuario"));
        try {
            m.setNombreProducto(rs.getString("nombre_producto"));
            m.setNombreUsuario(rs.getString("nombre_usuario"));
        } catch (SQLException ignored) {}
        return m;
    }
}
