package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ClienteController;
import com.elbuenprecio.sistema.controller.ProveedorController;
import com.elbuenprecio.sistema.model.Cliente;
import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ClienteProveedorView extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(ClienteProveedorView.class);

    private final ClienteController clienteController;
    private final ProveedorController proveedorController;

    private JTabbedPane tabbedPane;
    private JTable tablaClientes;
    private DefaultTableModel modelClientes;
    private JTable tablaProveedores;
    private DefaultTableModel modelProveedores;

    public ClienteProveedorView(ClienteController clienteController, ProveedorController proveedorController) {
        this.clienteController = clienteController;
        this.proveedorController = proveedorController;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = Estilo.crearTituloPagina("Gestion de Clientes y Proveedores");
        add(lblTitulo, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Estilo.FUENTE_SUBTITULO);
        tabbedPane.setBackground(Estilo.BLANCO);
        tabbedPane.addTab("Clientes", crearPanelClientes());
        tabbedPane.addTab("Proveedores", crearPanelProveedores());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel crearPanelClientes() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Estilo.BLANCO);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        botones.setBackground(Estilo.BLANCO);
        JButton btnNuevo = Estilo.crearBotonExito("Nuevo Cliente");
        JButton btnEditar = Estilo.crearBotonPrimario("Editar");
        JButton btnDesactivar = Estilo.crearBotonPeligro("Desactivar");
        JButton btnHistorial = Estilo.crearBotonNaranja("Ver Historial");

        botones.add(btnNuevo);
        botones.add(btnEditar);
        botones.add(btnDesactivar);
        botones.add(btnHistorial);
        panel.add(botones, BorderLayout.NORTH);

        modelClientes = new DefaultTableModel(new String[]{"ID", "Nombre", "Apellido", "DNI", "Telefono", "Email"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaClientes = new JTable(modelClientes);
        Estilo.estilizarTabla(tablaClientes);
        panel.add(Estilo.crearScrollPanel(tablaClientes), BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> {
            ClienteFormDialog dialog = new ClienteFormDialog((Frame) SwingUtilities.getWindowAncestor(this), (Cliente) null, clienteController);
            dialog.setVisible(true);
            cargarClientes();
        });
        btnEditar.addActionListener(e -> {
            int fila = tablaClientes.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelClientes.getValueAt(fila, 0);
                try {
                    Cliente c = clienteController.buscarPorId(id);
                    if (c != null) {
                        ClienteFormDialog dialog = new ClienteFormDialog((Frame) SwingUtilities.getWindowAncestor(this), c, clienteController);
                        dialog.setVisible(true);
                        cargarClientes();
                    }
                } catch (SQLException ex) {
                    logger.error("Error al buscar cliente: {}", ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnDesactivar.addActionListener(e -> {
            int fila = tablaClientes.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelClientes.getValueAt(fila, 0);
                try {
                    clienteController.desactivarCliente(id);
                    cargarClientes();
                } catch (SQLException ex) {
                    logger.error("Error al desactivar cliente: {}", ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnHistorial.addActionListener(e -> {
            int fila = tablaClientes.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelClientes.getValueAt(fila, 0);
                String nombre = (String) modelClientes.getValueAt(fila, 1) + " " + modelClientes.getValueAt(fila, 2);
                HistorialComprasDialog dialog = new HistorialComprasDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), id, nombre, clienteController);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel crearPanelProveedores() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Estilo.BLANCO);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        botones.setBackground(Estilo.BLANCO);
        JButton btnNuevo = Estilo.crearBotonExito("Nuevo Proveedor");
        JButton btnEditar = Estilo.crearBotonPrimario("Editar");
        JButton btnDesactivar = Estilo.crearBotonPeligro("Desactivar");

        botones.add(btnNuevo);
        botones.add(btnEditar);
        botones.add(btnDesactivar);
        panel.add(botones, BorderLayout.NORTH);

        modelProveedores = new DefaultTableModel(new String[]{"ID", "Razon Social", "RUC", "Telefono", "Email"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaProveedores = new JTable(modelProveedores);
        Estilo.estilizarTabla(tablaProveedores);
        panel.add(Estilo.crearScrollPanel(tablaProveedores), BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> {
            ProveedorFormDialog dialog = new ProveedorFormDialog((Frame) SwingUtilities.getWindowAncestor(this), null, proveedorController);
            dialog.setVisible(true);
            cargarProveedores();
        });
        btnEditar.addActionListener(e -> {
            int fila = tablaProveedores.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelProveedores.getValueAt(fila, 0);
                try {
                    Proveedor p = proveedorController.buscarPorId(id);
                    if (p != null) {
                        ProveedorFormDialog dialog = new ProveedorFormDialog((Frame) SwingUtilities.getWindowAncestor(this), p, proveedorController);
                        dialog.setVisible(true);
                        cargarProveedores();
                    }
                } catch (SQLException ex) {
                    logger.error("Error al buscar proveedor: {}", ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un proveedor de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnDesactivar.addActionListener(e -> {
            int fila = tablaProveedores.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelProveedores.getValueAt(fila, 0);
                try {
                    proveedorController.desactivarProveedor(id);
                    cargarProveedores();
                } catch (SQLException ex) {
                    logger.error("Error al desactivar proveedor: {}", ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un proveedor de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });

        return panel;
    }

    public void cargarDatos() {
        cargarClientes();
        cargarProveedores();
    }

    public void setSelectedTab(int index) {
        if (tabbedPane != null && index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteController.listarTodos();
            modelClientes.setRowCount(0);
            for (Cliente c : clientes) {
                modelClientes.addRow(new Object[]{
                    c.getId(), c.getNombre(), c.getApellido(),
                    c.getDni(), c.getTelefono(), c.getEmail()
                });
            }
        } catch (SQLException e) {
            logger.error("Error al cargar clientes: {}", e.getMessage());
        }
    }

    private void cargarProveedores() {
        try {
            List<Proveedor> proveedores = proveedorController.listarTodos();
            modelProveedores.setRowCount(0);
            for (Proveedor p : proveedores) {
                modelProveedores.addRow(new Object[]{
                    p.getId(), p.getRazonSocial(), p.getRuc(),
                    p.getTelefono(), p.getEmail()
                });
            }
        } catch (SQLException e) {
            logger.error("Error al cargar proveedores: {}", e.getMessage());
        }
    }
}
