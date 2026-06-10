package com.elbuenprecio.sistema.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.FileOutputStream;
import java.math.BigDecimal;

/**
 * Clase utilitaria para exportar tablas Swing a Excel (.xlsx) usando Apache POI.
 * Implementa el patrón Factory para la creación de reportes Excel.
 */
public class ExportadorExcel {

    private static final Logger logger = LoggerFactory.getLogger(ExportadorExcel.class);

    /**
     * Exporta el contenido de un JTable a un archivo Excel (.xlsx) con formato profesional.
     *
     * @param tabla       JTable con los datos a exportar
     * @param titulo      Título del reporte (nombre de la hoja)
     * @param rutaArchivo Ruta completa donde guardar el archivo Excel
     * @throws Exception si ocurre un error durante la generación del archivo
     */
    public static void exportarTablaAExcel(JTable tabla, String titulo, String rutaArchivo) throws Exception {
        logger.info("Exportando Excel: {} -> {}", titulo, rutaArchivo);

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(rutaArchivo)) {

            Sheet sheet = workbook.createSheet(titulo.length() > 31 ? titulo.substring(0, 31) : titulo);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setAlignment(HorizontalAlignment.CENTER);

            TableModel model = tabla.getModel();
            int numCols = model.getColumnCount();
            int numRows = model.getRowCount();

            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < numCols; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(model.getColumnName(col));
                cell.setCellStyle(headerStyle);
            }

            for (int row = 0; row < numRows; row++) {
                Row excelRow = sheet.createRow(row + 1);
                for (int col = 0; col < numCols; col++) {
                    Object value = model.getValueAt(row, col);
                    Cell cell = excelRow.createCell(col);
                    if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else {
                        cell.setCellValue(value != null ? value.toString() : "");
                    }
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int col = 0; col < numCols; col++) {
                sheet.autoSizeColumn(col);
            }

            workbook.write(fos);
            logger.info("Excel generado exitosamente: {}", rutaArchivo);
        } catch (Exception e) {
            logger.error("Error al generar Excel: {}", e.getMessage());
            throw new Exception("Error al generar el archivo Excel: " + e.getMessage(), e);
        }
    }

    public static void generarCierreCajaExcel(String fechaStr, String nombreCajero,
                                               TableModel modelResumen, TableModel modelDetalle,
                                               BigDecimal granTotal, String rutaArchivo) throws Exception {
        logger.info("Generando cierre de caja Excel -> {}", rutaArchivo);
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(rutaArchivo)) {

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle boldStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            boldFont.setFontHeightInPoints((short) 12);
            boldStyle.setFont(boldFont);

            Sheet sheet1 = workbook.createSheet("Resumen");
            int rowNum = 0;
            Row titleRow = sheet1.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Cierre de Caja - " + fechaStr);
            titleRow.getCell(0).setCellStyle(boldStyle);
            rowNum++;
            Row infoRow = sheet1.createRow(rowNum++);
            infoRow.createCell(0).setCellValue("Cajero:");
            infoRow.createCell(1).setCellValue(nombreCajero);
            rowNum++;

            Row resHeaderRow = sheet1.createRow(rowNum++);
            String[] resCols = {"Metodo de Pago", "Total"};
            for (int c = 0; c < resCols.length; c++) {
                Cell cell = resHeaderRow.createCell(c);
                cell.setCellValue(resCols[c]);
                cell.setCellStyle(headerStyle);
            }
            for (int i = 0; i < modelResumen.getRowCount(); i++) {
                Row row = sheet1.createRow(rowNum++);
                row.createCell(0).setCellValue(modelResumen.getValueAt(i, 0).toString());
                row.createCell(1).setCellValue(modelResumen.getValueAt(i, 1).toString());
                row.getCell(0).setCellStyle(dataStyle);
                row.getCell(1).setCellStyle(dataStyle);
            }
            rowNum++;
            Row totalRow = sheet1.createRow(rowNum++);
            totalRow.createCell(0).setCellValue("GRAN TOTAL:");
            totalRow.createCell(1).setCellValue("S/ " + granTotal);
            totalRow.getCell(0).setCellStyle(boldStyle);
            totalRow.getCell(1).setCellStyle(boldStyle);

            for (int c = 0; c < 2; c++) {
                sheet1.autoSizeColumn(c);
            }

            Sheet sheet2 = workbook.createSheet("Detalle Ventas");
            rowNum = 0;
            Row detHeaderRow = sheet2.createRow(rowNum++);
            String[] detCols = {"ID", "Hora", "Total", "Metodo Pago", "Cliente", "Estado"};
            for (int c = 0; c < detCols.length; c++) {
                Cell cell = detHeaderRow.createCell(c);
                cell.setCellValue(detCols[c]);
                cell.setCellStyle(headerStyle);
            }
            for (int i = 0; i < modelDetalle.getRowCount(); i++) {
                Row row = sheet2.createRow(rowNum++);
                for (int c = 0; c < modelDetalle.getColumnCount(); c++) {
                    Object val = modelDetalle.getValueAt(i, c);
                    row.createCell(c).setCellValue(val != null ? val.toString() : "");
                    row.getCell(c).setCellStyle(dataStyle);
                }
            }
            for (int c = 0; c < detCols.length; c++) {
                sheet2.autoSizeColumn(c);
            }

            workbook.write(fos);
            logger.info("Cierre de caja Excel generado exitosamente: {}", rutaArchivo);
        } catch (Exception e) {
            logger.error("Error al generar cierre de caja Excel: {}", e.getMessage());
            throw new Exception("Error al generar el archivo Excel: " + e.getMessage(), e);
        }
    }
}
