package com.elbuenprecio.sistema.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz para operaciones de solo lectura.
 * Principio ISP: las entidades que solo necesitan lectura
 * no son forzadas a implementar escritura ni eliminación.
 *
 * @param <T>  Tipo de la entidad
 * @param <ID> Tipo del identificador
 */
public interface ReadableDAO<T, ID> {

    T buscarPorId(ID id) throws SQLException;

    List<T> listarTodos() throws SQLException;
}
