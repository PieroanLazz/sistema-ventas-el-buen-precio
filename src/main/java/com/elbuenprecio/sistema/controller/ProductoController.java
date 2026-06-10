package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.CategoriaDAO;
import com.elbuenprecio.sistema.dao.ProductoDAO;
import com.elbuenprecio.sistema.dao.ProveedorDAO;
import com.elbuenprecio.sistema.model.Categoria;
import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.util.Validador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador para la gestión de productos (CRUD y búsquedas).
 */
public class ProductoController {

    private static final Logger logger = LoggerFactory.getLogger(ProductoController.class);

    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;
    private final ProveedorDAO proveedorDAO;

    public ProductoController(ProductoDAO productoDAO, CategoriaDAO categoriaDAO, ProveedorDAO proveedorDAO) {
        this.productoDAO = productoDAO;
        this.categoriaDAO = categoriaDAO;
        this.proveedorDAO = proveedorDAO;
    }

    public ProductoController() {
        this(new ProductoDAO(), new CategoriaDAO(), new ProveedorDAO());
    }

    /**
     * Crea un nuevo producto con validaciones de negocio.
     *
     * @param producto Producto a crear
     * @throws SQLException           si ocurre un error de base de datos
     * @throws IllegalArgumentException si las validaciones fallan
     */
    public void crearProducto(Producto producto) throws SQLException {
        validarProducto(producto);

        if (producto.getPrecioVenta().compareTo(producto.getPrecioCompra()) < 0) {
            throw new IllegalArgumentException("El precio de venta no puede ser menor al precio de compra");
        }

        productoDAO.crear(producto);
        logger.info("Producto creado: {}", producto.getNombre());
    }

    /**
     * Actualiza un producto existente con validaciones.
     *
     * @param producto Producto con datos actualizados
     * @throws SQLException si ocurre un error
     */
    public void actualizarProducto(Producto producto) throws SQLException {
        validarProducto(producto);

        if (producto.getId() == null) {
            throw new IllegalArgumentException("El ID del producto es requerido");
        }

        Producto existente = productoDAO.buscarPorId(producto.getId());
        if (existente == null) {
            throw new IllegalArgumentException("El producto no existe");
        }

        if (producto.getPrecioVenta().compareTo(producto.getPrecioCompra()) < 0) {
            throw new IllegalArgumentException("El precio de venta no puede ser menor al precio de compra");
        }

        productoDAO.actualizar(producto);
        logger.info("Producto actualizado: {}", producto.getNombre());
    }

    /**
     * Desactiva un producto (eliminación lógica).
     *
     * @param idProducto ID del producto a desactivar
     * @throws SQLException si ocurre un error
     */
    public void desactivarProducto(int idProducto) throws SQLException {
        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null) {
            throw new IllegalArgumentException("El producto no existe");
        }
        productoDAO.eliminarLogico(idProducto);
        logger.info("Producto desactivado: {}", producto.getNombre());
    }

    /**
     * Busca un producto por su ID.
     */
    public Producto buscarPorId(int id) throws SQLException {
        return productoDAO.buscarPorId(id);
    }

    /**
     * Busca productos por criterio (nombre o código).
     *
     * @param criterio Texto a buscar
     * @return Lista de productos
     * @throws SQLException si ocurre un error
     */
    public List<Producto> buscarProductos(String criterio) throws SQLException {
        if (criterio == null || criterio.trim().isEmpty()) {
            return productoDAO.listarTodos();
        }
        try {
            int id = Integer.parseInt(criterio.trim());
            Producto p = productoDAO.buscarPorCodigo(id);
            return p != null ? List.of(p) : List.of();
        } catch (NumberFormatException e) {
            return productoDAO.buscarPorNombre(criterio.trim());
        }
    }

    /**
     * Lista todos los productos activos.
     */
    public List<Producto> listarTodos() throws SQLException {
        return productoDAO.listarTodos();
    }

    /**
     * Lista todas las categorías activas.
     */
    public List<Categoria> listarCategorias() throws SQLException {
        return categoriaDAO.listarTodos();
    }

    /**
     * Lista todos los proveedores activos.
     */
    public List<Proveedor> listarProveedores() throws SQLException {
        return proveedorDAO.listarTodos();
    }

    private void validarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser null");
        }
        Validador.esCampoVacio(producto.getNombre());
        Validador.esDecimalPositivo(producto.getPrecioCompra());
        Validador.esDecimalPositivo(producto.getPrecioVenta());

        if (producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        if (producto.getStockMin() < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        if (producto.getIdCategoria() == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría");
        }
    }
}
