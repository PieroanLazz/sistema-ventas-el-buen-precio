package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.VentaController;
import com.elbuenprecio.sistema.model.Usuario;
import com.elbuenprecio.sistema.model.Venta;
import com.elbuenprecio.sistema.util.ExportadorExcel;
import com.elbuenprecio.sistema.util.ExportadorPDF;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class CierreCajaView extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(CierreCajaView.class);

    private final VentaController ventaController;
    private final Usuario usuario;

    private JSpinner spnFecha;
    private DefaultTableModel modelResumen;
    private DefaultTableModel modelVentasDetalle;
    private JLabel lblTotalEfectivo;
    private JLabel lblTotalTarjeta;
    private JLabel lblTotalTransferencia;
    private JLabel lblGranTotal;
    private JLabel lblCantidadVentas;

    private BigDecimal efectivo = BigDecimal.ZERO;
    private BigDecimal tarjeta = BigDecimal.ZERO;
    private BigDecimal transferencia = BigDecimal.ZERO;
    private BigDecimal granTotal = BigDecimal.ZERO;

    public CierreCajaView(VentaController ventaController, Usuario usuario) {
        this.ventaController = ventaController;
        this.usuario = usuario;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = Estilo.crearTituloPagina("Cierre de Caja");
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelFecha = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelFecha.setBackground(Estilo.BLANCO);
        panelFecha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        spnFecha = new JSpinner(new SpinnerDateModel());
        spnFecha.setEditor(new JSpinner.DateEditor(spnFecha, "dd/MM/yyyy"));
        spnFecha.setFont(Estilo.FUENTE_CUERPO);
        spnFecha.setValue(new Date());

        JButton btnConsultar = Estilo.crearBotonPrimario("Consultar");
        JButton btnExportarPDF = Estilo.crearBotonNaranja("Exportar PDF");
        JButton btnExportarExcel = Estilo.crearBotonExito("Exportar Excel");

        panelFecha.add(new JLabel("Fecha:"));
        panelFecha.add(spnFecha);
        panelFecha.add(btnConsultar);
        panelFecha.add(btnExportarPDF);
        panelFecha.add(btnExportarExcel);

        add(panelFecha, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(8, 8));
        panelCentro.setBackground(Estilo.FONDO);

        JPanel panelResumen = Estilo.crearPanelSeccion("Resumen por Metodo de Pago");
        modelResumen = new DefaultTableModel(new String[]{"Metodo de Pago", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaResumen = new JTable(modelResumen);
        Estilo.estilizarTabla(tablaResumen);
        tablaResumen.setRowHeight(32);
        panelResumen.add(Estilo.crearScrollPanel(tablaResumen), BorderLayout.CENTER);

        JPanel panelTotales = new JPanel(new GridLayout(1, 4, 16, 0));
        panelTotales.setBackground(Estilo.BLANCO);
        panelTotales.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        lblTotalEfectivo = new JLabel("Efectivo: S/ 0.00");
        lblTotalEfectivo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalEfectivo.setForeground(Estilo.PRIMARIO);
        lblTotalTarjeta = new JLabel("Tarjeta: S/ 0.00");
        lblTotalTarjeta.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalTarjeta.setForeground(Estilo.EXITO);
        lblTotalTransferencia = new JLabel("Transferencia: S/ 0.00");
        lblTotalTransferencia.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalTransferencia.setForeground(Estilo.NARANJA);
        lblGranTotal = new JLabel("GRAN TOTAL: S/ 0.00");
        lblGranTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGranTotal.setForeground(Estilo.PELIGRO);

        panelTotales.add(lblTotalEfectivo);
        panelTotales.add(lblTotalTarjeta);
        panelTotales.add(lblTotalTransferencia);
        panelTotales.add(lblGranTotal);
        panelResumen.add(panelTotales, BorderLayout.SOUTH);

        JPanel panelVentasDetalle = Estilo.crearPanelSeccion("Detalle de Ventas del Dia");
        lblCantidadVentas = new JLabel("Transacciones: 0");
        lblCantidadVentas.setFont(Estilo.FUENTE_SUBTITULO);
        lblCantidadVentas.setForeground(Estilo.TEXTO_SECUNDARIO);
        panelVentasDetalle.add(lblCantidadVentas, BorderLayout.NORTH);

        modelVentasDetalle = new DefaultTableModel(
                new String[]{"ID Venta", "Fecha", "Total", "Metodo Pago", "Cliente", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaVentas = new JTable(modelVentasDetalle);
        Estilo.estilizarTabla(tablaVentas);
        panelVentasDetalle.add(Estilo.crearScrollPanel(tablaVentas), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelResumen, panelVentasDetalle);
        split.setResizeWeight(0.35);
        split.setDividerLocation(200);
        split.setBackground(Estilo.FONDO);
        split.setBorder(null);
        panelCentro.add(split, BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);

        btnConsultar.addActionListener(e -> cargarDatos());
        btnExportarPDF.addActionListener(e -> exportarPDF());
        btnExportarExcel.addActionListener(e -> exportarExcel());
    }

    public void cargarDatos() {
        Date fechaSel = (Date) spnFecha.getValue();
        LocalDate fecha = fechaSel.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        try {
            int idUsuario = usuario.getId() != null ? usuario.getId() : 0;
            List<Object[]> totales = ventaController.cerrarCajaDelDia(idUsuario, fecha);

            modelResumen.setRowCount(0);
            efectivo = BigDecimal.ZERO;
            tarjeta = BigDecimal.ZERO;
            transferencia = BigDecimal.ZERO;

            for (Object[] t : totales) {
                String metodo = (String) t[0];
                BigDecimal total = (BigDecimal) t[1];
                String metodoDisplay = metodo.substring(0, 1).toUpperCase() + metodo.substring(1).toLowerCase();
                modelResumen.addRow(new Object[]{metodoDisplay, "S/ " + total});

                switch (metodo.toUpperCase()) {
                    case "EFECTIVO" -> efectivo = total;
                    case "TARJETA" -> tarjeta = total;
                    case "TRANSFERENCIA" -> transferencia = total;
                }
            }

            lblTotalEfectivo.setText("Efectivo: S/ " + efectivo);
            lblTotalTarjeta.setText("Tarjeta: S/ " + tarjeta);
            lblTotalTransferencia.setText("Transferencia: S/ " + transferencia);
            granTotal = efectivo.add(tarjeta).add(transferencia);
            lblGranTotal.setText("GRAN TOTAL: S/ " + granTotal);

            List<Venta> ventasDelDia = ventaController.obtenerVentasDelDia(fecha);
            modelVentasDetalle.setRowCount(0);
            for (Venta v : ventasDelDia) {
                String clienteStr = v.getNombreCliente() != null && !v.getNombreCliente().isEmpty()
                        ? v.getNombreCliente() : "General";
                modelVentasDetalle.addRow(new Object[]{
                        v.getId(),
                        v.getFecha().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        "S/ " + v.getTotal(),
                        v.getMetodoPago().name(),
                        clienteStr,
                        v.getEstado().name()
                });
            }
            lblCantidadVentas.setText("Transacciones: " + ventasDelDia.size());

        } catch (SQLException e) {
            logger.error("Error al cargar cierre de caja: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al cargar datos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarPDF() {
        if (modelResumen.getRowCount() == 0 && modelVentasDetalle.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar. Consulte primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        LocalDate fecha = ((Date) spnFecha.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        chooser.setSelectedFile(new File("cierre_caja_" + fecha.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String ruta = chooser.getSelectedFile().getAbsolutePath();
                String fechaStr = fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                ExportadorPDF.generarCierreCajaPdf(fechaStr, usuario.getNombre(),
                        modelResumen, modelVentasDetalle,
                        efectivo, tarjeta, transferencia, granTotal, ruta);

                JOptionPane.showMessageDialog(this, "PDF exportado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
                int abrir = JOptionPane.showConfirmDialog(this, "Desea abrir el archivo?", "Abrir", JOptionPane.YES_NO_OPTION);
                if (abrir == JOptionPane.YES_OPTION) {
                    Desktop.getDesktop().open(new File(ruta));
                }
            } catch (Exception e) {
                logger.error("Error al exportar PDF: {}", e.getMessage());
                JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportarExcel() {
        if (modelResumen.getRowCount() == 0 && modelVentasDetalle.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar. Consulte primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        LocalDate fecha = ((Date) spnFecha.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        chooser.setSelectedFile(new File("cierre_caja_" + fecha.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String ruta = chooser.getSelectedFile().getAbsolutePath();
                String fechaStr = fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                ExportadorExcel.generarCierreCajaExcel(fechaStr, usuario.getNombre(),
                        modelResumen, modelVentasDetalle, granTotal, ruta);

                JOptionPane.showMessageDialog(this, "Excel exportado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
                int abrir = JOptionPane.showConfirmDialog(this, "Desea abrir el archivo?", "Abrir", JOptionPane.YES_NO_OPTION);
                if (abrir == JOptionPane.YES_OPTION) {
                    Desktop.getDesktop().open(new File(ruta));
                }
            } catch (Exception e) {
                logger.error("Error al exportar Excel: {}", e.getMessage());
                JOptionPane.showMessageDialog(this, "Error al exportar Excel: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
