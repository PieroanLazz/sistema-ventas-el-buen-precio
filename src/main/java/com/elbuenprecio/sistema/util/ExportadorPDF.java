package com.elbuenprecio.sistema.util;

import com.elbuenprecio.sistema.model.DetalleVenta;
import com.elbuenprecio.sistema.model.Venta;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase utilitaria para exportar tablas Swing a PDF usando iText 7.
 * Implementa el patrón Factory para la creación de reportes PDF.
 */
public class ExportadorPDF {

    private static final Logger logger = LoggerFactory.getLogger(ExportadorPDF.class);

    /**
     * Exporta el contenido de un JTable a un archivo PDF con formato profesional.
     *
     * @param tabla      JTable con los datos a exportar
     * @param titulo     Título del reporte
     * @param rutaArchivo Ruta completa donde guardar el archivo PDF
     * @throws Exception si ocurre un error durante la generación del PDF
     */
    public static void exportarTablaAPdf(JTable tabla, String titulo, String rutaArchivo) throws Exception {
        exportarTablaAPdf(tabla, titulo, rutaArchivo, null);
    }

    public static void exportarTablaAPdf(JTable tabla, String titulo, String rutaArchivo, String[] resumen) throws Exception {
        logger.info("Exportando PDF: {} -> {}", titulo, rutaArchivo);
        try (FileOutputStream fos = new FileOutputStream(rutaArchivo);
             PdfWriter writer = new PdfWriter(fos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {
            PdfFont font = PdfFontFactory.createFont("Helvetica");
            PdfFont boldFont = PdfFontFactory.createFont("Helvetica-Bold");

            document.add(new Paragraph("EL BUEN PRECIO")
                    .setFont(boldFont).setFontSize(18).setMarginBottom(2));
            document.add(new Paragraph(titulo)
                    .setFont(boldFont).setFontSize(14).setMarginBottom(8));
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            document.add(new Paragraph("Generado: " + fecha)
                    .setFont(font).setFontSize(10).setMarginBottom(20));

            TableModel model = tabla.getModel();
            int numCols = model.getColumnCount();
            int numRows = model.getRowCount();

            Table pdfTable = new Table(UnitValue.createPercentArray(numCols));
            pdfTable.setWidth(UnitValue.createPercentValue(100));

            for (int col = 0; col < numCols; col++) {
                Cell cell = new Cell().add(new Paragraph(model.getColumnName(col))
                        .setFont(boldFont).setFontSize(9));
                pdfTable.addHeaderCell(cell);
            }

            for (int row = 0; row < numRows; row++) {
                for (int col = 0; col < numCols; col++) {
                    Object value = model.getValueAt(row, col);
                    Cell cell = new Cell().add(new Paragraph(value != null ? value.toString() : "")
                            .setFont(font).setFontSize(8));
                    pdfTable.addCell(cell);
                }
            }

            if (resumen != null && resumen.length > 0) {
                document.add(pdfTable);
                document.add(new Paragraph(" ").setFont(font));
                for (String linea : resumen) {
                    if (linea != null && !linea.isEmpty()) {
                        boolean isBold = linea.toLowerCase().contains("total") || linea.toLowerCase().contains("gran");
                        document.add(new Paragraph(linea)
                                .setFont(isBold ? boldFont : font)
                                .setFontSize(isBold ? 12 : 10));
                    }
                }
            } else {
                document.add(pdfTable);
            }

        logger.info("PDF generado exitosamente: {}", rutaArchivo);
        } catch (Exception e) {
        logger.error("Error al generar PDF: {}", e.getMessage());
        throw new Exception("Error al generar el PDF: " + e.getMessage(), e);
    }
    }

    public static void generarComprobanteVenta(Venta venta, String rutaArchivo) throws Exception {
        logger.info("Generando comprobante PDF para venta #{} -> {}", venta.getId(), rutaArchivo);
        try (FileOutputStream fos = new FileOutputStream(rutaArchivo);
             PdfWriter writer = new PdfWriter(fos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {

            PdfFont font = PdfFontFactory.createFont("Helvetica");
            PdfFont boldFont = PdfFontFactory.createFont("Helvetica-Bold");

            document.add(new Paragraph("EL BUEN PRECIO")
                    .setFont(boldFont).setFontSize(18).setMarginBottom(2));
            document.add(new Paragraph("Sistema de Gestion de Ventas")
                    .setFont(font).setFontSize(9).setMarginBottom(10));

            document.add(new Paragraph("COMPROBANTE DE VENTA")
                    .setFont(boldFont).setFontSize(14).setMarginBottom(8));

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

            pdfTable.addHeaderCell(new Cell().add(new Paragraph("Producto").setFont(boldFont).setFontSize(9)));
            pdfTable.addHeaderCell(new Cell().add(new Paragraph("Cant.").setFont(boldFont).setFontSize(9)));
            pdfTable.addHeaderCell(new Cell().add(new Paragraph("P. Unit.").setFont(boldFont).setFontSize(9)));
            pdfTable.addHeaderCell(new Cell().add(new Paragraph("Subtotal").setFont(boldFont).setFontSize(9)));

            for (DetalleVenta det : venta.getListaDetalles()) {
                pdfTable.addCell(new Cell().add(new Paragraph(det.getNombreProducto()).setFont(font).setFontSize(9)));
                pdfTable.addCell(new Cell().add(new Paragraph(String.valueOf(det.getCantidad())).setFont(font).setFontSize(9)));
                pdfTable.addCell(new Cell().add(new Paragraph("S/ " + det.getPrecioUnitario()).setFont(font).setFontSize(9)));
                pdfTable.addCell(new Cell().add(new Paragraph("S/ " + det.getSubtotal()).setFont(font).setFontSize(9)));
            }

            document.add(pdfTable);
            document.add(new Paragraph(" ").setFont(font));

            document.add(new Paragraph("TOTAL: S/ " + venta.getTotal())
                    .setFont(boldFont).setFontSize(14));
            document.add(new Paragraph(" ").setFont(font));
            document.add(new Paragraph("Gracias por su compra")
                    .setFont(font).setFontSize(10).setMarginTop(20));

            logger.info("Comprobante PDF generado exitosamente: {}", rutaArchivo);
        }
    }

    public static void generarCierreCajaPdf(String fechaStr, String nombreCajero,
                                             javax.swing.table.TableModel modelResumen,
                                             javax.swing.table.TableModel modelDetalle,
                                             BigDecimal efectivo, BigDecimal tarjeta,
                                             BigDecimal transferencia, BigDecimal granTotal,
                                             String rutaArchivo) throws Exception {
        logger.info("Generando cierre de caja PDF -> {}", rutaArchivo);
        try (FileOutputStream fos = new FileOutputStream(rutaArchivo);
             PdfWriter writer = new PdfWriter(fos);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {

            PdfFont font = PdfFontFactory.createFont("Helvetica");
            PdfFont boldFont = PdfFontFactory.createFont("Helvetica-Bold");

            document.add(new Paragraph("EL BUEN PRECIO")
                    .setFont(boldFont).setFontSize(18).setMarginBottom(2));
            document.add(new Paragraph("CIERRE DE CAJA")
                    .setFont(boldFont).setFontSize(14).setMarginBottom(8));

            document.add(new Paragraph("Fecha: " + fechaStr).setFont(font).setFontSize(10));
            document.add(new Paragraph("Cajero: " + nombreCajero).setFont(font).setFontSize(10));
            document.add(new Paragraph(" ").setFont(font));

            document.add(new Paragraph("RESUMEN POR METODO DE PAGO")
                    .setFont(boldFont).setFontSize(11).setMarginBottom(4));

            Table tablaResumenPDF = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
            tablaResumenPDF.setWidth(UnitValue.createPercentValue(100));
            tablaResumenPDF.addHeaderCell(new Cell().add(new Paragraph("Metodo de Pago").setFont(boldFont).setFontSize(9)));
            tablaResumenPDF.addHeaderCell(new Cell().add(new Paragraph("Total").setFont(boldFont).setFontSize(9)));

            for (int i = 0; i < modelResumen.getRowCount(); i++) {
                tablaResumenPDF.addCell(new Cell().add(new Paragraph(
                        modelResumen.getValueAt(i, 0).toString()).setFont(font).setFontSize(9)));
                tablaResumenPDF.addCell(new Cell().add(new Paragraph(
                        modelResumen.getValueAt(i, 1).toString()).setFont(font).setFontSize(9)));
            }

            document.add(tablaResumenPDF);
            document.add(new Paragraph(" ").setFont(font));

            document.add(new Paragraph("Efectivo: S/ " + efectivo).setFont(font).setFontSize(10));
            document.add(new Paragraph("Tarjeta: S/ " + tarjeta).setFont(font).setFontSize(10));
            document.add(new Paragraph("Transferencia: S/ " + transferencia).setFont(font).setFontSize(10));
            document.add(new Paragraph("GRAN TOTAL: S/ " + granTotal)
                    .setFont(boldFont).setFontSize(14).setMarginBottom(10));

            document.add(new Paragraph(" ").setFont(font));
            document.add(new Paragraph("DETALLE DE VENTAS DEL DIA")
                    .setFont(boldFont).setFontSize(11).setMarginBottom(4));
            document.add(new Paragraph("Total transacciones: " + modelDetalle.getRowCount())
                    .setFont(font).setFontSize(9).setMarginBottom(6));

            Table tablaDetallePDF = new Table(UnitValue.createPercentArray(new float[]{1, 1, 2, 2, 3, 2}));
            tablaDetallePDF.setWidth(UnitValue.createPercentValue(100));
            tablaDetallePDF.addHeaderCell(new Cell().add(new Paragraph("ID").setFont(boldFont).setFontSize(8)));
            tablaDetallePDF.addHeaderCell(new Cell().add(new Paragraph("Hora").setFont(boldFont).setFontSize(8)));
            tablaDetallePDF.addHeaderCell(new Cell().add(new Paragraph("Total").setFont(boldFont).setFontSize(8)));
            tablaDetallePDF.addHeaderCell(new Cell().add(new Paragraph("Metodo").setFont(boldFont).setFontSize(8)));
            tablaDetallePDF.addHeaderCell(new Cell().add(new Paragraph("Cliente").setFont(boldFont).setFontSize(8)));
            tablaDetallePDF.addHeaderCell(new Cell().add(new Paragraph("Estado").setFont(boldFont).setFontSize(8)));

            for (int i = 0; i < modelDetalle.getRowCount(); i++) {
                for (int c = 0; c < modelDetalle.getColumnCount(); c++) {
                    Object val = modelDetalle.getValueAt(i, c);
                    tablaDetallePDF.addCell(new Cell().add(
                            new Paragraph(val != null ? val.toString() : "").setFont(font).setFontSize(8)));
                }
            }

            document.add(tablaDetallePDF);
            logger.info("Cierre de caja PDF generado exitosamente: {}", rutaArchivo);
        }
    }
}
