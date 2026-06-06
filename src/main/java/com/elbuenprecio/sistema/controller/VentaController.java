package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.*;
import com.elbuenprecio.sistema.model.*;
import com.elbuenprecio.sistema.util.SesionActual;
import com.elbuenprecio.sistema.util.Validador;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.font.PdfFontFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador para el registro de ventas y operaciones de caja.
 */
public class VentaController {

    private static final Logger logger = LoggerFactory.getLogger(VentaController.class);

    private final VentaDAO ventaDAO;
    private final ProductoDAO productoDAO;
    private final DetalleVentaDAO detalleVentaDAO;
    private final List<DetalleVenta> carrito;

    public VentaController() {
        this.ventaDAO = new VentaDAO();
        this.productoDAO = new ProductoDAO();
        this.detalleVentaDAO = new DetalleVentaDAO();
        this.carrito = new ArrayList<>();
    }

    /**
     * Agrega un producto al carrito de compras validando stock disponible.
     *
     * @param producto Producto a agregar
     * @param cantidad Cantidad solicitada
     * @throws IllegalArgumentException si el stock es insuficiente
     */
    public void agregarProductoACarrito(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser null");
        }
        Validador.esCantidadPositiva(cantidad);

        if (cantidad > producto.getStock()) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para '" + producto.getNombre() +
                    "'. Disponible: " + producto.getStock() + ", solicitado: " + cantidad);
        }

        for (DetalleVenta item : carrito) {
            if (item.getIdProducto().equals(producto.getId())) {
                int nuevaCantidad = item.getCantidad() + cantidad;
                if (nuevaCantidad > producto.getStock()) {
                    throw new IllegalArgumentException(
                            "Stock insuficiente. Ya hay " + item.getCantidad() +
                            " unidades en el carrito de " + producto.getNombre());
                }
                item.setCantidad(nuevaCantidad);
                item.setSubtotal(item.getPrecioUnitario().multiply(BigDecimal.valueOf(nuevaCantidad)));
                logger.debug("Producto actualizado en carrito: {} x{}", producto.getNombre(), nuevaCantidad);
                return;
            }
        }

        DetalleVenta detalle = new DetalleVenta();
        detalle.setIdProducto(producto.getId());
        detalle.setNombreProducto(producto.getNombre());
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(producto.getPrecioVenta());
        detalle.calcularSubtotal();
        carrito.add(detalle);
        logger.debug("Producto agregado al carrito: {} x{}", producto.getNombre(), cantidad);
    }

    /**
     * Elimina un producto del carrito.
     *
     * @param indice Índice del producto en el carrito
     */
    public void eliminarDelCarrito(int indice) {
        if (indice >= 0 && indice < carrito.size()) {
            DetalleVenta eliminado = carrito.remove(indice);
            logger.debug("Producto eliminado del carrito: {}", eliminado.getNombreProducto());
        }
    }

    /**
     * Calcula el total actual del carrito.
     *
     * @return BigDecimal con el total
     */
    public BigDecimal calcularTotalVenta() {
        return carrito.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Registra la venta completa en una transacción.
     *
     * @param metodoPago Método de pago
     * @param idCliente  ID del cliente (puede ser null)
     * @return ID de la venta registrada
     * @throws SQLException si ocurre un error en la transacción
     */
    public int registrarVenta(MetodoPago metodoPago, Integer idCliente) throws SQLException {
        if (carrito.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío. Agregue productos antes de registrar la venta.");
        }
        if (SesionActual.getIdUsuario() == null) {
            throw new SecurityException("No hay una sesión activa. Inicie sesión nuevamente.");
        }

        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setTotal(calcularTotalVenta());
        venta.setMetodoPago(metodoPago);
        venta.setIdCliente(idCliente);
        venta.setIdUsuario(SesionActual.getIdUsuario());
        venta.setEstado(EstadoVenta.COMPLETADA);

        List<DetalleVenta> detallesACopiar = new ArrayList<>(carrito);

        int idVenta = ventaDAO.registrarVentaCompleta(venta, detallesACopiar);
        carrito.clear();
        logger.info("Venta #{} registrada exitosamente", idVenta);
        return idVenta;
    }

    /**
     * Genera un comprobante simple de venta (PDF).
     *
     * @param venta Venta a comprobar
     */
    public String generarComprobante(int idVenta) {
        logger.info("Generando comprobante para venta #{}", idVenta);
        try {
            Venta venta = ventaDAO.buscarPorId(idVenta);
            if (venta == null) {
                throw new SQLException("No se encontro la venta #" + idVenta);
            }

            List<DetalleVenta> detalles = detalleVentaDAO.listarPorVenta(idVenta);
            venta.setListaDetalles(detalles);

            if (venta.getIdCliente() != null) {
                try {
                    Cliente cliente = new ClienteDAO().buscarPorId(venta.getIdCliente());
                    if (cliente != null) {
                        venta.setNombreCliente(cliente.getNombreCompleto());
                    }
                } catch (SQLException ignored) {}
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar Comprobante");
            fileChooser.setSelectedFile(new File("Comprobante_Venta_" + idVenta + ".pdf"));
            int result = fileChooser.showSaveDialog(null);
            if (result != JFileChooser.APPROVE_OPTION) {
                return null;
            }

            String ruta = fileChooser.getSelectedFile().getAbsolutePath();
            try (PdfWriter writer = new PdfWriter(ruta);
                 PdfDocument pdfDoc = new PdfDocument(writer);
                 Document document = new Document(pdfDoc)) {

                var font = PdfFontFactory.createFont("Helvetica");
                var boldFont = PdfFontFactory.createFont("Helvetica-Bold");

                document.add(new Paragraph("EL BUEN PRECIO")
                        .setFont(boldFont).setFontSize(18)
                        .setMarginBottom(2));
                document.add(new Paragraph("Sistema de Gestion de Ventas")
                        .setFont(font).setFontSize(9)
                        .setMarginBottom(10));

                document.add(new Paragraph("COMPROBANTE DE VENTA")
                        .setFont(boldFont).setFontSize(14)
                        .setMarginBottom(8));

                document.add(new Paragraph("Venta #: " + venta.getId()).setFont(font).setFontSize(10));
                document.add(new Paragraph("Fecha: " + venta.getFecha().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).setFont(font).setFontSize(10));
                document.add(new Paragraph("Metodo de Pago: " + venta.getMetodoPago().name())
                        .setFont(font).setFontSize(10));
                if (venta.getNombreCliente() != null && !venta.getNombreCliente().isEmpty()) {
                    document.add(new Paragraph("Cliente: " + venta.getNombreCliente())
                            .setFont(font).setFontSize(10));
                }

                document.add(new Paragraph(" ").setFont(font));

                Table pdfTable = new Table(UnitValue.createPercentArray(new float[]{4, 1, 2, 2}));
                pdfTable.setWidth(UnitValue.createPercentValue(100));

                pdfTable.addHeaderCell(new com.itextpdf.layout.element.Cell()
                        .add(new Paragraph("Producto").setFont(boldFont).setFontSize(9)));
                pdfTable.addHeaderCell(new com.itextpdf.layout.element.Cell()
                        .add(new Paragraph("Cant.").setFont(boldFont).setFontSize(9)));
                pdfTable.addHeaderCell(new com.itextpdf.layout.element.Cell()
                        .add(new Paragraph("P. Unit.").setFont(boldFont).setFontSize(9)));
                pdfTable.addHeaderCell(new com.itextpdf.layout.element.Cell()
                        .add(new Paragraph("Subtotal").setFont(boldFont).setFontSize(9)));

                BigDecimal subtotal = BigDecimal.ZERO;
                for (DetalleVenta det : venta.getListaDetalles()) {
                    pdfTable.addCell(new com.itextpdf.layout.element.Cell()
                            .add(new Paragraph(det.getNombreProducto()).setFont(font).setFontSize(9)));
                    pdfTable.addCell(new com.itextpdf.layout.element.Cell()
                            .add(new Paragraph(String.valueOf(det.getCantidad())).setFont(font).setFontSize(9)));
                    pdfTable.addCell(new com.itextpdf.layout.element.Cell()
                            .add(new Paragraph("S/ " + det.getPrecioUnitario()).setFont(font).setFontSize(9)));
                    pdfTable.addCell(new com.itextpdf.layout.element.Cell()
                            .add(new Paragraph("S/ " + det.getSubtotal()).setFont(font).setFontSize(9)));
                    subtotal = subtotal.add(det.getSubtotal());
                }

                document.add(pdfTable);
                document.add(new Paragraph(" ").setFont(font));

                document.add(new Paragraph("TOTAL: S/ " + venta.getTotal())
                        .setFont(boldFont).setFontSize(14));
                document.add(new Paragraph(" ").setFont(font));
                document.add(new Paragraph("Gracias por su compra")
                        .setFont(font).setFontSize(10)
                        .setMarginTop(20));
            }

            logger.info("Comprobante guardado en: {}", ruta);
            return ruta;
        } catch (Exception e) {
            logger.error("Error al generar comprobante: {}", e.getMessage());
            JOptionPane.showMessageDialog(null, "Error al generar comprobante: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    /**
     * Obtiene el resumen de cierre de caja para un usuario en una fecha.
     *
     * @param idUsuario ID del usuario
     * @param fecha     Fecha del cierre
     * @return Mapa con totales por método de pago
     * @throws SQLException si ocurre un error
     */
    public List<Object[]> cerrarCajaDelDia(int idUsuario, LocalDate fecha) throws SQLException {
        return ventaDAO.obtenerTotalesPorMetodoPago(fecha.atStartOfDay());
    }

    public List<Venta> obtenerVentasDelDia(LocalDate fecha) throws SQLException {
        return ventaDAO.listarPorFecha(fecha.atStartOfDay(), fecha.atTime(java.time.LocalTime.MAX));
    }

    /**
     * Busca productos por nombre o código.
     *
     * @param criterio Texto de búsqueda
     * @return Lista de productos encontrados
     * @throws SQLException si ocurre un error
     */
    public List<Producto> buscarProductos(String criterio) throws SQLException {
        if (criterio == null || criterio.trim().isEmpty()) {
            return productoDAO.listarTodos();
        }
        try {
            int id = Integer.parseInt(criterio.trim());
            Producto p = productoDAO.buscarPorCodigo(id);
            List<Producto> lista = new ArrayList<>();
            if (p != null) lista.add(p);
            return lista;
        } catch (NumberFormatException e) {
            return productoDAO.buscarPorNombre(criterio.trim());
        }
    }

    public List<DetalleVenta> getCarrito() { return new ArrayList<>(carrito); }
    public void limpiarCarrito() { carrito.clear(); }

    /**
     * Obtiene las últimas ventas registradas.
     */
    public List<Venta> obtenerUltimasVentas(int limite) throws SQLException {
        return ventaDAO.listarUltimas(limite);
    }

    /**
     * Anula una venta y restaura el stock.
     *
     * @param idVenta ID de la venta a anular
     * @return true si se anuló correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean anularVenta(int idVenta) throws SQLException {
        return ventaDAO.anularVenta(idVenta);
    }
}
