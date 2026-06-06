package com.elbuenprecio.sistema;

import com.elbuenprecio.sistema.view.LoginView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.Charset;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warn("Error al establecer Look and Feel: {}", e.getMessage());
        }

        logger.info("Default charset: {}", Charset.defaultCharset());
        logger.info("file.encoding: {}", System.getProperty("file.encoding"));
        logger.info("sun.jnu.encoding: {}", System.getProperty("sun.jnu.encoding"));

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] families = ge.getAvailableFontFamilyNames();
        boolean foundSegoe = false;
        for (String name : families) {
            if (name.toLowerCase().contains("segoe")) {
                foundSegoe = true;
                logger.info("Available font: {}", name);
            }
        }
        logger.info("Segoe UI available: {}", foundSegoe);

        Font baseFont = new Font("Segoe UI", Font.PLAIN, 12);
        logger.info("Base font family: {}", baseFont.getFamily());
        logger.info("Base font name: {}", baseFont.getFontName());
        logger.info("Base font PS name: {}", baseFont.getPSName());
        logger.info("Base font size: {}", baseFont.getSize());

        String[] fontKeys = {
            "defaultFont",
            "Button.font", "ToggleButton.font", "RadioButton.font", "CheckBox.font",
            "ColorChooser.font", "ComboBox.font", "DesktopIcon.font",
            "EditorPane.font", "FormattedTextField.font", "TextField.font", "PasswordField.font", "TextArea.font", "TextPane.font",
            "Label.font", "List.font", "MenuBar.font", "Menu.font", "MenuItem.font", "RadioButtonMenuItem.font", "CheckBoxMenuItem.font",
            "OptionPane.font", "Panel.font", "ProgressBar.font", "ScrollPane.font",
            "Viewport.font", "TabbedPane.font", "Table.font", "TableHeader.font",
            "ToolBar.font", "ToolTip.font", "Tree.font", "InternalFrame.titleFont",
            "TitledBorder.font"
        };
        for (String key : fontKeys) {
            UIManager.put(key, baseFont);
        }

        logger.info("Iniciando Sistema de Gestion de Ventas e Inventario - El Buen Precio");

        SwingUtilities.invokeLater(() -> {
            LoginView login = new LoginView();
            login.setVisible(true);
        });
    }
}
