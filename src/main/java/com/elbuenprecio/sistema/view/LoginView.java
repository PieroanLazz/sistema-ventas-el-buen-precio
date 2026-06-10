package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.LoginController;
import com.elbuenprecio.sistema.model.Usuario;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    private static final Logger logger = LoggerFactory.getLogger(LoginView.class);

    private final LoginController loginController;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JLabel lblError;
    private JButton btnIngresar;

    public LoginView() {
        this.loginController = new LoginController();
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("El Buen Precio - Inicio de Sesion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Estilo.FONDO);

        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.FONDO);

        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Estilo.BLANCO);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(new Color(224, 224, 224));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(36, 40, 36, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);

        JLabel lblLogo = new JLabel("EL BUEN PRECIO", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setForeground(Estilo.PRIMARIO);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 2, 0);
        card.add(lblLogo, gbc);

        JLabel lblSub = new JLabel("Sistema de Gestion de Ventas e Inventario", SwingConstants.CENTER);
        lblSub.setFont(Estilo.FUENTE_LABEL);
        lblSub.setForeground(Estilo.TEXTO_SECUNDARIO);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 24, 0);
        card.add(lblSub, gbc);

        gbc.insets = new Insets(4, 0, 2, 0);

        JLabel lblUsr = new JLabel("Usuario");
        lblUsr.setFont(Estilo.FUENTE_LABEL);
        lblUsr.setForeground(Estilo.TEXTO_SECUNDARIO);
        gbc.gridy = 2;
        card.add(lblUsr, gbc);

        txtUsuario = new JTextField(18);
        Estilo.estilizarCampo(txtUsuario);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(txtUsuario, gbc);

        JLabel lblPass = new JLabel("Contrasena");
        lblPass.setFont(Estilo.FUENTE_LABEL);
        lblPass.setForeground(Estilo.TEXTO_SECUNDARIO);
        gbc.gridy = 4;
        gbc.insets = new Insets(8, 0, 2, 0);
        card.add(lblPass, gbc);

        txtPassword = new JPasswordField(18);
        Estilo.estilizarCampo(txtPassword);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(txtPassword, gbc);

        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setFont(Estilo.FUENTE_LABEL);
        lblError.setForeground(Estilo.PELIGRO);
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 8, 0);
        card.add(lblError, gbc);

        btnIngresar = Estilo.crearBotonGrande("INGRESAR", Estilo.PRIMARIO, Estilo.PRIMARIO_OSCURO, Estilo.BLANCO);
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnIngresar.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        gbc.gridy = 7;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(btnIngresar, gbc);

        fondo.add(card);
        add(fondo);

        getRootPane().setDefaultButton(btnIngresar);
        txtPassword.addActionListener(e -> autenticar());
        btnIngresar.addActionListener(e -> autenticar());
    }

    private void autenticar() {
        String usuario = txtUsuario.getText().trim();
        char[] passwordChars = txtPassword.getPassword();

        if (usuario.isEmpty() || passwordChars.length == 0) {
            lblError.setText("Debe ingresar usuario y contrasena");
            java.util.Arrays.fill(passwordChars, '\0');
            return;
        }

        String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0');

        try {
            Usuario user = loginController.autenticar(usuario, password);
            lblError.setText("");
            logger.info("Inicio de sesion exitoso: {}", usuario);
            abrirDashboard(user);
        } catch (SecurityException e) {
            lblError.setText(e.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocus();
        } finally {
            password = null;
        }
    }

    private void abrirDashboard(Usuario usuario) {
        DashboardView dashboard = new DashboardView(usuario, loginController);
        dashboard.setVisible(true);
        dispose();
    }
}
