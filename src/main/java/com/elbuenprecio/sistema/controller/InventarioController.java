package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.MovimientoInventarioDAO;
import com.elbuenprecio.sistema.dao.ProductoDAO;
import com.elbuenprecio.sistema.model.MovimientoInventario;
import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.model.TipoMovimiento;
import com.elbuenprecio.sistema.util.SesionActual;
import com.elbuenprecio.sistema.util.Validador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador para las operaciones de inventario:
 * entradas, salidas, mermas y alertas de stock.
 */
public class InventarioController {

    private static final Logger logger = LoggerFactory.getLogger(InventarioController.class);

    private final MovimientoInventarioDAO movimientoDAO;
    private final ProductoDAO productoDAO;

    public InventarioController(MovimientoInventarioDAO movimientoDAO, ProductoDAO productoDAO) {
        this.movimientoDAO = movimientoDAO;
        this.productoDAO = productoDAO;
    }

    public InventarioController() {
        this(new MovimientoInventarioDAO(), new ProductoDAO());
    }

    /**
     * Registra una entrada de stock.
     *
     * @param idProducto ID del producto
     * @param cantidad   Cantidad a ingresar
     * @param motivo     Motivo de la entrada
     * @param idUsuario  ID del usuario que registra
     * @throws SQLException           si ocurre un error
     * @throws IllegalArgumentException si los datos son inválidos
     */
    public void registrarEntradaStock(int idProducto, int cantidad, String motivo, int idUsuario) throws SQLException {
        Validador.esCantidadPositiva(cantidad);
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe especificar un motivo para la entrada");
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            throw new IllegalArgumentException("El producto no existe");
        }

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setIdProducto(idProducto);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipo(TipoMovimiento.ENTRADA);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo.trim());
        movimiento.setIdUsuario(idUsuario);

        movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Entrada de stock: producto={}, cantidad={}", idProducto, cantidad);
    }

    /**
     * Registra una salida de stock.
     *
     * @param idProducto ID del producto
     * @param cantidad   Cantidad a retirar
     * @param motivo     Motivo de la salida
     * @param idUsuario  ID del usuario que registra
     * @throws SQLException si ocurre un error
     */
    public void registrarSalidaStock(int idProducto, int cantidad, String motivo, int idUsuario) throws SQLException {
        Validador.esCantidadPositiva(cantidad);
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe especificar un motivo para la salida");
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            throw new IllegalArgumentException("El producto no existe");
        }
        if (cantidad > producto.getStock()) {
            throw new IllegalArgumentException(
                    "Stock insuficiente. Disponible: " + producto.getStock() + ", solicitado: " + cantidad);
        }

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setIdProducto(idProducto);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipo(TipoMovimiento.SALIDA);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo.trim());
        movimiento.setIdUsuario(idUsuario);

        movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Salida de stock: producto={}, cantidad={}", idProducto, cantidad);
    }

    /**
     * Registra una merma de stock.
     *
     * @param idProducto ID del producto
     * @param cantidad   Cantidad de merma
     * @param motivo     Motivo de la merma
     * @param idUsuario  ID del usuario que registra
     * @throws SQLException si ocurre un error
     */
    public void registrarMerma(int idProducto, int cantidad, String motivo, int idUsuario) throws SQLException {
        Validador.esCantidadPositiva(cantidad);
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe especificar el motivo de la merma");
        }

        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            throw new IllegalArgumentException("El producto no existe");
        }
        if (cantidad > producto.getStock()) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para registrar merma. Disponible: " + producto.getStock());
        }

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setIdProducto(idProducto);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipo(TipoMovimiento.MERMA);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo.trim());
        movimiento.setIdUsuario(idUsuario);

        movimientoDAO.registrarMovimiento(movimiento);
        logger.info("Merma registrada: producto={}, cantidad={}, motivo={}", idProducto, cantidad, motivo);
    }

    /**
     * Obtiene la lista de productos con stock bajo (<= stock_min).
     *
     * @return Lista de productos con stock bajo
     * @throws SQLException si ocurre un error
     */
    public List<Producto> obtenerProductosStockBajo() throws SQLException {
        return productoDAO.listarStockBajo();
    }

    /**
     * Obtiene la lista de productos críticos (stock muy bajo o cero).
     *
     * @return Lista de productos críticos
     * @throws SQLException si ocurre un error
     */
    public List<Producto> verificarAlertas() throws SQLException {
        return productoDAO.listarStockCritico();
    }

    /**
     * Lista todos los movimientos de inventario.
     */
    public List<MovimientoInventario> listarMovimientos() throws SQLException {
        return movimientoDAO.listarTodos();
    }

    /**
     * Lista movimientos por período.
     */
    public List<MovimientoInventario> listarMovimientosPorPeriodo(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return movimientoDAO.listarPorPeriodo(inicio, fin);
    }
}
