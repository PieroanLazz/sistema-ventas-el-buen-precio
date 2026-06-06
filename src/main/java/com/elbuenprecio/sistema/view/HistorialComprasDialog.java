package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ClienteController;
import com.elbuenprecio.sistema.model.DetalleVenta;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class HistorialComprasDialog extends JDialog {

    private static final Logger logger = LoggerFactory.getLogger(HistorialComprasDialog.class);

    private final int idCliente;
    private final ClienteController clienteController;

    private JTable tabla;

    public HistorialComprasDialog(Frame owner, int idCliente, String nombreCliente, ClienteController clienteController) {
        super(owner, "Historial de Compras - " + nombreCliente, true);
        this.idCliente = idCliente;
        this.clienteController = clienteController;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        getContentPane().setBackground(Estilo.BLANCO);
        setLayout(new BorderLayout(12, 12));
        setSize(720, 520);
        setLocationRelativeTo(getOwner());

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Fecha", "Producto", "Cantidad", "Precio Unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(model);
        Estilo.estilizarTabla(tabla);
        JScrollPane scroll = Estilo.crearScrollPanel(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        add(scroll, BorderLayout.CENTER);

        JButton btnCerrar = Estilo.crearBotonGris("Cerrar");
        JPanel panel = new JPanel();
        panel.setBackground(Estilo.BLANCO);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
        panel.add(btnCerrar);
        btnCerrar.addActionListener(e -> dispose());
        add(panel, BorderLayout.SOUTH);

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            List<DetalleVenta> detalles = clienteController.obtenerHistorialCompras(idCliente);
            DefaultTableModel model = (DefaultTableModel) tabla.getModel();
            model.setRowCount(0);

            for (DetalleVenta d : detalles) {
                model.addRow(new Object[]{
                    "", d.getNombreProducto(), d.getCantidad(),
                    "S/ " + d.getPrecioUnitario(), "S/ " + d.getSubtotal()
                });
            }

            if (detalles.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El cliente no tiene compras registradas", "Informacion", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            logger.error("Error al cargar historial: {}", e.getMessage());
        }
    }
}
