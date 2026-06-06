package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.*;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad Venta.
 * Maneja operaciones transaccionales de ventas completas.
 */
public class VentaDAO implements CrudDAO<Venta, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(VentaDAO.class);

    private static final String INSERT = "INSERT INTO ventas (fecha, total, metodo_pago, id_cliente, id_usuario, estado) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE ventas SET total=?, metodo_pago=?, id_cliente=?, estado=? WHERE id=?";
    private static final String DELETE_LOGICO = "UPDATE ventas SET estado='anulada' WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT * FROM ventas WHERE id=?";
    private static final String SELECT_ALL = "SELECT * FROM ventas WHERE estado='completada' ORDER BY fecha DESC";
    private static final String SELECT_BY_FECHA = "SELECT v.*, c.nombre AS nombre_cliente, c.apellido AS apellido_cliente FROM ventas v LEFT JOIN clientes c ON v.id_cliente = c.id WHERE v.estado='completada' AND v.fecha BETWEEN ? AND ? ORDER BY v.fecha DESC";
    private static final String SELECT_TOTAL_DIA = "SELECT COALESCE(SUM(total), 0) AS total, COUNT(*) AS cantidad FROM ventas WHERE estado='completada' AND DATE(fecha) = DATE(?)";
    private static final String SELECT_POR_USUARIO_FECHA = "SELECT * FROM ventas WHERE id_usuario=? AND estado='completada' AND DATE(fecha) = DATE(?) ORDER BY fecha";
    private static final String SELECT_TOTALES_POR_METODO = "SELECT metodo_pago, COALESCE(SUM(total), 0) AS total FROM ventas WHERE estado='completada' AND DATE(fecha) = DATE(?) GROUP BY metodo_pago";
    private static final String SELECT_ULTIMAS = "SELECT v.*, c.nombre AS nombre_cliente, c.apellido AS apellido_cliente FROM ventas v LEFT JOIN clientes c ON v.id_cliente = c.id WHERE v.estado='completada' ORDER BY v.fecha DESC LIMIT ?";

    /**
     * Registra una venta completa con sus detalles en una sola transacción.
     * Inserta la cabecera de venta, los detalles y actualiza el stock de productos.
     * Si algo falla, se hace ROLLBACK completo.
     *
     * @param venta    Cabecera de la venta
     * @param detalles Lista de detalles de la venta
     * @return ID de la venta generada
     * @throws SQLException si ocurre un error durante la transacción
     */
    public int registrarVentaCompleta(Venta venta, List<DetalleVenta> detalles) throws SQLException {
        Connection conn = null;
        try {
            conn = ConexionDB.getInstancia().getConexion();
            conn.setAutoCommit(false);

            int idVenta = insertarCabecera(venta, conn);

            ProductoDAO productoDAO = new ProductoDAO();
            for (DetalleVenta detalle : detalles) {
                detalle.setIdVenta(idVenta);
                insertarDetalle(detalle, conn);
                productoDAO.actualizarStock(detalle.getIdProducto(), -detalle.getCantidad(), conn);
            }

            conn.commit();
            logger.info("Venta #{} registrada exitosamente con {} productos", idVenta, detalles.size());
            return idVenta;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.error("Transacción de venta revertida por error: {}", e.getMessage());
                } catch (SQLException ex) {
                    logger.error("Error al hacer rollback: {}", ex.getMessage());
                }
            }
            throw new SQLException("Error al registrar la venta: " + e.getMessage(), e);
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

    private int insertarCabecera(Venta venta, Connection conn) throws SQLException {
        String sql = "INSERT INTO ventas (fecha, total, metodo_pago, id_cliente, id_usuario, estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            ps.setBigDecimal(2, venta.getTotal());
            ps.setString(3, venta.getMetodoPago().name().toLowerCase());
            if (venta.getIdCliente() != null) {
                ps.setInt(4, venta.getIdCliente());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setInt(5, venta.getIdUsuario());
            ps.setString(6, venta.getEstado().name().toLowerCase());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID de la venta generada");
            }
        }
    }

    private void insertarDetalle(DetalleVenta detalle, Connection conn) throws SQLException {
        String sql = "INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdVenta());
            ps.setInt(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setBigDecimal(4, detalle.getPrecioUnitario());
            ps.setBigDecimal(5, detalle.getSubtotal());
            ps.executeUpdate();
        }
    }

    /**
     * Lista ventas entre dos fechas.
     *
     * @param inicio Fecha y hora de inicio
     * @param fin    Fecha y hora de fin
     * @return Lista de ventas
     * @throws SQLException si ocurre un error
     */
    public List<Venta> listarPorFecha(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_FECHA)) {
            ps.setTimestamp(1, Timestamp.valueOf(inicio));
            ps.setTimestamp(2, Timestamp.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVentaConCliente(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene el total de ventas y cantidad de transacciones del día.
     *
     * @param fecha Fecha a consultar
     * @return Arreglo [total, cantidad]
     * @throws SQLException si ocurre un error
     */
    public Object[] obtenerTotalDelDia(LocalDateTime fecha) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_TOTAL_DIA)) {
            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{rs.getBigDecimal("total"), rs.getInt("cantidad")};
                }
            }
        }
        return new Object[]{java.math.BigDecimal.ZERO, 0};
    }

    /**
     * Obtiene los totales agrupados por método de pago para una fecha.
     *
     * @param fecha Fecha para el cierre
     * @return Lista de arreglos [metodo_pago, total]
     * @throws SQLException si ocurre un error
     */
    public List<Object[]> obtenerTotalesPorMetodoPago(LocalDateTime fecha) throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_TOTALES_POR_METODO)) {
            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{rs.getString("metodo_pago"), rs.getBigDecimal("total")});
                }
            }
        }
        return lista;
    }

    /**
     * Lista ventas de un usuario en una fecha específica.
     *
     * @param idUsuario ID del usuario
     * @param fecha     Fecha
     * @return Lista de ventas
     */
    public List<Venta> listarPorUsuarioYFecha(int idUsuario, LocalDate fecha) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_POR_USUARIO_FECHA)) {
            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVenta(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene las últimas N ventas.
     *
     * @param limite Número de ventas a obtener
     * @return Lista de ventas con nombre de cliente
     */
    public List<Venta> listarUltimas(int limite) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ULTIMAS)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVentaConCliente(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Anula una venta (eliminación lógica) y restaura el stock de los productos.
     */
    public boolean anularVenta(int idVenta) throws SQLException {
        Connection conn = null;
        try {
            conn = ConexionDB.getInstancia().getConexion();
            conn.setAutoCommit(false);
            
            // 1. Cambiar el estado a anulada
            try (PreparedStatement ps = conn.prepareStatement(DELETE_LOGICO)) {
                ps.setInt(1, idVenta);
                int afectados = ps.executeUpdate();
                if (afectados == 0) {
                    conn.rollback();
                    return false;
                }
            }
            
            // 2. Obtener los detalles de la venta para devolver el stock
            ProductoDAO productoDAO = new ProductoDAO();
            String sqlDetalle = "SELECT id_producto, cantidad FROM detalle_venta WHERE id_venta=?";
            try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle)) {
                psDetalle.setInt(1, idVenta);
                try (ResultSet rs = psDetalle.executeQuery()) {
                    while (rs.next()) {
                        int idProducto = rs.getInt("id_producto");
                        int cantidad = rs.getInt("cantidad");
                        // Restauramos el stock sumando la cantidad
                        productoDAO.actualizarStock(idProducto, cantidad, conn);
                    }
                }
            }
            
            conn.commit();
            logger.info("Venta #{} anulada exitosamente y stock restaurado", idVenta);
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.error("Error al anular venta, rollback ejecutado: {}", e.getMessage());
                } catch (SQLException ex) {
                    logger.error("Error al hacer rollback en anularVenta: {}", ex.getMessage());
                }
            }
            throw new SQLException("Error al anular la venta: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.error("Error al cerrar conexión en anularVenta: {}", e.getMessage());
                }
            }
        }
    }

    @Override
    public boolean crear(Venta venta) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setTimestamp(1, Timestamp.valueOf(venta.getFecha()));
            ps.setBigDecimal(2, venta.getTotal());
            ps.setString(3, venta.getMetodoPago().name().toLowerCase());
            if (venta.getIdCliente() != null) {
                ps.setInt(4, venta.getIdCliente());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setInt(5, venta.getIdUsuario());
            ps.setString(6, venta.getEstado().name().toLowerCase());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Venta venta) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setBigDecimal(1, venta.getTotal());
            ps.setString(2, venta.getMetodoPago().name().toLowerCase());
            if (venta.getIdCliente() != null) {
                ps.setInt(3, venta.getIdCliente());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, venta.getEstado().name().toLowerCase());
            ps.setInt(5, venta.getId());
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
    public Venta buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearVenta(rs) : null;
            }
        }
    }

    @Override
    public List<Venta> listarTodos() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearVenta(rs));
            }
        }
        return lista;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        java.sql.Timestamp ts = rs.getTimestamp("fecha");
        if (ts != null) {
            v.setFecha(ts.toLocalDateTime());
        }
        v.setTotal(rs.getBigDecimal("total"));
        v.setMetodoPago(MetodoPago.valueOf(rs.getString("metodo_pago").toUpperCase()));
        v.setIdCliente(rs.getObject("id_cliente") != null ? rs.getInt("id_cliente") : null);
        v.setIdUsuario(rs.getInt("id_usuario"));
        v.setEstado(EstadoVenta.valueOf(rs.getString("estado").toUpperCase()));
        return v;
    }

    private Venta mapearVentaConCliente(ResultSet rs) throws SQLException {
        Venta v = mapearVenta(rs);
        try {
            String nombreCliente = rs.getString("nombre_cliente");
            String apellidoCliente = rs.getString("apellido_cliente");
            if (nombreCliente != null || apellidoCliente != null) {
                StringBuilder nombreCompleto = new StringBuilder();
                if (nombreCliente != null) nombreCompleto.append(nombreCliente);
                if (apellidoCliente != null) {
                    if (nombreCompleto.length() > 0) nombreCompleto.append(" ");
                    nombreCompleto.append(apellidoCliente);
                }
                v.setNombreCliente(nombreCompleto.toString());
            }
        } catch (SQLException ignored) {}
        return v;
    }
}
