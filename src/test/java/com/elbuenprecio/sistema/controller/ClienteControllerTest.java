package com.elbuenprecio.sistema.controller;

import com.elbuenprecio.sistema.dao.ClienteDAO;
import com.elbuenprecio.sistema.dao.DetalleVentaDAO;
import com.elbuenprecio.sistema.model.Cliente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ClienteControllerTest {

    private ClienteDAO clienteDAO;
    private DetalleVentaDAO detalleVentaDAO;
    private ClienteController clienteController;

    @BeforeEach
    void setup() {
        clienteDAO = Mockito.mock(ClienteDAO.class);
        detalleVentaDAO = Mockito.mock(DetalleVentaDAO.class);
        clienteController = new ClienteController(clienteDAO, detalleVentaDAO);
    }

    @Test
    public void testCrearClienteValido() throws SQLException {
        Cliente c = crearClienteValido();
        when(clienteDAO.buscarPorDni("12345678")).thenReturn(null);
        when(clienteDAO.crear(c)).thenReturn(true);

        assertDoesNotThrow(() -> clienteController.crearCliente(c));
        verify(clienteDAO).crear(c);
    }

    @Test
    public void testCrearClienteDniDuplicadoLanzaExcepcion() throws SQLException {
        Cliente c = crearClienteValido();
        Cliente existente = new Cliente();
        when(clienteDAO.buscarPorDni("12345678")).thenReturn(existente);

        assertThrows(IllegalArgumentException.class, () -> clienteController.crearCliente(c));
        verify(clienteDAO, never()).crear(any());
    }

    @Test
    public void testCrearClienteNullLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> clienteController.crearCliente(null));
    }

    private Cliente crearClienteValido() {
        Cliente c = new Cliente();
        c.setNombre("Juan");
        c.setApellido("Perez");
        c.setDni("12345678");
        return c;
    }
}
