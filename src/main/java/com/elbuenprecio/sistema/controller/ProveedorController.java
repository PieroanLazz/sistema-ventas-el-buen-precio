package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.ProveedorDAO;
import com.elbuenprecio.sistema.model.Proveedor;
import com.elbuenprecio.sistema.util.Validador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador para la gestión de proveedores.
 */
public class ProveedorController {

    private static final Logger logger = LoggerFactory.getLogger(ProveedorController.class);

    private final ProveedorDAO proveedorDAO;

    public ProveedorController(ProveedorDAO proveedorDAO) {
        this.proveedorDAO = proveedorDAO;
    }

    public ProveedorController() {
        this(new ProveedorDAO());
    }

    /**
     * Crea un nuevo proveedor con validaciones.
     */
    public void crearProveedor(Proveedor proveedor) throws SQLException {
        validarProveedor(proveedor);

        if (proveedorDAO.buscarPorRuc(proveedor.getRuc()) != null) {
            throw new IllegalArgumentException("Ya existe un proveedor con el RUC " + proveedor.getRuc());
        }

        proveedorDAO.crear(proveedor);
        logger.info("Proveedor creado: {}", proveedor.getRazonSocial());
    }

    /**
     * Actualiza un proveedor existente.
     */
    public void actualizarProveedor(Proveedor proveedor) throws SQLException {
        validarProveedor(proveedor);
        proveedorDAO.actualizar(proveedor);
        logger.info("Proveedor actualizado: {}", proveedor.getRazonSocial());
    }

    /**
     * Desactiva un proveedor.
     */
    public void desactivarProveedor(int idProveedor) throws SQLException {
        proveedorDAO.eliminarLogico(idProveedor);
        logger.info("Proveedor desactivado ID: {}", idProveedor);
    }

    /**
     * Busca un proveedor por ID.
     */
    public Proveedor buscarPorId(int id) throws SQLException {
        return proveedorDAO.buscarPorId(id);
    }

    /**
     * Lista todos los proveedores activos.
     */
    public List<Proveedor> listarTodos() throws SQLException {
        return proveedorDAO.listarTodos();
    }

    private void validarProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor no puede ser null");
        }
        Validador.esCampoVacio(proveedor.getRazonSocial());
        Validador.esRucValido(proveedor.getRuc());
        if (proveedor.getEmail() != null && !proveedor.getEmail().trim().isEmpty()) {
            Validador.esEmailValido(proveedor.getEmail());
        }
    }
}
