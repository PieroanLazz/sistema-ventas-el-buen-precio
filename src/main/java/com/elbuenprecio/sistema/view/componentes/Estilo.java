package com.elbuenprecio.sistema.view.componentes;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class Estilo {

    public static final Color PRIMARIO = new Color(33, 150, 243);
    public static final Color PRIMARIO_OSCURO = new Color(25, 118, 210);
    public static final Color PRIMARIO_CLARO = new Color(66, 165, 245);
    public static final Color EXITO = new Color(76, 175, 80);
    public static final Color EXITO_OSCURO = new Color(56, 142, 60);
    public static final Color NARANJA = new Color(255, 152, 0);
    public static final Color NARANJA_OSCURO = new Color(230, 126, 0);
    public static final Color PELIGRO = new Color(244, 67, 54);
    public static final Color PELIGRO_OSCURO = new Color(211, 47, 47);
    public static final Color GRIS = new Color(117, 117, 117);
    public static final Color GRIS_CLARO = new Color(224, 224, 224);
    public static final Color FONDO = new Color(245, 245, 245);
    public static final Color BLANCO = Color.WHITE;
    public static final Color TEXTO = new Color(33, 33, 33);
    public static final Color TEXTO_SECUNDARIO = new Color(117, 117, 117);
    public static final Color BORDE = new Color(189, 189, 189);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_CUERPO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_BOTON_GRANDE = new Font("Segoe UI", Font.BOLD, 15);

    private Estilo() {}

    public static class BotonRedondeadoBorder implements Border {
        private final int radius;
        private final Color color;

        public BotonRedondeadoBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius / 4, radius / 2, radius / 4, radius / 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    public static class BotonRedondeadoUI extends javax.swing.plaf.basic.BasicButtonUI {
        private final Color bg;
        private final Color bgHover;
        private final Color fg;
        private final int radius;
        private boolean hovering = false;

        public BotonRedondeadoUI(Color bg, Color bgHover, Color fg, int radius) {
            this.bg = bg;
            this.bgHover = bgHover;
            this.fg = fg;
            this.radius = radius;
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setBackground(bg);
            b.setForeground(fg);
            b.setFont(FUENTE_BOTON);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovering = true; b.repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovering = false; b.repaint(); }
            });
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovering ? bgHover : bg);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, radius, radius);
            g2.dispose();
            super.paint(g, c);
        }
    }

    public static JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setUI(new BotonRedondeadoUI(PRIMARIO, PRIMARIO_OSCURO, BLANCO, 8));
        return btn;
    }

    public static JButton crearBotonExito(String texto) {
        JButton btn = new JButton(texto);
        btn.setUI(new BotonRedondeadoUI(EXITO, EXITO_OSCURO, BLANCO, 8));
        return btn;
    }

    public static JButton crearBotonNaranja(String texto) {
        JButton btn = new JButton(texto);
        btn.setUI(new BotonRedondeadoUI(NARANJA, NARANJA_OSCURO, TEXTO, 8));
        return btn;
    }

    public static JButton crearBotonPeligro(String texto) {
        JButton btn = new JButton(texto);
        btn.setUI(new BotonRedondeadoUI(PELIGRO, PELIGRO_OSCURO, BLANCO, 8));
        return btn;
    }

    public static JButton crearBotonGris(String texto) {
        JButton btn = new JButton(texto);
        btn.setUI(new BotonRedondeadoUI(GRIS, new Color(97, 97, 97), BLANCO, 8));
        return btn;
    }

    public static JButton crearBotonGrande(String texto, Color bg, Color bgHover, Color fg) {
        JButton btn = new JButton(texto);
        btn.setUI(new BotonRedondeadoUI(bg, bgHover, fg, 10));
        btn.setFont(FUENTE_BOTON_GRANDE);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 32, 12, 32));
        return btn;
    }

    public static void estilizarCampo(JTextField field) {
        field.setFont(FUENTE_CUERPO);
        field.setBorder(BorderFactory.createCompoundBorder(
            new BotonRedondeadoBorder(6, BORDE),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setBackground(BLANCO);
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_CUERPO);
        tabla.getTableHeader().setFont(FUENTE_SUBTITULO);
        tabla.getTableHeader().setBackground(new Color(250, 250, 250));
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.setRowHeight(28);
        tabla.setGridColor(new Color(238, 238, 238));
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(new Color(227, 242, 253));
        tabla.setSelectionForeground(PRIMARIO_OSCURO);
    }

    public static JScrollPane crearScrollPanel(JComponent view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(238, 238, 238), 1));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static JPanel crearPanelSeccion(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(BLANCO);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        if (titulo != null) {
            JLabel lbl = new JLabel(titulo);
            lbl.setFont(FUENTE_SUBTITULO);
            lbl.setForeground(PRIMARIO);
            panel.add(lbl, BorderLayout.NORTH);
        }
        return panel;
    }

    public static JLabel crearTituloPagina(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FUENTE_TITULO);
        lbl.setForeground(TEXTO);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARIO));
        return lbl;
    }
}
