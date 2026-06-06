package com.elbuenprecio.sistema.util;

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
}
