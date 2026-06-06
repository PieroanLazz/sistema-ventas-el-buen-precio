package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.InventarioController;
import com.elbuenprecio.sistema.controller.ProductoController;
import com.elbuenprecio.sistema.model.MovimientoInventario;
import com.elbuenprecio.sistema.model.Producto;
import com.elbuenprecio.sistema.model.TipoMovimiento;
import com.elbuenprecio.sistema.util.SesionActual;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class InventarioView extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(InventarioView.class);

    private final InventarioController inventarioController;
    private final ProductoController productoController;

    private JTable tablaInventario;
    private DefaultTableModel modelInventario;
    private JList<String> listaAlertas;
    private DefaultListModel<String> modelAlertas;
    private JTextField txtBuscar;
    private JComboBox<String> cmbFiltro;

    public InventarioView(InventarioController inventarioController, ProductoController productoController) {
        this.inventarioController = inventarioController;
        this.productoController = productoController;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = Estilo.crearTituloPagina("Control de Inventario");
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(Estilo.FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(6, 6, 6, 6);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelFiltros.setBackground(Estilo.BLANCO);
        panelFiltros.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(238, 238, 238), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        txtBuscar = new JTextField(18);
        Estilo.estilizarCampo(txtBuscar);
        JButton btnBuscar = Estilo.crearBotonPrimario("Buscar");
        cmbFiltro = new JComboBox<>(new String[]{"Todos", "Stock Bajo", "Stock Critico"});
        cmbFiltro.setFont(Estilo.FUENTE_CUERPO);
        JButton btnRefrescar = Estilo.crearBotonPrimario("Actualizar");

        panelFiltros.add(new JLabel("Buscar:"));
        panelFiltros.add(txtBuscar);
        panelFiltros.add(btnBuscar);
        panelFiltros.add(new JLabel("Filtro:"));
        panelFiltros.add(cmbFiltro);
        panelFiltros.add(btnRefrescar);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0.0;
        panelCentral.add(panelFiltros, gbc);

        modelInventario = new DefaultTableModel(new String[]{"ID", "Nombre", "Stock", "Stock Min.", "Estado", "Categoria"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaInventario = new JTable(modelInventario);
        Estilo.estilizarTabla(tablaInventario);

        tablaInventario.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    setOpaque(true);
                    switch (value.toString()) {
                        case "CRITICO" -> { setBackground(Estilo.PELIGRO); setForeground(Estilo.BLANCO); }
                        case "BAJO" -> { setBackground(Estilo.NARANJA); setForeground(Estilo.TEXTO); }
                        default -> { setBackground(Estilo.EXITO); setForeground(Estilo.BLANCO); }
                    }
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(Estilo.FUENTE_LABEL.deriveFont(Font.BOLD));
                } else {
                    setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                    setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                }
                return c;
            }
        });

        JScrollPane scrollInventario = Estilo.crearScrollPanel(tablaInventario);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.7;
        gbc.weighty = 1.0;
        panelCentral.add(scrollInventario, gbc);

        JPanel panelAlertas = Estilo.crearPanelSeccion("Alertas Criticas");

        modelAlertas = new DefaultListModel<>();
        listaAlertas = new JList<>(modelAlertas);
        listaAlertas.setFont(Estilo.FUENTE_LABEL);
        listaAlertas.setForeground(Estilo.PELIGRO);
        listaAlertas.setBackground(new Color(255, 245, 245));
        listaAlertas.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null && !value.toString().equals("No hay alertas criticas")) {
                    setIcon(UIManager.getIcon("OptionPane.warningIcon"));
                }
                return c;
            }
        });
        JScrollPane scrollAlertas = new JScrollPane(listaAlertas);
        scrollAlertas.setBorder(BorderFactory.createLineBorder(new Color(238, 238, 238), 1));
        panelAlertas.add(scrollAlertas, BorderLayout.CENTER);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 0.3;
        gbc.weighty = 1.0;
        panelCentral.add(panelAlertas, gbc);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelBotones.setBackground(Estilo.FONDO);

        JButton btnEntrada = Estilo.crearBotonExito("Registrar Entrada");
        JButton btnSalida = Estilo.crearBotonNaranja("Registrar Salida");
        JButton btnMerma = Estilo.crearBotonPeligro("Registrar Merma");

        panelBotones.add(btnEntrada);
        panelBotones.add(btnSalida);
        panelBotones.add(btnMerma);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weighty = 0.0;
        panelCentral.add(panelBotones, gbc);

        add(panelCentral, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> cargarDatos());
        txtBuscar.addActionListener(e -> cargarDatos());
        cmbFiltro.addActionListener(e -> cargarDatos());
        btnRefrescar.addActionListener(e -> cargarDatos());

        btnEntrada.addActionListener(e -> mostrarDialogoMovimiento(TipoMovimiento.ENTRADA));
        btnSalida.addActionListener(e -> mostrarDialogoMovimiento(TipoMovimiento.SALIDA));
        btnMerma.addActionListener(e -> mostrarDialogoMovimiento(TipoMovimiento.MERMA));
    }

    public void cargarDatos() {
        try {
            String filtro = (String) cmbFiltro.getSelectedItem();
            List<Producto> productos;

            if ("Stock Bajo".equals(filtro)) {
                productos = inventarioController.obtenerProductosStockBajo();
            } else if ("Stock Critico".equals(filtro)) {
                productos = inventarioController.verificarAlertas();
            } else {
                productos = productoController.listarTodos();
            }

            String busqueda = txtBuscar.getText().trim();
            if (!busqueda.isEmpty()) {
                productos = productos.stream()
                    .filter(p -> p.getNombre() != null && p.getNombre().toLowerCase().contains(busqueda.toLowerCase()))
                    .toList();
            }

            modelInventario.setRowCount(0);
            modelAlertas.clear();

            for (Producto p : productos) {
                modelInventario.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getStock(),
                    p.getStockMin(), p.getEstadoStock(),
                    p.getNombreCategoria()
                });
                if ("CRITICO".equals(p.getEstadoStock())) {
                    modelAlertas.addElement(p.getNombre() + " - Stock: " + p.getStock());
                }
            }

            if (modelAlertas.isEmpty()) {
                modelAlertas.addElement("No hay alertas criticas");
            }

        } catch (SQLException e) {
            logger.error("Error al cargar inventario: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al cargar inventario", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarDialogoMovimiento(TipoMovimiento tipo) {
        String titulo = switch (tipo) {
            case ENTRADA -> "Registrar Entrada de Stock";
            case SALIDA -> "Registrar Salida de Stock";
            case MERMA -> "Registrar Merma";
        };

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), titulo, true);
        dialog.getContentPane().setBackground(Estilo.BLANCO);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 14, 8, 14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtProducto = new JTextField(20);
        Estilo.estilizarCampo(txtProducto);
        JButton btnBuscarProducto = Estilo.crearBotonPrimario("Buscar");
        JTextField txtCantidad = new JTextField(10);
        Estilo.estilizarCampo(txtCantidad);
        JTextArea txtMotivo = new JTextArea(3, 20);
        txtMotivo.setFont(Estilo.FUENTE_CUERPO);
        txtMotivo.setLineWrap(true);
        txtMotivo.setBorder(BorderFactory.createCompoundBorder(
            new Estilo.BotonRedondeadoBorder(6, Estilo.BORDE),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JLabel lblProductoInfo = new JLabel("");
        lblProductoInfo.setFont(Estilo.FUENTE_LABEL);
        lblProductoInfo.setForeground(Estilo.TEXTO_SECUNDARIO);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Producto:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtProducto, gbc);
        gbc.gridx = 2;
        dialog.add(btnBuscarProducto, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 3;
        dialog.add(lblProductoInfo, gbc);

        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        dialog.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 1;
        dialog.add(txtCantidad, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(new JLabel("Motivo:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        dialog.add(new JScrollPane(txtMotivo), gbc);

        JButton btnGuardar = Estilo.crearBotonExito("Guardar");
        JButton btnCancelar = Estilo.crearBotonGris("Cancelar");
        JPanel panelBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        panelBtns.setBackground(Estilo.BLANCO);
        panelBtns.add(btnGuardar);
        panelBtns.add(btnCancelar);
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 3;
        dialog.add(panelBtns, gbc);

        final Producto[] productoSeleccionado = {null};

        btnBuscarProducto.addActionListener(e -> {
            try {
                String busqueda = txtProducto.getText().trim();
                List<Producto> resultados = productoController.buscarProductos(busqueda);
                if (resultados.size() == 1) {
                    productoSeleccionado[0] = resultados.get(0);
                    lblProductoInfo.setText("> " + productoSeleccionado[0].getNombre() + " (Stock: " + productoSeleccionado[0].getStock() + ")");
                } else if (resultados.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Producto no encontrado");
                } else {
                    String[] opciones = resultados.stream().map(Producto::getNombre).toArray(String[]::new);
                    String seleccion = (String) JOptionPane.showInputDialog(dialog, "Seleccione un producto:", "Productos", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
                    if (seleccion != null) {
                        productoSeleccionado[0] = resultados.stream().filter(p -> p.getNombre().equals(seleccion)).findFirst().orElse(null);
                        if (productoSeleccionado[0] != null) {
                            lblProductoInfo.setText("> " + productoSeleccionado[0].getNombre() + " (Stock: " + productoSeleccionado[0].getStock() + ")");
                        }
                    }
                }
            } catch (SQLException ex) {
                logger.error("Error al buscar producto: {}", ex.getMessage());
            }
        });

        btnGuardar.addActionListener(e -> {
            if (productoSeleccionado[0] == null) {
                JOptionPane.showMessageDialog(dialog, "Seleccione un producto", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                if (cantidad <= 0) {
                    JOptionPane.showMessageDialog(dialog, "La cantidad debe ser mayor a cero", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String motivo = txtMotivo.getText().trim();

                switch (tipo) {
                    case ENTRADA -> inventarioController.registrarEntradaStock(productoSeleccionado[0].getId(), cantidad, motivo, SesionActual.getIdUsuario());
                    case SALIDA -> inventarioController.registrarSalidaStock(productoSeleccionado[0].getId(), cantidad, motivo, SesionActual.getIdUsuario());
                    case MERMA -> inventarioController.registrarMerma(productoSeleccionado[0].getId(), cantidad, motivo, SesionActual.getIdUsuario());
                }

                JOptionPane.showMessageDialog(dialog, "Movimiento registrado exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                cargarDatos();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Ingrese una cantidad valida", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialog.dispose());

        dialog.setSize(520, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
