package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.ClienteController;
import com.elbuenprecio.sistema.controller.ProductoController;
import com.elbuenprecio.sistema.controller.VentaController;
import com.elbuenprecio.sistema.model.*;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class VentaView extends JPanel {

    private static final Logger logger = LoggerFactory.getLogger(VentaView.class);

    private final VentaController ventaController;
    private final ClienteController clienteController;
    private final ProductoController productoController;
    private final Runnable onVentaRegistrada;

    private Integer idClienteSeleccionado = null;
    private boolean clienteConfirmado = false;

    private JTextField txtBuscar;
    private JTable tablaResultados;
    private DefaultTableModel modelResultados;
    private JTable tablaCarrito;
    private DefaultTableModel modelCarrito;
    private JSpinner spnCantidad;
    private JComboBox<MetodoPago> cmbMetodoPago;
    private JLabel lblTotal;
    private JTextField txtClienteDni;
    private JLabel lblClienteNombre;
    private JLabel lblClienteInfo;
    private JPanel panelClienteConfirmado;

    public VentaView(VentaController ventaController, ClienteController clienteController, ProductoController productoController, Runnable onVentaRegistrada) {
        this.ventaController = ventaController;
        this.clienteController = clienteController;
        this.productoController = productoController;
        this.onVentaRegistrada = onVentaRegistrada;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitulo = Estilo.crearTituloPagina("Registro de Ventas (POS)");
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        panelPrincipal.setBackground(Estilo.FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(6, 6, 6, 6);

        JPanel panelBusqueda = Estilo.crearPanelSeccion("Busqueda de Productos");

        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelBuscar.setBackground(Estilo.BLANCO);
        txtBuscar = new JTextField(22);
        Estilo.estilizarCampo(txtBuscar);
        JButton btnBuscar = Estilo.crearBotonPrimario("Buscar");
        panelBuscar.add(new JLabel("Codigo/Nombre:"));
        panelBuscar.add(txtBuscar);
        panelBuscar.add(btnBuscar);
        panelBusqueda.add(panelBuscar, BorderLayout.NORTH);

        modelResultados = new DefaultTableModel(new String[]{"Codigo", "Nombre", "Precio Venta", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaResultados = new JTable(modelResultados);
        Estilo.estilizarTabla(tablaResultados);
        JScrollPane scrollResultados = Estilo.crearScrollPanel(tablaResultados);
        panelBusqueda.add(scrollResultados, BorderLayout.CENTER);

        JPanel panelAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelAgregar.setBackground(Estilo.BLANCO);
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spnCantidad.setFont(Estilo.FUENTE_CUERPO);
        ((JSpinner.DefaultEditor) spnCantidad.getEditor()).getTextField().setColumns(5);
        JButton btnAgregar = Estilo.crearBotonExito("Agregar al Carrito");
        panelAgregar.add(new JLabel("Cantidad:"));
        panelAgregar.add(spnCantidad);
        panelAgregar.add(btnAgregar);
        panelBusqueda.add(panelAgregar, BorderLayout.SOUTH);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.6; gbc.weighty = 1.0;
        panelPrincipal.add(panelBusqueda, gbc);

        JPanel panelCarritoPanel = Estilo.crearPanelSeccion("Carrito de Compras");

        modelCarrito = new DefaultTableModel(new String[]{"Producto", "Cantidad", "Precio Unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCarrito = new JTable(modelCarrito);
        Estilo.estilizarTabla(tablaCarrito);
        JScrollPane scrollCarrito = Estilo.crearScrollPanel(tablaCarrito);
        panelCarritoPanel.add(scrollCarrito, BorderLayout.CENTER);

        JPanel panelCarritoBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelCarritoBotones.setBackground(Estilo.BLANCO);
        JButton btnEliminar = Estilo.crearBotonNaranja("Eliminar del Carrito");
        JButton btnLimpiar = Estilo.crearBotonGris("Limpiar Carrito");
        panelCarritoBotones.add(btnEliminar);
        panelCarritoBotones.add(btnLimpiar);
        panelCarritoPanel.add(panelCarritoBotones, BorderLayout.SOUTH);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 0.4;
        panelPrincipal.add(panelCarritoPanel, gbc);

        JPanel panelInferior = Estilo.crearPanelSeccion("Finalizar Venta");
        panelInferior.setLayout(new BorderLayout(12, 8));

        JPanel panelIzquierdo = new JPanel(new GridBagLayout());
        panelIzquierdo.setOpaque(false);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 8, 4, 8);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.anchor = GridBagConstraints.WEST;

        gbc2.gridx = 0; gbc2.gridy = 0;
        JLabel lblDni = new JLabel("DNI:");
        lblDni.setFont(Estilo.FUENTE_LABEL);
        panelIzquierdo.add(lblDni, gbc2);
        txtClienteDni = new JTextField(10);
        Estilo.estilizarCampo(txtClienteDni);
        gbc2.gridx = 1;
        panelIzquierdo.add(txtClienteDni, gbc2);
        JButton btnBuscarCliente = Estilo.crearBotonPrimario("Buscar");
        gbc2.gridx = 2;
        panelIzquierdo.add(btnBuscarCliente, gbc2);

        lblClienteNombre = new JLabel(" ");
        lblClienteNombre.setFont(Estilo.FUENTE_CUERPO);
        lblClienteNombre.setForeground(Estilo.TEXTO_SECUNDARIO);
        gbc2.gridx = 3; gbc2.weightx = 1.0;
        panelIzquierdo.add(lblClienteNombre, gbc2);
        gbc2.weightx = 0;

        panelClienteConfirmado = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelClienteConfirmado.setBackground(new Color(232, 245, 233));
        panelClienteConfirmado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(165, 214, 167), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        panelClienteConfirmado.setVisible(false);
        lblClienteInfo = new JLabel("");
        lblClienteInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblClienteInfo.setForeground(new Color(27, 94, 32));
        JButton btnCambiarCliente = new JButton("Cambiar");
        btnCambiarCliente.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnCambiarCliente.setForeground(Estilo.PRIMARIO);
        btnCambiarCliente.setBorderPainted(false);
        btnCambiarCliente.setFocusPainted(false);
        btnCambiarCliente.setContentAreaFilled(false);
        btnCambiarCliente.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCambiarCliente.addActionListener(e -> limpiarCliente());
        panelClienteConfirmado.add(lblClienteInfo);
        panelClienteConfirmado.add(btnCambiarCliente);

        gbc2.gridx = 0; gbc2.gridy = 1;
        gbc2.gridwidth = 4;
        gbc2.insets = new Insets(2, 8, 4, 8);
        panelIzquierdo.add(panelClienteConfirmado, gbc2);

        gbc2.gridwidth = 1;
        gbc2.insets = new Insets(4, 8, 4, 8);
        gbc2.gridx = 0; gbc2.gridy = 2;
        JLabel lblMetodo = new JLabel("Pago:");
        lblMetodo.setFont(Estilo.FUENTE_LABEL);
        panelIzquierdo.add(lblMetodo, gbc2);
        cmbMetodoPago = new JComboBox<>(MetodoPago.values());
        cmbMetodoPago.setFont(Estilo.FUENTE_CUERPO);
        gbc2.gridx = 1; gbc2.gridwidth = 3;
        panelIzquierdo.add(cmbMetodoPago, gbc2);
        gbc2.gridwidth = 1;

        gbc2.gridx = 0; gbc2.gridy = 3;
        JLabel lblTotalText = new JLabel("Total:");
        lblTotalText.setFont(Estilo.FUENTE_SUBTITULO);
        panelIzquierdo.add(lblTotalText, gbc2);
        lblTotal = new JLabel("S/ 0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTotal.setForeground(Estilo.PRIMARIO);
        gbc2.gridx = 1; gbc2.gridwidth = 3;
        panelIzquierdo.add(lblTotal, gbc2);

        panelInferior.add(panelIzquierdo, BorderLayout.CENTER);

        JButton btnRegistrar = Estilo.crearBotonGrande("REGISTRAR\nVENTA", Estilo.EXITO, Estilo.EXITO_OSCURO, Estilo.BLANCO);
        btnRegistrar.setBorder(BorderFactory.createEmptyBorder(16, 36, 16, 36));
        JPanel panelBotonRegistrar = new JPanel(new BorderLayout());
        panelBotonRegistrar.setOpaque(false);
        panelBotonRegistrar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 8));
        panelBotonRegistrar.add(btnRegistrar, BorderLayout.CENTER);
        panelInferior.add(panelBotonRegistrar, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weighty = 0.0;
        panelPrincipal.add(panelInferior, gbc);

        add(panelPrincipal, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscarProductos());
        txtBuscar.addActionListener(e -> buscarProductos());
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        tablaResultados.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) agregarAlCarrito();
            }
        });
        btnEliminar.addActionListener(e -> eliminarDelCarrito());
        btnLimpiar.addActionListener(e -> limpiarCarrito());
        btnRegistrar.addActionListener(e -> registrarVenta());
        btnBuscarCliente.addActionListener(e -> buscarCliente());
        txtClienteDni.addActionListener(e -> buscarCliente());
    }

    private void buscarProductos() {
        String criterio = txtBuscar.getText().trim();
        try {
            List<Producto> productos = ventaController.buscarProductos(criterio);
            modelResultados.setRowCount(0);
            for (Producto p : productos) {
                modelResultados.addRow(new Object[]{
                    p.getId(), p.getNombre(),
                    "S/ " + p.getPrecioVenta(), p.getStock()
                });
            }
        } catch (SQLException e) {
            logger.error("Error al buscar productos: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al buscar productos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarAlCarrito() {
        int fila = tablaResultados.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla de resultados", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int idProducto = (int) modelResultados.getValueAt(fila, 0);
            String nombre = (String) modelResultados.getValueAt(fila, 1);
            String precioStr = ((String) modelResultados.getValueAt(fila, 2)).replace("S/ ", "").trim();
            BigDecimal precio = new BigDecimal(precioStr);
            int stock = (int) modelResultados.getValueAt(fila, 3);
            int cantidad = (int) spnCantidad.getValue();

            Producto p = new Producto();
            p.setId(idProducto);
            p.setNombre(nombre);
            p.setPrecioVenta(precio);
            p.setStock(stock);

            ventaController.agregarProductoACarrito(p, cantidad);
            actualizarCarrito();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void actualizarCarrito() {
        modelCarrito.setRowCount(0);
        java.util.List<DetalleVenta> carrito = ventaController.getCarrito();
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVenta d : carrito) {
            modelCarrito.addRow(new Object[]{
                d.getNombreProducto(), d.getCantidad(),
                "S/ " + d.getPrecioUnitario(), "S/ " + d.getSubtotal()
            });
            total = total.add(d.getSubtotal());
        }
        lblTotal.setText("S/ " + total);
    }

    private void eliminarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila >= 0) {
            ventaController.eliminarDelCarrito(fila);
            actualizarCarrito();
        }
    }

    private void limpiarCarrito() {
        ventaController.limpiarCarrito();
        actualizarCarrito();
    }

    private void buscarCliente() {
        String dni = txtClienteDni.getText().trim();
        if (dni.isEmpty()) {
            limpiarCliente();
            return;
        }

        try {
            Cliente c = clienteController.buscarPorDni(dni);
            if (c != null) {
                confirmarCliente(c);
            } else {
                int opcion = JOptionPane.showConfirmDialog(this,
                        "No se encontro ningun cliente con DNI: " + dni + "\n\nDesea registrar un nuevo cliente con este DNI?",
                        "Cliente no encontrado", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

                if (opcion == JOptionPane.YES_OPTION) {
                    ClienteFormDialog dialog = new ClienteFormDialog(
                            (Frame) SwingUtilities.getWindowAncestor(this), dni, clienteController);
                    dialog.setVisible(true);

                    if (dialog.fueGuardado()) {
                        Cliente nuevoCliente = clienteController.buscarPorDni(dni);
                        if (nuevoCliente != null) {
                            confirmarCliente(nuevoCliente);
                        }
                    } else {
                        lblClienteNombre.setText("Registro cancelado");
                        lblClienteNombre.setForeground(Estilo.PELIGRO);
                        panelClienteConfirmado.setVisible(false);
                        clienteConfirmado = false;
                        idClienteSeleccionado = null;
                        txtClienteDni.setEditable(true);
                        txtClienteDni.selectAll();
                        txtClienteDni.requestFocusInWindow();
                    }
                } else {
                    lblClienteNombre.setText("No encontrado");
                    lblClienteNombre.setForeground(Estilo.PELIGRO);
                    panelClienteConfirmado.setVisible(false);
                    clienteConfirmado = false;
                    idClienteSeleccionado = null;
                    txtClienteDni.setEditable(true);
                    txtClienteDni.selectAll();
                    txtClienteDni.requestFocusInWindow();
                }
            }
        } catch (SQLException e) {
            logger.error("Error al buscar cliente: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al buscar cliente: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmarCliente(Cliente c) {
        idClienteSeleccionado = c.getId();
        clienteConfirmado = true;

        txtClienteDni.setEditable(false);
        txtClienteDni.setBackground(new Color(232, 245, 233));

        lblClienteNombre.setText(c.getNombreCompleto());
        lblClienteNombre.setForeground(Estilo.EXITO);

        lblClienteInfo.setText("\u2713 " + c.getNombreCompleto() +
                (c.getTelefono() != null && !c.getTelefono().isEmpty() ? "  |  Tel: " + c.getTelefono() : "") +
                (c.getEmail() != null && !c.getEmail().isEmpty() ? "  |  " + c.getEmail() : ""));
        panelClienteConfirmado.setVisible(true);
    }

    private void limpiarCliente() {
        idClienteSeleccionado = null;
        clienteConfirmado = false;
        txtClienteDni.setText("");
        txtClienteDni.setEditable(true);
        txtClienteDni.setBackground(Estilo.BLANCO);
        lblClienteNombre.setText(" ");
        lblClienteNombre.setForeground(Estilo.TEXTO_SECUNDARIO);
        panelClienteConfirmado.setVisible(false);
        txtClienteDni.requestFocusInWindow();
    }

    private void registrarVenta() {
        if (ventaController.getCarrito().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito esta vacio", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dni = txtClienteDni.getText().trim();
        if (!dni.isEmpty() && !clienteConfirmado) {
            JOptionPane.showMessageDialog(this,
                "Debe buscar y confirmar el cliente antes de registrar la venta.\n\nSi el cliente no existe, registrelo primero.\nSi no desea asociar un cliente, deje el campo DNI vacio.",
                "Cliente no confirmado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder stockInsuficiente = new StringBuilder();
        for (var item : ventaController.getCarrito()) {
            try {
                Producto p = productoController.buscarPorId(item.getIdProducto());
                if (p != null && p.getStock() < item.getCantidad()) {
                    stockInsuficiente.append("- ").append(p.getNombre())
                        .append(": Stock actual ").append(p.getStock())
                        .append(", solicitado ").append(item.getCantidad()).append("\n");
                }
            } catch (Exception e) {
                logger.error("Error al verificar stock: {}", e.getMessage());
            }
        }

        if (stockInsuficiente.length() > 0) {
            JOptionPane.showMessageDialog(this, "Stock insuficiente:\n" + stockInsuficiente.toString(), "Error de Stock", JOptionPane.ERROR_MESSAGE);
            return;
        }

        MetodoPago metodo = (MetodoPago) cmbMetodoPago.getSelectedItem();
        Integer idCliente = clienteConfirmado ? idClienteSeleccionado : null;

        try {
            int idVenta = ventaController.registrarVenta(metodo, idCliente);
            JOptionPane.showMessageDialog(this, "Venta #" + idVenta + " registrada exitosamente", "Exito", JOptionPane.INFORMATION_MESSAGE);

            int respuesta = JOptionPane.showConfirmDialog(this, "Desea imprimir el comprobante?", "Comprobante", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                String ruta = ventaController.generarComprobante(idVenta);
                if (ruta != null) {
                    int abrir = JOptionPane.showConfirmDialog(this, "Comprobante generado exitosamente.\nDesea abrir el archivo?", "Comprobante", JOptionPane.YES_NO_OPTION);
                    if (abrir == JOptionPane.YES_OPTION) {
                        try {
                            Desktop.getDesktop().open(new java.io.File(ruta));
                        } catch (Exception ex) {
                            logger.error("Error al abrir comprobante: {}", ex.getMessage());
                        }
                    }
                }
            }

            limpiarCarrito();
            limpiarCliente();
            buscarProductos();
            if (onVentaRegistrada != null) onVentaRegistrada.run();
        } catch (Exception e) {
            logger.error("Error al registrar venta: {}", e.getMessage());
            JOptionPane.showMessageDialog(this, "Error al registrar venta: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cargarDatosIniciales() {
        try {
            List<Producto> productos = ventaController.buscarProductos("");
            modelResultados.setRowCount(0);
            for (Producto p : productos) {
                modelResultados.addRow(new Object[]{
                    p.getId(), p.getNombre(),
                    "S/ " + p.getPrecioVenta(), p.getStock()
                });
            }
        } catch (SQLException e) {
            logger.error("Error al cargar datos iniciales: {}", e.getMessage());
        }
    }
}
