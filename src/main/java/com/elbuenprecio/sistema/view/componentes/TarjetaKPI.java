package com.elbuenprecio.sistema.view.componentes;

import javax.swing.*;
import java.awt.*;

public class TarjetaKPI extends JPanel {

    private final JLabel lblTitulo;
    private final JLabel lblValor;
    private final JLabel lblIcono;
    private Color colorBase;

    public TarjetaKPI(String titulo, Color colorBase) {
        this.colorBase = colorBase;
        setLayout(new BorderLayout(12, 6));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(2, 2, 2, 2),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        ));
        setPreferredSize(new Dimension(220, 110));

        lblIcono = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(colorBase.getRed(), colorBase.getGreen(), colorBase.getBlue(), 30));
                g2.fillOval(0, 0, 48, 48);
                g2.setColor(colorBase);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                String ch = getIconChar();
                int x = (48 - fm.stringWidth(ch)) / 2;
                int y = ((48 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(ch, x, y);
                g2.dispose();
            }

            private String getIconChar() {
                if (colorBase.equals(Estilo.PRIMARIO)) return "$";
                if (colorBase.equals(Estilo.PELIGRO)) return "!";
                if (colorBase.equals(Estilo.EXITO)) return "#";
                return "*";
            }
        };
        lblIcono.setPreferredSize(new Dimension(48, 48));
        add(lblIcono, BorderLayout.WEST);

        JPanel contenido = new JPanel(new BorderLayout(4, 2));
        contenido.setBackground(Color.WHITE);

        lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(Estilo.FUENTE_LABEL);
        lblTitulo.setForeground(Estilo.TEXTO_SECUNDARIO);
        contenido.add(lblTitulo, BorderLayout.NORTH);

        lblValor = new JLabel("0");
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValor.setForeground(colorBase);
        contenido.add(lblValor, BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);
    }

    @Override
    public void setBackground(Color bg) {
        super.setBackground(Color.WHITE);
        if (bg != null) {
            colorBase = bg;
            if (lblValor != null) lblValor.setForeground(bg);
        }
    }

    public void setColorBase(Color color) {
        this.colorBase = color;
        if (lblValor != null) lblValor.setForeground(color);
    }

    public void setValor(String valor) {
        lblValor.setText(valor);
    }

    public void setValor(int valor) {
        lblValor.setText(String.valueOf(valor));
    }

    public void setValorMoneda(double valor) {
        lblValor.setText(String.format("S/ %,.2f", valor));
    }
}
