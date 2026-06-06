package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ProveedorController;
import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.util.Validador;
import com.elbuenprecio.sistema.view.componentes.Estilo;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ProveedorFormDialog extends JDialog {

    private final Proveedor proveedorExistente;
    private final ProveedorController proveedorController;

    private JTextField txtRazonSocial;
    private JTextField txtRuc;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JTextField txtDireccion;

    public ProveedorFormDialog(Frame owner, Proveedor proveedor, ProveedorController proveedorController) {
        super(owner, proveedor == null ? "Nuevo Proveedor" : "Editar Proveedor", true);
        this.proveedorExistente = proveedor;
        this.proveedorController = proveedorController;
        inicializarComponentes();
        if (proveedor != null) cargarDatos();
    }

    private void inicializarComponentes() {
        getContentPane().setBackground(Estilo.BLANCO);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 14, 8, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"Razon Social:", "RUC (11 digitos):", "Telefono:", "Email:", "Direccion:"};
        JTextField[] fields = {txtRazonSocial = new JTextField(25), txtRuc = new JTextField(11),
            txtTelefono = new JTextField(15), txtEmail = new JTextField(20),
            txtDireccion = new JTextField(25)};

        for (JTextField f : fields) {
            Estilo.estilizarCampo(f);
        }

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(Estilo.FUENTE_LABEL);
            lbl.setForeground(Estilo.TEXTO_SECUNDARIO);
            add(lbl, gbc);
            gbc.gridx = 1;
            add(fields[i], gbc);
        }

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        botones.setBackground(Estilo.BLANCO);
        JButton btnGuardar = Estilo.crearBotonExito("Guardar");
        JButton btnCancelar = Estilo.crearBotonGris("Cancelar");
        botones.add(btnGuardar);
        botones.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(16, 14, 8, 14);
        add(botones, gbc);

        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void cargarDatos() {
        if (proveedorExistente != null) {
            txtRazonSocial.setText(proveedorExistente.getRazonSocial());
            txtRuc.setText(proveedorExistente.getRuc());
            txtTelefono.setText(proveedorExistente.getTelefono());
            txtEmail.setText(proveedorExistente.getEmail());
            txtDireccion.setText(proveedorExistente.getDireccion());
        }
    }

    private void guardar() {
        try {
            String razonSocial = txtRazonSocial.getText().trim();
            String ruc = txtRuc.getText().trim();

            if (razonSocial.length() > 150) {
                JOptionPane.showMessageDialog(this, "La razon social no puede exceder 150 caracteres", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ruc.length() > 11) {
                JOptionPane.showMessageDialog(this, "El RUC no puede exceder 11 caracteres", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Validador.esCampoVacio(razonSocial);
            Validador.esRucValido(ruc);

            String email = txtEmail.getText().trim();
            if (!email.isEmpty()) {
                Validador.esEmailValido(email);
            }
            String telefono = txtTelefono.getText().trim();
            if (!telefono.isEmpty()) {
                Validador.esTelefonoValido(telefono);
            }

            Proveedor p = proveedorExistente != null ? proveedorExistente : new Proveedor();
            p.setRazonSocial(razonSocial);
            p.setRuc(txtRuc.getText().trim());
            p.setTelefono(txtTelefono.getText().trim());
            p.setEmail(txtEmail.getText().trim());
            p.setDireccion(txtDireccion.getText().trim());

            if (proveedorExistente != null) {
                proveedorController.actualizarProveedor(p);
            } else {
                proveedorController.crearProveedor(p);
            }

            JOptionPane.showMessageDialog(this, "Proveedor guardado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
