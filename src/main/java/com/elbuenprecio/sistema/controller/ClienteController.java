package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.ClienteDAO;
import com.elbuenprecio.sistema.dao.DetalleVentaDAO;
import com.elbuenprecio.sistema.model.Cliente;
import com.elbuenprecio.sistema.model.DetalleVenta;
import com.elbuenprecio.sistema.util.Validador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador para la gestión de clientes.
 */
public class ClienteController {

    private static final Logger logger = LoggerFactory.getLogger(ClienteController.class);

    private final ClienteDAO clienteDAO;
    private final DetalleVentaDAO detalleVentaDAO;

    public ClienteController(ClienteDAO clienteDAO, DetalleVentaDAO detalleVentaDAO) {
        this.clienteDAO = clienteDAO;
        this.detalleVentaDAO = detalleVentaDAO;
    }

    public ClienteController() {
        this(new ClienteDAO(), new DetalleVentaDAO());
    }

    /**
     * Crea un nuevo cliente con validaciones.
     *
     * @param cliente Cliente a crear
     * @throws SQLException si ocurre un error
     */
    public void crearCliente(Cliente cliente) throws SQLException {
        validarCliente(cliente);

        if (clienteDAO.buscarPorDni(cliente.getDni()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con el DNI " + cliente.getDni());
        }

        clienteDAO.crear(cliente);
        logger.info("Cliente creado: {}", cliente.getNombreCompleto());
    }

    /**
     * Actualiza un cliente existente.
     */
    public void actualizarCliente(Cliente cliente) throws SQLException {
        validarCliente(cliente);
        clienteDAO.actualizar(cliente);
        logger.info("Cliente actualizado: {}", cliente.getNombreCompleto());
    }

    /**
     * Desactiva un cliente.
     */
    public void desactivarCliente(int idCliente) throws SQLException {
        clienteDAO.eliminarLogico(idCliente);
        logger.info("Cliente desactivado ID: {}", idCliente);
    }

    /**
     * Busca un cliente por ID.
     */
    public Cliente buscarPorId(int id) throws SQLException {
        return clienteDAO.buscarPorId(id);
    }

    /**
     * Busca un cliente por DNI.
     */
    public Cliente buscarPorDni(String dni) throws SQLException {
        return clienteDAO.buscarPorDni(dni);
    }

    /**
     * Busca clientes por nombre.
     */
    public List<Cliente> buscarPorNombre(String nombre) throws SQLException {
        return clienteDAO.buscarPorNombre(nombre);
    }

    /**
     * Lista todos los clientes activos.
     */
    public List<Cliente> listarTodos() throws SQLException {
        return clienteDAO.listarTodos();
    }

    /**
     * Obtiene el historial de compras de un cliente.
     *
     * @param idCliente ID del cliente
     * @return Lista de detalles de compras
     * @throws SQLException si ocurre un error
     */
    public List<DetalleVenta> obtenerHistorialCompras(int idCliente) throws SQLException {
        return detalleVentaDAO.listarHistorialCliente(idCliente);
    }

    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser null");
        }
        Validador.esCampoVacio(cliente.getNombre());
        Validador.esCampoVacio(cliente.getApellido());
        Validador.esDniValido(cliente.getDni());
        if (cliente.getEmail() != null && !cliente.getEmail().trim().isEmpty()) {
            Validador.esEmailValido(cliente.getEmail());
        }
    }
}
