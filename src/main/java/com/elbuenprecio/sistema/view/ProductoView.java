package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ProductoController;
import com.elbuenprecio.sistema.model.Categoria;
import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ProductoView extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(ProductoView.class);

    protected final ProductoController productoController;
    private JTable tablaProductos;
    private DefaultTableModel modelProductos;
    private JTextField txtBuscar;

    public ProductoView(ProductoController productoController) {
        this.productoController = productoController;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = Estilo.crearTituloPagina("Gestion de Productos");
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelSuperior.setBackground(Estilo.FONDO);

        txtBuscar = new JTextField(22);
        Estilo.estilizarCampo(txtBuscar);
        panelSuperior.add(new JLabel("Buscar:"));
        panelSuperior.add(txtBuscar);

        JButton btnNuevo = Estilo.crearBotonExito("Nuevo Producto");
        JButton btnEditar = Estilo.crearBotonPrimario("Editar");
        JButton btnDesactivar = Estilo.crearBotonPeligro("Desactivar");

        panelSuperior.add(btnNuevo);
        panelSuperior.add(btnEditar);
        panelSuperior.add(btnDesactivar);

        add(panelSuperior, BorderLayout.NORTH);

        modelProductos = new DefaultTableModel(
            new String[]{"ID", "Nombre", "P. Compra", "P. Venta", "Stock", "Stock Min", "Categoria", "Proveedor", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaProductos = new JTable(modelProductos);
        Estilo.estilizarTabla(tablaProductos);
        JScrollPane scroll = Estilo.crearScrollPanel(tablaProductos);
        add(scroll, BorderLayout.CENTER);

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { cargarDatos(); }
            @Override public void removeUpdate(DocumentEvent e) { cargarDatos(); }
            @Override public void changedUpdate(DocumentEvent e) { cargarDatos(); }
        });

        btnNuevo.addActionListener(e -> mostrarFormulario(null));
        btnEditar.addActionListener(e -> {
            int fila = tablaProductos.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelProductos.getValueAt(fila, 0);
                try {
                    Producto p = productoController.buscarPorId(id);
                    if (p != null) mostrarFormulario(p);
                } catch (SQLException ex) {
                    logger.error("Error al buscar producto: {}", ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un producto", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        btnDesactivar.addActionListener(e -> {
            int fila = tablaProductos.getSelectedRow();
            if (fila >= 0) {
                int id = (int) modelProductos.getValueAt(fila, 0);
                String nombre = (String) modelProductos.getValueAt(fila, 1);
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Esta seguro de desactivar el producto: " + nombre + "?",
                    "Confirmar Desactivacion", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        productoController.desactivarProducto(id);
                        cargarDatos();
                        onProductoCambiado();
                    } catch (SQLException ex) {
                        logger.error("Error al desactivar producto: {}", ex.getMessage());
                        JOptionPane.showMessageDialog(this, "Error al desactivar producto", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
    }

    public void cargarDatos() {
        try {
            String criterio = txtBuscar.getText().trim();
            List<Producto> productos;
            if (criterio.isEmpty()) {
                productos = productoController.listarTodos();
            } else {
                productos = productoController.buscarProductos(criterio);
            }

            modelProductos.setRowCount(0);
            for (Producto p : productos) {
                modelProductos.addRow(new Object[]{
                    p.getId(), p.getNombre(),
                    "S/ " + p.getPrecioCompra(), "S/ " + p.getPrecioVenta(),
                    p.getStock(), p.getStockMin(),
                    p.getNombreCategoria(), p.getNombreProveedor(),
                    p.getEstadoStock()
                });
            }
        } catch (SQLException e) {
            logger.error("Error al cargar productos: {}", e.getMessage());
        }
    }

    private void mostrarFormulario(Producto producto) {
        try {
            List<Categoria> categorias = productoController.listarCategorias();
            List<Proveedor> proveedores = productoController.listarProveedores();
            ProductoFormDialog dialog = new ProductoFormDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                producto, categorias, proveedores, productoController);
            dialog.setVisible(true);
            cargarDatos();
            onProductoCambiado();
        } catch (SQLException e) {
            logger.error("Error al cargar datos del formulario: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al cargar datos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void onProductoCambiado() {
    }
}
