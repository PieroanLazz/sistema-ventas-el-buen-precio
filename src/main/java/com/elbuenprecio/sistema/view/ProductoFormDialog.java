package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ProductoController;
import com.elbuenprecio.sistema.model.Categoria;
import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.view.componentes.Estilo;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductoFormDialog extends JDialog {

    private final Producto productoExistente;
    private final ProductoController productoController;
    private final List<Categoria> categorias;
    private final List<Proveedor> proveedores;

    private JTextField txtNombre;
    private JComboBox<Categoria> cmbCategoria;
    private JComboBox<Proveedor> cmbProveedor;
    private JTextField txtPrecioCompra;
    private JTextField txtPrecioVenta;
    private JSpinner spnStock;
    private JSpinner spnStockMin;

    public ProductoFormDialog(Frame owner, Producto producto, List<Categoria> categorias,
                              List<Proveedor> proveedores, ProductoController productoController) {
        super(owner, producto == null ? "Nuevo Producto" : "Editar Producto", true);
        this.productoExistente = producto;
        this.productoController = productoController;
        this.categorias = categorias;
        this.proveedores = proveedores;
        inicializarComponentes();
        if (producto != null) cargarDatos();
    }

    private void inicializarComponentes() {
        getContentPane().setBackground(Estilo.BLANCO);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 14, 8, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lbl1 = new JLabel("Nombre:");
        lbl1.setFont(Estilo.FUENTE_LABEL);
        lbl1.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl1, gbc);
        txtNombre = new JTextField(25);
        Estilo.estilizarCampo(txtNombre);
        gbc.gridx = 1;
        add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lbl2 = new JLabel("Categoria:");
        lbl2.setFont(Estilo.FUENTE_LABEL);
        lbl2.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl2, gbc);
        cmbCategoria = new JComboBox<>(categorias.toArray(new Categoria[0]));
        cmbCategoria.setFont(Estilo.FUENTE_CUERPO);
        gbc.gridx = 1;
        add(cmbCategoria, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lbl3 = new JLabel("Proveedor:");
        lbl3.setFont(Estilo.FUENTE_LABEL);
        lbl3.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl3, gbc);
        cmbProveedor = new JComboBox<>(proveedores.toArray(new Proveedor[0]));
        cmbProveedor.setFont(Estilo.FUENTE_CUERPO);
        gbc.gridx = 1;
        add(cmbProveedor, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lbl4 = new JLabel("Precio Compra (S/):");
        lbl4.setFont(Estilo.FUENTE_LABEL);
        lbl4.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl4, gbc);
        txtPrecioCompra = new JTextField(15);
        Estilo.estilizarCampo(txtPrecioCompra);
        gbc.gridx = 1;
        add(txtPrecioCompra, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lbl5 = new JLabel("Precio Venta (S/):");
        lbl5.setFont(Estilo.FUENTE_LABEL);
        lbl5.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl5, gbc);
        txtPrecioVenta = new JTextField(15);
        Estilo.estilizarCampo(txtPrecioVenta);
        gbc.gridx = 1;
        add(txtPrecioVenta, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        JLabel lbl6 = new JLabel("Stock:");
        lbl6.setFont(Estilo.FUENTE_LABEL);
        lbl6.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl6, gbc);
        spnStock = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
        spnStock.setFont(Estilo.FUENTE_CUERPO);
        gbc.gridx = 1;
        add(spnStock, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        JLabel lbl7 = new JLabel("Stock Minimo:");
        lbl7.setFont(Estilo.FUENTE_LABEL);
        lbl7.setForeground(Estilo.TEXTO_SECUNDARIO);
        add(lbl7, gbc);
        spnStockMin = new JSpinner(new SpinnerNumberModel(5, 0, 999999, 1));
        spnStockMin.setFont(Estilo.FUENTE_CUERPO);
        gbc.gridx = 1;
        add(spnStockMin, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panelBotones.setBackground(Estilo.BLANCO);
        JButton btnGuardar = Estilo.crearBotonExito("Guardar");
        JButton btnCancelar = Estilo.crearBotonGris("Cancelar");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 14, 8, 14);
        add(panelBotones, gbc);

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void cargarDatos() {
        if (productoExistente != null) {
            txtNombre.setText(productoExistente.getNombre());
            txtPrecioCompra.setText(productoExistente.getPrecioCompra().toString());
            txtPrecioVenta.setText(productoExistente.getPrecioVenta().toString());
            spnStock.setValue(productoExistente.getStock());
            spnStockMin.setValue(productoExistente.getStockMin());

            for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
                if (cmbCategoria.getItemAt(i).getId().equals(productoExistente.getIdCategoria())) {
                    cmbCategoria.setSelectedIndex(i);
                    break;
                }
            }
            if (productoExistente.getIdProveedor() != null) {
                for (int i = 0; i < cmbProveedor.getItemCount(); i++) {
                    if (cmbProveedor.getItemAt(i).getId().equals(productoExistente.getIdProveedor())) {
                        cmbProveedor.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    private void guardar() {
        try {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre es obligatorio", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            BigDecimal precioCompra;
            BigDecimal precioVenta;
            try {
                precioCompra = new BigDecimal(txtPrecioCompra.getText().trim());
                precioVenta = new BigDecimal(txtPrecioVenta.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Los precios deben ser numeros validos", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (precioCompra.compareTo(BigDecimal.ZERO) <= 0 || precioVenta.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Los precios deben ser mayores a cero", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (precioVenta.compareTo(precioCompra) < 0) {
                JOptionPane.showMessageDialog(this, "El precio de venta no puede ser menor al precio de compra", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();

            Producto p;
            if (productoExistente != null) {
                p = productoExistente;
            } else {
                p = new Producto();
            }

            p.setNombre(nombre);
            p.setPrecioCompra(precioCompra);
            p.setPrecioVenta(precioVenta);
            p.setStock((int) spnStock.getValue());
            p.setStockMin((int) spnStockMin.getValue());
            p.setIdCategoria(cat.getId());
            p.setIdProveedor(prov != null ? prov.getId() : null);

            if (productoExistente != null) {
                productoController.actualizarProducto(p);
            } else {
                productoController.crearProducto(p);
            }

            JOptionPane.showMessageDialog(this, "Producto guardado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese valores numericos validos para precios y stock", "Error", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
