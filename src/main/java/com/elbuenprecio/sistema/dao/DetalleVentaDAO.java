package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.DetalleVenta;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad DetalleVenta.
 */
public class DetalleVentaDAO implements ReadableDAO<DetalleVenta, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(DetalleVentaDAO.class);

    private static final String SELECT_BY_VENTA = "SELECT dv.*, p.nombre AS nombre_producto FROM detalle_venta dv JOIN productos p ON dv.id_producto = p.id WHERE dv.id_venta = ?";
    private static final String SELECT_HISTORIAL_CLIENTE = "SELECT dv.*, p.nombre AS nombre_producto, v.fecha FROM detalle_venta dv JOIN productos p ON dv.id_producto = p.id JOIN ventas v ON dv.id_venta = v.id WHERE v.id_cliente = ? AND v.estado='completada' ORDER BY v.fecha DESC";

    /**
     * Lista los detalles de una venta específica.
     *
     * @param idVenta ID de la venta
     * @return Lista de detalles
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<DetalleVenta> listarPorVenta(int idVenta) throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_VENTA)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDetalle(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Obtiene el historial de compras de un cliente.
     *
     * @param idCliente ID del cliente
     * @return Lista de detalles con información de fecha de venta
     * @throws SQLException si ocurre un error
     */
    public List<DetalleVenta> listarHistorialCliente(int idCliente) throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_HISTORIAL_CLIENTE)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta d = mapearDetalle(rs);
                    d.setIdVenta(rs.getInt("id_venta"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }

    private static final String SELECT_BY_ID = "SELECT dv.*, p.nombre AS nombre_producto FROM detalle_venta dv JOIN productos p ON dv.id_producto = p.id WHERE dv.id = ?";
    private static final String SELECT_ALL = "SELECT dv.*, p.nombre AS nombre_producto FROM detalle_venta dv JOIN productos p ON dv.id_producto = p.id ORDER BY dv.id DESC LIMIT 200";

    @Override
    public DetalleVenta buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDetalle(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<DetalleVenta> listarTodos() throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearDetalle(rs));
            }
        }
        return lista;
    }

    private DetalleVenta mapearDetalle(ResultSet rs) throws SQLException {
        DetalleVenta d = new DetalleVenta();
        d.setId(rs.getInt("id"));
        d.setIdVenta(rs.getInt("id_venta"));
        d.setIdProducto(rs.getInt("id_producto"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        try {
            d.setNombreProducto(rs.getString("nombre_producto"));
        } catch (SQLException ignored) {}
        return d;
    }
}
