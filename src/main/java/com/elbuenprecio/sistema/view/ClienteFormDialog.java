package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ClienteController;
import com.elbuenprecio.sistema.model.Cliente;
import com.elbuenprecio.sistema.util.Validador;
import com.elbuenprecio.sistema.view.componentes.Estilo;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ClienteFormDialog extends JDialog {

    private final Cliente clienteExistente;
    private final ClienteController clienteController;
    private boolean guardado = false;

    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtDni;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JTextField txtDireccion;

    public ClienteFormDialog(Frame owner, Cliente cliente, ClienteController clienteController) {
        super(owner, cliente == null ? "Nuevo Cliente" : "Editar Cliente", true);
        this.clienteExistente = cliente;
        this.clienteController = clienteController;
        inicializarComponentes();
        if (cliente != null) cargarDatos();
    }

    public ClienteFormDialog(Frame owner, String dniPreCargado, ClienteController clienteController) {
        super(owner, "Registrar Nuevo Cliente", true);
        Cliente c = new Cliente();
        c.setDni(dniPreCargado);
        this.clienteExistente = null;
        this.clienteController = clienteController;
        inicializarComponentes();
        txtDni.setText(dniPreCargado);
        txtDni.setEditable(false);
        txtNombre.requestFocusInWindow();
    }

    private void inicializarComponentes() {
        getContentPane().setBackground(Estilo.BLANCO);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 14, 8, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        if (clienteExistente == null) {
            JLabel lblInfo = new JLabel("Complete los datos del nuevo cliente para continuar con la venta");
            lblInfo.setFont(Estilo.FUENTE_LABEL);
            lblInfo.setForeground(Estilo.PRIMARIO);
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(4, 14, 12, 14);
            add(lblInfo, gbc);
            gbc.gridwidth = 1;
            gbc.insets = new Insets(8, 14, 8, 14);
        }

        String[] labels = {"Nombres:", "Apellidos:", "DNI (8 digitos):", "Telefono:", "Email:", "Direccion:"};
        JTextField[] fields = {txtNombre = new JTextField(20), txtApellido = new JTextField(20),
            txtDni = new JTextField(10), txtTelefono = new JTextField(15),
            txtEmail = new JTextField(20), txtDireccion = new JTextField(25)};

        for (JTextField f : fields) {
            Estilo.estilizarCampo(f);
        }

        int offset = (clienteExistente == null) ? 1 : 0;
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + offset;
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

        gbc.gridx = 0; gbc.gridy = labels.length + offset;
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
        if (clienteExistente != null) {
            txtNombre.setText(clienteExistente.getNombre());
            txtApellido.setText(clienteExistente.getApellido());
            txtDni.setText(clienteExistente.getDni());
            txtTelefono.setText(clienteExistente.getTelefono());
            txtEmail.setText(clienteExistente.getEmail());
            txtDireccion.setText(clienteExistente.getDireccion());
        }
    }

    private void guardar() {
        try {
            String nombre = txtNombre.getText().trim();
            String apellido = txtApellido.getText().trim();
            String dni = txtDni.getText().trim();

            if (nombre.length() > 100) {
                JOptionPane.showMessageDialog(this, "El nombre no puede exceder 100 caracteres", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (apellido.length() > 100) {
                JOptionPane.showMessageDialog(this, "El apellido no puede exceder 100 caracteres", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dni.length() > 8) {
                JOptionPane.showMessageDialog(this, "El DNI no puede exceder 8 caracteres", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Validador.esCampoVacio(nombre);
            Validador.esCampoVacio(apellido);
            Validador.esDniValido(dni);

            String email = txtEmail.getText().trim();
            if (!email.isEmpty()) {
                Validador.esEmailValido(email);
            }
            String telefono = txtTelefono.getText().trim();
            if (!telefono.isEmpty()) {
                Validador.esTelefonoValido(telefono);
            }

            Cliente c = clienteExistente != null ? clienteExistente : new Cliente();
            c.setNombre(txtNombre.getText().trim());
            c.setApellido(txtApellido.getText().trim());
            c.setDni(txtDni.getText().trim());
            c.setTelefono(txtTelefono.getText().trim());
            c.setEmail(txtEmail.getText().trim());
            c.setDireccion(txtDireccion.getText().trim());

            if (clienteExistente != null) {
                clienteController.actualizarCliente(c);
            } else {
                clienteController.crearCliente(c);
            }

            guardado = true;
            JOptionPane.showMessageDialog(this, "Cliente guardado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException | SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean fueGuardado() {
        return guardado;
    }
}
