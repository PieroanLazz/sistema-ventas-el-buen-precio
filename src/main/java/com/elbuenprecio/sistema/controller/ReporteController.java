package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.*;
import com.elbuenprecio.sistema.model.*;
import com.elbuenprecio.sistema.util.ExportadorExcel;
import com.elbuenprecio.sistema.util.ExportadorPDF;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador para la generación de reportes y estadísticas.
 */
public class ReporteController {

    private static final Logger logger = LoggerFactory.getLogger(ReporteController.class);

    private final VentaDAO ventaDAO;
    private final ProductoDAO productoDAO;
    private final MovimientoInventarioDAO movimientoDAO;

    public ReporteController(VentaDAO ventaDAO, ProductoDAO productoDAO, MovimientoInventarioDAO movimientoDAO) {
        this.ventaDAO = ventaDAO;
        this.productoDAO = productoDAO;
        this.movimientoDAO = movimientoDAO;
    }

    public ReporteController() {
        this(new VentaDAO(), new ProductoDAO(), new MovimientoInventarioDAO());
    }

    /**
     * Genera reporte de ventas por período.
     *
     * @return Lista de ventas
     */
    public List<Venta> generarReporteVentas(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return ventaDAO.listarPorFecha(inicio, fin);
    }

    /**
     * Genera reporte de productos más vendidos en un período.
     *
     * @return Lista de arreglos [id, nombre, total_vendido, total_ingresos]
     */
    public List<Object[]> generarReporteProductosMasVendidos(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        if (inicio != null && fin != null && inicio.isAfter(fin)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return productoDAO.obtenerProductosMasVendidos(
                java.sql.Timestamp.valueOf(inicio),
                java.sql.Timestamp.valueOf(fin));
    }

    /**
     * Genera reporte de movimientos de inventario por período.
     */
    public List<MovimientoInventario> generarReporteMovimientos(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        return movimientoDAO.listarPorPeriodo(inicio, fin);
    }

    /**
     * Exporta el reporte actual a PDF.
     */
    public void exportarReporteActualAPdf(JTable tabla, String titulo, String ruta) throws Exception {
        ExportadorPDF.exportarTablaAPdf(tabla, titulo, ruta);
    }

    public void exportarReporteActualAPdf(JTable tabla, String titulo, String ruta, String[] resumen) throws Exception {
        ExportadorPDF.exportarTablaAPdf(tabla, titulo, ruta, resumen);
    }

    /**
     * Exporta el reporte actual a Excel.
     */
    public void exportarReporteActualAExcel(JTable tabla, String titulo, String ruta) throws Exception {
        ExportadorExcel.exportarTablaAExcel(tabla, titulo, ruta);
    }
}
