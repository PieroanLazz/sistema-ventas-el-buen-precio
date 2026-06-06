package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.util.ConexionDB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la entidad Producto.
 */
public class ProductoDAO implements CrudDAO<Producto, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(ProductoDAO.class);

    private static final String INSERT = "INSERT INTO productos (nombre, precio_compra, precio_venta, stock, stock_min, id_categoria, id_proveedor, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE = "UPDATE productos SET nombre=?, precio_compra=?, precio_venta=?, stock=?, stock_min=?, id_categoria=?, id_proveedor=?, activo=? WHERE id=?";
    private static final String DELETE_LOGICO = "UPDATE productos SET activo=0 WHERE id=?";
    private static final String SELECT_BY_ID = "SELECT p.*, c.nombre AS nombre_categoria, pr.razon_social AS nombre_proveedor FROM productos p LEFT JOIN categorias c ON p.id_categoria = c.id LEFT JOIN proveedores pr ON p.id_proveedor = pr.id WHERE p.id=? AND p.activo=1";
    private static final String SELECT_ALL = "SELECT p.*, c.nombre AS nombre_categoria, pr.razon_social AS nombre_proveedor FROM productos p LEFT JOIN categorias c ON p.id_categoria = c.id LEFT JOIN proveedores pr ON p.id_proveedor = pr.id WHERE p.activo=1 ORDER BY p.nombre";
    private static final String SELECT_BY_NOMBRE = "SELECT p.*, c.nombre AS nombre_categoria, pr.razon_social AS nombre_proveedor FROM productos p LEFT JOIN categorias c ON p.id_categoria = c.id LEFT JOIN proveedores pr ON p.id_proveedor = pr.id WHERE p.activo=1 AND p.nombre LIKE ? ORDER BY p.nombre";
    private static final String SELECT_STOCK_BAJO = "SELECT p.*, c.nombre AS nombre_categoria, pr.razon_social AS nombre_proveedor FROM productos p LEFT JOIN categorias c ON p.id_categoria = c.id LEFT JOIN proveedores pr ON p.id_proveedor = pr.id WHERE p.activo=1 AND p.stock <= p.stock_min ORDER BY p.stock ASC";
    private static final String SELECT_STOCK_CRITICO = "SELECT p.*, c.nombre AS nombre_categoria, pr.razon_social AS nombre_proveedor FROM productos p LEFT JOIN categorias c ON p.id_categoria = c.id LEFT JOIN proveedores pr ON p.id_proveedor = pr.id WHERE p.activo=1 AND (p.stock = 0 OR (p.stock_min > 0 AND p.stock < p.stock_min * 0.1)) ORDER BY p.stock ASC";
    private static final String ACTUALIZAR_STOCK = "UPDATE productos SET stock = stock + ? WHERE id=?";
    private static final String SELECT_MAS_VENDIDOS = "SELECT p.id, p.nombre, SUM(dv.cantidad) AS total_vendido, SUM(dv.subtotal) AS total_ingresos FROM detalle_venta dv JOIN productos p ON dv.id_producto = p.id JOIN ventas v ON dv.id_venta = v.id WHERE v.estado='completada' AND v.fecha BETWEEN ? AND ? GROUP BY p.id, p.nombre ORDER BY total_vendido DESC LIMIT 10";

    @Override
    public boolean crear(Producto producto) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, producto.getNombre());
            ps.setBigDecimal(2, producto.getPrecioCompra());
            ps.setBigDecimal(3, producto.getPrecioVenta());
            ps.setInt(4, producto.getStock());
            ps.setInt(5, producto.getStockMin());
            ps.setObject(6, producto.getIdCategoria());
            ps.setObject(7, producto.getIdProveedor());
            ps.setBoolean(8, producto.isActivo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, producto.getNombre());
            ps.setBigDecimal(2, producto.getPrecioCompra());
            ps.setBigDecimal(3, producto.getPrecioVenta());
            ps.setInt(4, producto.getStock());
            ps.setInt(5, producto.getStockMin());
            ps.setObject(6, producto.getIdCategoria());
            ps.setObject(7, producto.getIdProveedor());
            ps.setBoolean(8, producto.isActivo());
            ps.setInt(9, producto.getId());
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
    public Producto buscarPorId(Integer id) throws SQLException {
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearProducto(rs) : null;
            }
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    /**
     * Busca productos por nombre (búsqueda LIKE).
     *
     * @param nombre Texto a buscar
     * @return Lista de productos que coinciden
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Producto> buscarPorNombre(String nombre) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        if (nombre == null || nombre.trim().isEmpty()) {
            return lista;
        }
        String busqueda = nombre.trim().replaceAll("[%_]", "\\\\$0");
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_NOMBRE)) {
            ps.setString(1, "%" + busqueda + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Busca un producto por su código (ID).
     *
     * @param id ID del producto
     * @return Producto encontrado
     * @throws SQLException si ocurre un error de base de datos
     */
    public Producto buscarPorCodigo(int id) throws SQLException {
        return buscarPorId(id);
    }

    /**
     * Lista productos con stock bajo (stock <= stock_min).
     *
     * @return Lista de productos con stock bajo
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Producto> listarStockBajo() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_STOCK_BAJO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    /**
     * Lista productos con stock crítico.
     *
     * @return Lista de productos críticos
     * @throws SQLException si ocurre un error de base de datos
     */
    public List<Producto> listarStockCritico() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_STOCK_CRITICO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    /**
     * Actualiza el stock de un producto (suma o resta según la operación).
     * Puede recibir una conexión externa para participar en transacciones.
     *
     * @param idProducto ID del producto
     * @param cantidad   Cantidad a sumar (positiva o negativa)
     * @param conn       Conexión para transacción (puede ser null)
     * @throws SQLException si ocurre un error de base de datos
     */
    public void actualizarStock(int idProducto, int cantidad, Connection conn) throws SQLException {
        boolean cerrarConn = false;
        if (conn == null) {
            conn = ConexionDB.getInstancia().getConexion();
            cerrarConn = true;
        }
        try (PreparedStatement ps = conn.prepareStatement(ACTUALIZAR_STOCK)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            int afectados = ps.executeUpdate();
            if (afectados == 0) {
                throw new SQLException("No se encontró el producto ID: " + idProducto);
            }
        } finally {
            if (cerrarConn && conn != null) {
                conn.close();
            }
        }
    }

    /**
     * Obtiene los productos más vendidos en un período.
     *
     * @param fechaInicio Inicio del período
     * @param fechaFin    Fin del período
     * @return Lista de arreglos con [id, nombre, total_vendido, total_ingresos]
     * @throws SQLException si ocurre un error
     */
    public List<Object[]> obtenerProductosMasVendidos(Timestamp fechaInicio, Timestamp fechaFin) throws SQLException {
        List<Object[]> resultados = new ArrayList<>();
        try (Connection conn = ConexionDB.getInstancia().getConexion();
             PreparedStatement ps = conn.prepareStatement(SELECT_MAS_VENDIDOS)) {
            ps.setTimestamp(1, fechaInicio);
            ps.setTimestamp(2, fechaFin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("total_vendido"),
                            rs.getBigDecimal("total_ingresos")
                    });
                }
            }
        }
        return resultados;
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setStock(rs.getInt("stock"));
        p.setStockMin(rs.getInt("stock_min"));
        p.setIdCategoria(rs.getObject("id_categoria") != null ? rs.getInt("id_categoria") : null);
        p.setIdProveedor(rs.getObject("id_proveedor") != null ? rs.getInt("id_proveedor") : null);
        p.setActivo(rs.getBoolean("activo"));
        try {
            p.setNombreCategoria(rs.getString("nombre_categoria"));
            p.setNombreProveedor(rs.getString("nombre_proveedor"));
        } catch (SQLException ignored) {}
        return p;
    }
}
