package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ReporteController;
import com.elbuenprecio.sistema.model.MovimientoInventario;
import com.elbuenprecio.sistema.model.Venta;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReporteView extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(ReporteView.class);

    private final ReporteController reporteController;

    private JComboBox<String> cmbTipoReporte;
    private JSpinner spnFechaInicio;
    private JSpinner spnFechaFin;
    private JTable tablaResultados;
    private DefaultTableModel modelResultados;
    private JLabel lblKpiTotal;
    private JLabel lblKpiCantidad;
    private JLabel lblKpiTop;

    public ReporteView(ReporteController reporteController) {
        this.reporteController = reporteController;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = Estilo.crearTituloPagina("Reportes y Estadisticas");
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelConfig = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelConfig.setBackground(Estilo.BLANCO);
        panelConfig.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        cmbTipoReporte = new JComboBox<>(new String[]{
            "Ventas por Periodo", "Productos Mas Vendidos", "Movimientos de Inventario"
        });
        cmbTipoReporte.setFont(Estilo.FUENTE_CUERPO);

        SpinnerDateModel modelInicio = new SpinnerDateModel();
        spnFechaInicio = new JSpinner(modelInicio);
        spnFechaInicio.setEditor(new JSpinner.DateEditor(spnFechaInicio, "dd/MM/yyyy"));
        spnFechaInicio.setFont(Estilo.FUENTE_CUERPO);
        spnFechaInicio.setValue(java.util.Date.from(LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));

        SpinnerDateModel modelFin = new SpinnerDateModel();
        spnFechaFin = new JSpinner(modelFin);
        spnFechaFin.setEditor(new JSpinner.DateEditor(spnFechaFin, "dd/MM/yyyy"));
        spnFechaFin.setFont(Estilo.FUENTE_CUERPO);
        spnFechaFin.setValue(java.util.Date.from(LocalDate.now().atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()));

        JButton btnGenerar = Estilo.crearBotonPrimario("Generar Reporte");

        panelConfig.add(new JLabel("Tipo:"));
        panelConfig.add(cmbTipoReporte);
        panelConfig.add(new JLabel("Desde:"));
        panelConfig.add(spnFechaInicio);
        panelConfig.add(new JLabel("Hasta:"));
        panelConfig.add(spnFechaFin);
        panelConfig.add(btnGenerar);

        add(panelConfig, BorderLayout.NORTH);

        JPanel panelKPI = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 8));
        panelKPI.setBackground(Estilo.BLANCO);
        panelKPI.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        lblKpiTotal = new JLabel("Total: S/ 0.00");
        lblKpiTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblKpiTotal.setForeground(Estilo.PRIMARIO);
        lblKpiCantidad = new JLabel("Transacciones: 0");
        lblKpiCantidad.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblKpiCantidad.setForeground(Estilo.EXITO);
        lblKpiTop = new JLabel("Top: -");
        lblKpiTop.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblKpiTop.setForeground(Estilo.NARANJA);

        panelKPI.add(lblKpiTotal);
        panelKPI.add(Box.createHorizontalStrut(16));
        panelKPI.add(lblKpiCantidad);
        panelKPI.add(Box.createHorizontalStrut(16));
        panelKPI.add(lblKpiTop);

        add(panelKPI, BorderLayout.CENTER);

        modelResultados = new DefaultTableModel(0, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaResultados = new JTable(modelResultados);
        Estilo.estilizarTabla(tablaResultados);
        JScrollPane scroll = Estilo.crearScrollPanel(tablaResultados);

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.setBackground(Estilo.FONDO);
        panelCentro.add(panelKPI, BorderLayout.NORTH);
        panelCentro.add(scroll, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        JPanel panelExportar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        panelExportar.setBackground(Estilo.FONDO);

        JButton btnPDF = Estilo.crearBotonNaranja("Exportar a PDF");
        JButton btnExcel = Estilo.crearBotonExito("Exportar a Excel");

        panelExportar.add(btnPDF);
        panelExportar.add(btnExcel);
        add(panelExportar, BorderLayout.SOUTH);

        btnGenerar.addActionListener(e -> generarReporte());
        btnPDF.addActionListener(e -> exportarPDF());
        btnExcel.addActionListener(e -> exportarExcel());
    }

    private void generarReporte() {
        String tipo = (String) cmbTipoReporte.getSelectedItem();
        LocalDate fechaInicio = ((java.util.Date) spnFechaInicio.getValue()).toInstant()
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate fechaFin = ((java.util.Date) spnFechaFin.getValue()).toInstant()
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        if (fechaFin.isBefore(fechaInicio)) {
            JOptionPane.showMessageDialog(this, "La fecha final no puede ser anterior a la fecha inicial", "Error de validacion", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(LocalTime.MAX);

        try {
            switch (tipo) {
                case "Ventas por Periodo" -> generarReporteVentas(inicio, fin);
                case "Productos Mas Vendidos" -> generarReporteProductos(inicio, fin);
                case "Movimientos de Inventario" -> generarReporteMovimientos(inicio, fin);
            }
        } catch (SQLException e) {
            logger.error("Error al generar reporte: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al generar reporte", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarReporteVentas(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        List<Venta> ventas = reporteController.generarReporteVentas(inicio, fin);
        modelResultados.setColumnIdentifiers(new String[]{"ID", "Fecha", "Total", "Metodo Pago", "Cliente", "Estado"});
        modelResultados.setRowCount(0);

        BigDecimal totalGeneral = BigDecimal.ZERO;
        for (Venta v : ventas) {
            String clienteStr = (v.getNombreCliente() != null && !v.getNombreCliente().isEmpty())
                    ? v.getNombreCliente() : "General";
            modelResultados.addRow(new Object[]{
                v.getId(),
                v.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                "S/ " + v.getTotal(),
                v.getMetodoPago().name(),
                clienteStr,
                v.getEstado().name()
            });
            totalGeneral = totalGeneral.add(v.getTotal());
        }

        lblKpiTotal.setText("Total: S/ " + totalGeneral);
        lblKpiCantidad.setText("Transacciones: " + ventas.size());
        lblKpiTop.setText("Periodo: " + inicio.toLocalDate() + " - " + fin.toLocalDate());
    }

    private void generarReporteProductos(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        List<Object[]> productos = reporteController.generarReporteProductosMasVendidos(inicio, fin);
        modelResultados.setColumnIdentifiers(new String[]{"ID", "Producto", "Total Vendido", "Ingresos Generados"});
        modelResultados.setRowCount(0);

        BigDecimal totalIngresos = BigDecimal.ZERO;
        int totalUnidades = 0;
        for (Object[] p : productos) {
            modelResultados.addRow(new Object[]{
                p[0], p[1], p[2] + " unidades", "S/ " + p[3]
            });
            totalIngresos = totalIngresos.add((BigDecimal) p[3]);
            totalUnidades += (int) p[2];
        }

        lblKpiTotal.setText("Ingresos: S/ " + totalIngresos);
        lblKpiCantidad.setText("Unidades: " + totalUnidades);
        lblKpiTop.setText(productos.isEmpty() ? "Top: -" : "Top: " + productos.get(0)[1]);
    }

    private void generarReporteMovimientos(LocalDateTime inicio, LocalDateTime fin) throws SQLException {
        List<MovimientoInventario> movimientos = reporteController.generarReporteMovimientos(inicio, fin);
        modelResultados.setColumnIdentifiers(new String[]{"ID", "Producto", "Fecha", "Tipo", "Cantidad", "Motivo", "Usuario"});
        modelResultados.setRowCount(0);

        for (MovimientoInventario m : movimientos) {
            String signo = switch (m.getTipo()) {
                case ENTRADA -> "+";
                case SALIDA, MERMA -> "-";
            };
            modelResultados.addRow(new Object[]{
                m.getId(), m.getNombreProducto(),
                m.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                m.getTipo().name(),
                signo + m.getCantidad(),
                m.getMotivo(),
                m.getNombreUsuario()
            });
        }

        lblKpiTotal.setText("Total movimientos: " + movimientos.size());
        lblKpiCantidad.setText("");
        lblKpiTop.setText("Periodo: " + inicio.toLocalDate() + " - " + fin.toLocalDate());
    }

    private void exportarPDF() {
        if (tablaResultados.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("reporte_" + System.currentTimeMillis() + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String tipo = (String) cmbTipoReporte.getSelectedItem();
                String[] resumen = {
                        lblKpiTotal.getText(),
                        lblKpiCantidad.getText(),
                        lblKpiTop.getText()
                };
                reporteController.exportarReporteActualAPdf(tablaResultados, tipo, chooser.getSelectedFile().getAbsolutePath(), resumen);
                JOptionPane.showMessageDialog(this, "PDF exportado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                logger.error("Error al exportar PDF: {}", e.getMessage());
                JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportarExcel() {
        if (tablaResultados.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("reporte_" + System.currentTimeMillis() + ".xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String tipo = (String) cmbTipoReporte.getSelectedItem();
                reporteController.exportarReporteActualAExcel(tablaResultados, tipo, chooser.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Excel exportado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                logger.error("Error al exportar Excel: {}", e.getMessage());
                JOptionPane.showMessageDialog(this, "Error al exportar Excel: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
