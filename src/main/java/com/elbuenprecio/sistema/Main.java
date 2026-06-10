package com.elbuenprecio.sistema;

import com.elbuenprecio.sistema.view.LoginView;
import com.formdev.flatlaf.FlatLightLaf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
            UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        } catch (Exception e) {
            logger.warn("Error al establecer FlatLaf, usando Look and Feel por defecto: {}", e.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                logger.warn("Error al establecer Look and Feel del sistema: {}", ex.getMessage());
            }
        }

        logger.info("Iniciando Sistema de Gestion de Ventas e Inventario - El Buen Precio");

        SwingUtilities.invokeLater(() -> {
            LoginView login = new LoginView();
            login.setVisible(true);
        });
    }
}
