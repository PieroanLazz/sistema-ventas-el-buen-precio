package com.elbuenprecio.sistema.view;

import com.elbuenprecio.sistema.controller.*;
import com.elbuenprecio.sistema.model.*;
import com.elbuenprecio.sistema.view.componentes.Estilo;
import com.elbuenprecio.sistema.view.componentes.MenuLateral;
import com.elbuenprecio.sistema.view.componentes.TarjetaKPI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardView extends JFrame {

    private static final Logger logger = LoggerFactory.getLogger(DashboardView.class);

    private final Usuario usuario;
    private final LoginController loginController;
    private final VentaController ventaController;
    private final InventarioController inventarioController;
    private final ProductoController productoController;
    private final ClienteController clienteController;
    private final ProveedorController proveedorController;
    private final ReporteController reporteController;

    private MenuLateral menuLateral;
    private JPanel panelContenido;
    private JPanel panelDashboard;
    private TarjetaKPI tarjetaVentas;
    private TarjetaKPI tarjetaStock;
    private TarjetaKPI tarjetaClientes;
    private JTable tablaUltimasVentas;
    private JTable tablaAlertas;
    private DefaultTableModel modelUltimasVentas;
    private DefaultTableModel modelAlertas;
    private Timer refrescarTimer;

    private VentaView ventaView;
    private InventarioView inventarioView;
    private ProductoView productoView;
    private ReporteView reporteView;
    private ClienteProveedorView clienteProveedorView;
    private CierreCajaView cierreCajaView;

    public DashboardView(Usuario usuario, LoginController loginController) {
        this.usuario = usuario;
        this.loginController = loginController;
        this.ventaController = new VentaController();
        this.inventarioController = new InventarioController();
        this.productoController = new ProductoController();
        this.clienteController = new ClienteController();
        this.proveedorController = new ProveedorController();
        this.reporteController = new ReporteController();

        inicializarComponentes();
        cargarDashboard();
        iniciarRefrescoAutomatico();
    }

    private void inicializarComponentes() {
        setTitle("El Buen Precio - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1366, 768));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.FONDO);

        menuLateral = new MenuLateral();
        add(menuLateral, BorderLayout.WEST);

        panelContenido = new JPanel(new CardLayout());
        panelContenido.setBackground(Estilo.FONDO);

        panelDashboard = crearPanelDashboard();
        panelContenido.add(panelDashboard, "dashboard");

        add(panelContenido, BorderLayout.CENTER);

        configurarMenuLateral();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (refrescarTimer != null) {
                    refrescarTimer.stop();
                }
            }
        });
    }

    private JPanel crearPanelDashboard() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(Estilo.FONDO);
        JLabel lblTitulo = new JLabel("Dashboard - Resumen del Dia");
        lblTitulo.setFont(Estilo.FUENTE_TITULO);
        lblTitulo.setForeground(Estilo.TEXTO);
        lblTitulo.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Estilo.PRIMARIO));
        JLabel lblFecha = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy")), SwingConstants.RIGHT);
        lblFecha.setFont(Estilo.FUENTE_LABEL);
        lblFecha.setForeground(Estilo.TEXTO_SECUNDARIO);
        panelTitulo.add(lblTitulo, BorderLayout.WEST);
        panelTitulo.add(lblFecha, BorderLayout.EAST);
        panel.add(panelTitulo, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout(16, 16));
        panelCentral.setBackground(Estilo.FONDO);

        JPanel panelKPIs = new JPanel(new GridLayout(1, 3, 20, 0));
        panelKPIs.setBackground(Estilo.FONDO);

        tarjetaVentas = new TarjetaKPI("Ventas del Dia", Estilo.PRIMARIO);
        tarjetaStock = new TarjetaKPI("Alertas de Stock", Estilo.PELIGRO);
        tarjetaClientes = new TarjetaKPI("Clientes Atendidos", Estilo.EXITO);

        panelKPIs.add(tarjetaVentas);
        panelKPIs.add(tarjetaStock);
        panelKPIs.add(tarjetaClientes);
        panelCentral.add(panelKPIs, BorderLayout.NORTH);

        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 16, 0));
        panelTablas.setBackground(Estilo.FONDO);

        modelUltimasVentas = new DefaultTableModel(new String[]{"Fecha", "Cliente", "Total", "Metodo Pago"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaUltimasVentas = new JTable(modelUltimasVentas);
        Estilo.estilizarTabla(tablaUltimasVentas);
        JScrollPane scrollVentas = Estilo.crearScrollPanel(tablaUltimasVentas);
        JPanel panelVentas = Estilo.crearPanelSeccion("Ultimas 10 Ventas");
        panelVentas.add(scrollVentas, BorderLayout.CENTER);
        panelTablas.add(panelVentas);

        modelAlertas = new DefaultTableModel(new String[]{"Producto", "Stock Actual", "Stock Minimo"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaAlertas = new JTable(modelAlertas);
        Estilo.estilizarTabla(tablaAlertas);
        JScrollPane scrollAlertas = Estilo.crearScrollPanel(tablaAlertas);
        JPanel panelAlertas = Estilo.crearPanelSeccion("Alertas de Stock");
        panelAlertas.add(scrollAlertas, BorderLayout.CENTER);
        panelTablas.add(panelAlertas);

        panelCentral.add(panelTablas, BorderLayout.CENTER);
        panel.add(panelCentral, BorderLayout.CENTER);

        return panel;
    }

    private void configurarMenuLateral() {
        menuLateral.agregarBotonMenu("Dashboard", "dashboard", this::mostrarDashboard);
        menuLateral.setAccionCerrarSesion(this::cerrarSesion);

        if (loginController.tienePermiso("ventas")) {
            menuLateral.agregarBotonMenu("Registro de Ventas", "ventas", () -> mostrarModulo("ventas"));
        }
        if (loginController.tienePermiso("clientes")) {
            menuLateral.agregarBotonMenu("Clientes", "clientes", () -> mostrarModulo("clientes"));
        }
        if (loginController.tienePermiso("cierre_caja")) {
            menuLateral.agregarBotonMenu("Cierre de Caja", "cierrecaja", () -> mostrarModulo("cierrecaja"));
        }
        if (loginController.tienePermiso("inventario")) {
            menuLateral.agregarBotonMenu("Inventario", "inventario", () -> mostrarModulo("inventario"));
        }
        if (loginController.tienePermiso("productos")) {
            menuLateral.agregarBotonMenu("Productos", "productos", () -> mostrarModulo("productos"));
        }
        if (loginController.tienePermiso("proveedores")) {
            menuLateral.agregarBotonMenu("Proveedores", "proveedores", () -> mostrarModulo("proveedores"));
        }
        if (loginController.tienePermiso("reportes")) {
            menuLateral.agregarBotonMenu("Reportes", "reportes", () -> mostrarModulo("reportes"));
        }

        menuLateral.activarDashboard();
    }

    private void mostrarDashboard() {
        CardLayout cl = (CardLayout) panelContenido.getLayout();
        cl.show(panelContenido, "dashboard");
        cargarDashboard();
    }

    private void mostrarModulo(String modulo) {
        CardLayout cl = (CardLayout) panelContenido.getLayout();
        String nombreComponente = modulo;

        switch (modulo) {
            case "ventas" -> {
                if (ventaView == null) {
                    ventaView = new VentaView(ventaController, clienteController, productoController, this::cargarDashboard);
                    panelContenido.add(ventaView, "ventas");
                }
                ventaView.cargarDatosIniciales();
            }
            case "inventario" -> {
                if (inventarioView == null) {
                    inventarioView = new InventarioView(inventarioController, productoController);
                    panelContenido.add(inventarioView, "inventario");
                }
                inventarioView.cargarDatos();
            }
            case "productos" -> {
                if (productoView == null) {
                    productoView = new ProductoView(productoController) {
                        @Override
                        public void onProductoCambiado() {
                            cargarDashboard();
                        }
                    };
                    panelContenido.add(productoView, "productos");
                }
                productoView.cargarDatos();
            }
            case "reportes" -> {
                if (reporteView == null) {
                    reporteView = new ReporteView(reporteController);
                    panelContenido.add(reporteView, "reportes");
                }
            }
            case "clientes" -> {
                if (clienteProveedorView == null) {
                    clienteProveedorView = new ClienteProveedorView(clienteController, proveedorController);
                    panelContenido.add(clienteProveedorView, "clientes");
                }
                clienteProveedorView.cargarDatos();
                clienteProveedorView.setSelectedTab(0);
            }
            case "cierrecaja" -> {
                if (cierreCajaView == null) {
                    cierreCajaView = new CierreCajaView(ventaController, usuario);
                    panelContenido.add(cierreCajaView, "cierrecaja");
                }
                cierreCajaView.cargarDatos();
            }
            case "proveedores" -> {
                if (clienteProveedorView == null) {
                    clienteProveedorView = new ClienteProveedorView(clienteController, proveedorController);
                    panelContenido.add(clienteProveedorView, "clientes");
                }
                clienteProveedorView.cargarDatos();
                clienteProveedorView.setSelectedTab(1);
                nombreComponente = "clientes";
            }
        }

        if (panelContenido.getComponentCount() > 0) {
            cl.show(panelContenido, nombreComponente);
        }
    }

    private void cargarDashboard() {
        try {
            int idUsuario = usuario.getId() != null ? usuario.getId() : 0;
            tarjetaVentas.setValorMoneda(0);
            try {
                var totals = ventaController.cerrarCajaDelDia(idUsuario, LocalDate.now());
                double totalGeneral = 0;
                for (Object[] t : totals) {
                    if (t[1] instanceof java.math.BigDecimal) {
                        totalGeneral += ((java.math.BigDecimal) t[1]).doubleValue();
                    }
                }
                tarjetaVentas.setValorMoneda(totalGeneral);
            } catch (Exception e) {
                logger.error("Error al cargar total de ventas: {}", e.getMessage());
            }

            var stockBajo = inventarioController.obtenerProductosStockBajo();
            tarjetaStock.setValor(stockBajo.size());
            tarjetaStock.setColorBase(stockBajo.isEmpty() ? Estilo.EXITO : Estilo.PELIGRO);

            try {
                int clientesHoy = 0;
                var ultimasVentasClientes = ventaController.obtenerUltimasVentas(50);
                clientesHoy = (int) ultimasVentasClientes.stream()
                    .filter(v -> v.getIdCliente() != null)
                    .map(Venta::getIdCliente)
                    .distinct()
                    .count();
                tarjetaClientes.setValor(String.valueOf(clientesHoy));
            } catch (Exception e) {
                logger.error("Error al cargar clientes atendidos: {}", e.getMessage());
                tarjetaClientes.setValor("0");
            }

            try {
                var ultimasVentas = ventaController.obtenerUltimasVentas(10);
                modelUltimasVentas.setRowCount(0);
                for (Venta v : ultimasVentas) {
                    modelUltimasVentas.addRow(new Object[]{
                        v.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                        v.getIdCliente() != null ? "Cliente #" + v.getIdCliente() : "General",
                        "S/ " + v.getTotal(),
                        v.getMetodoPago().name()
                    });
                }
            } catch (Exception e) {
                logger.error("Error al cargar ultimas ventas: {}", e.getMessage());
            }

            modelAlertas.setRowCount(0);
            for (Producto p : stockBajo) {
                modelAlertas.addRow(new Object[]{p.getNombre(), p.getStock(), p.getStockMin()});
            }

        } catch (Exception e) {
            logger.error("Error al cargar dashboard: {}", e.getMessage());
        }
    }

    private void iniciarRefrescoAutomatico() {
        refrescarTimer = new Timer(30000, e -> {
            if (panelDashboard.isVisible()) {
                cargarDashboard();
            }
        });
        refrescarTimer.start();
    }

    private void cerrarSesion() {
        refrescarTimer.stop();
        loginController.cerrarSesion();
        LoginView loginView = new LoginView();
        loginView.setVisible(true);
        dispose();
    }
}
