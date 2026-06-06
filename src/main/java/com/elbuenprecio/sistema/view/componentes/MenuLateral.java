package com.elbuenprecio.sistema.view.componentes;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class MenuLateral extends JPanel {

    private static final Color SIDEBAR_BG = new Color(25, 25, 35);
    private static final Color BTN_BG = new Color(35, 35, 50);
    private static final Color BTN_ACTIVE = Estilo.PRIMARIO;
    private static final Color BTN_HOVER = new Color(50, 50, 70);
    private static final Color ACCENT = Estilo.PRIMARIO;

    private final Map<String, Runnable> modulos;
    private final Map<JButton, String> botones;
    private JButton botonActivo;
    private JPanel panelBotones;

    public MenuLateral() {
        this.modulos = new LinkedHashMap<>();
        this.botones = new LinkedHashMap<>();
        inicializar();
    }

    private void inicializar() {
        setLayout(new BorderLayout(0, 0));
        setBackground(SIDEBAR_BG);
        setPreferredSize(new Dimension(240, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SIDEBAR_BG);
        header.setBorder(BorderFactory.createEmptyBorder(22, 12, 16, 12));

        JLabel lblLogo = new JLabel("EL BUEN PRECIO", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblLogo.setForeground(ACCENT);
        header.add(lblLogo, BorderLayout.CENTER);

        JLabel lblSub = new JLabel("SISTEMA DE GESTION", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        lblSub.setForeground(new Color(140, 140, 160));
        header.add(lblSub, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        panelBotones = new JPanel();
        panelBotones.setLayout(new BoxLayout(panelBotones, BoxLayout.Y_AXIS));
        panelBotones.setBackground(SIDEBAR_BG);
        panelBotones.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        agregarBotonMenu("Dashboard", "dashboard", () -> {});

        panelBotones.add(Box.createVerticalGlue());
        add(panelBotones, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(SIDEBAR_BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 50, 70)));
        JLabel lblVersion = new JLabel("v1.0.0", SwingConstants.CENTER);
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        lblVersion.setForeground(new Color(100, 100, 120));
        footer.add(lblVersion, BorderLayout.CENTER);
        footer.setPreferredSize(new Dimension(240, 28));
        add(footer, BorderLayout.SOUTH);
    }

    public void agregarBotonMenu(String texto, String clave, Runnable accion) {
        boolean yaExiste = false;
        for (var entry : botones.entrySet()) {
            if (entry.getValue().equals(clave)) {
                yaExiste = true;
                modulos.put(clave, accion);
                break;
            }
        }
        if (!yaExiste) {
            JButton btn = crearBotonMenu(texto);
            btn.addActionListener(e -> {
                activarBoton(btn);
                Runnable r = modulos.get(clave);
                if (r != null) r.run();
            });
            botones.put(btn, clave);
            modulos.put(clave, accion);
            panelBotones.add(btn, panelBotones.getComponentCount() - 1);
            panelBotones.add(Box.createVerticalStrut(4), panelBotones.getComponentCount() - 1);
        }
        revalidate();
        repaint();
    }

    public void setAccionCerrarSesion(Runnable accion) {
        modulos.put("cerrarSesion", accion);
        boolean yaExiste = false;
        for (var entry : botones.entrySet()) {
            if (entry.getValue().equals("cerrarSesion")) {
                yaExiste = true;
                break;
            }
        }
        if (!yaExiste) {
            JButton btnCerrar = crearBotonMenu("Cerrar Sesion");
            btnCerrar.setForeground(new Color(255, 120, 120));
            btnCerrar.setBackground(new Color(80, 30, 30));
            btnCerrar.addActionListener(e -> {
                Runnable r = modulos.get("cerrarSesion");
                if (r != null) r.run();
            });
            botones.put(btnCerrar, "cerrarSesion");
            panelBotones.add(Box.createVerticalStrut(12));
            panelBotones.add(btnCerrar);
            revalidate();
            repaint();
        }
    }

    public void activarBotonPorClave(String clave) {
        for (var entry : botones.entrySet()) {
            if (entry.getValue().equals(clave)) {
                activarBoton(entry.getKey());
                return;
            }
        }
    }

    public void activarDashboard() {
        activarBotonPorClave("dashboard");
    }

    private void activarBoton(JButton boton) {
        if (botonActivo != null && botonActivo != boton) {
            botonActivo.setBackground(BTN_BG);
            botonActivo.setForeground(Color.WHITE);
        }
        botonActivo = boton;
        if (botonActivo != null) {
            botonActivo.setBackground(BTN_ACTIVE);
            botonActivo.setForeground(Color.WHITE);
        }
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(2, 1, getWidth() - 4, getHeight() - 2, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(BTN_BG);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 38));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != botonActivo) {
                    btn.setBackground(BTN_HOVER);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != botonActivo) {
                    btn.setBackground(BTN_BG);
                }
            }
        });

        return btn;
    }
}
