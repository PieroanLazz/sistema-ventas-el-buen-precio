package com.elbuenprecio.sistema.dao;

import com.elbuenprecio.sistema.model.Categoria;
import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.model.Proveedor;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ProductoDAO.
 * Requiere base de datos MySQL configurada con datos de prueba.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductoDAOTest {

    private static ProductoDAO productoDAO;
    private static int productoId;

    @BeforeAll
    static void setup() {
        productoDAO = new ProductoDAO();
    }

    @Test
    @Order(1)
    public void testCrearProducto() throws SQLException {
        Producto p = new Producto();
        p.setNombre("Producto Test Unitario");
        p.setPrecioCompra(new BigDecimal("5.00"));
        p.setPrecioVenta(new BigDecimal("8.50"));
        p.setStock(100);
        p.setStockMin(10);
        p.setIdCategoria(1);
        p.setIdProveedor(1);

        boolean creado = productoDAO.crear(p);
        assertTrue(creado, "El producto debe crearse exitosamente");

        List<Producto> productos = productoDAO.buscarPorNombre("Producto Test Unitario");
        assertFalse(productos.isEmpty(), "Debe encontrar el producto creado");
        productoId = productos.get(0).getId();
    }

    @Test
    @Order(2)
    public void testBuscarPorId() throws SQLException {
        assertTrue(productoId > 0, "Debe haber un ID de producto válido");
        Producto p = productoDAO.buscarPorId(productoId);
        assertNotNull(p, "Debe encontrar el producto por ID");
        assertEquals("Producto Test Unitario", p.getNombre());
        assertEquals(0, new BigDecimal("5.00").compareTo(p.getPrecioCompra()));
    }

    @Test
    @Order(3)
    public void testListarStockBajo() throws SQLException {
        List<Producto> stockBajo = productoDAO.listarStockBajo();
        assertNotNull(stockBajo, "La lista no debe ser nula");
    }

    @Test
    @Order(4)
    public void testEliminacionLogica() throws SQLException {
        boolean eliminado = productoDAO.eliminarLogico(productoId);
        assertTrue(eliminado, "Debe eliminar lógicamente el producto");

        Producto p = productoDAO.buscarPorId(productoId);
        assertNull(p, "El producto eliminado no debe aparecer en búsqueda de activos");
    }
}
