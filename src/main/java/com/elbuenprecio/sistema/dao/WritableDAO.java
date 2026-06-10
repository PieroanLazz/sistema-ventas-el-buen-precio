package com.elbuenprecio.sistema.dao;

import java.sql.SQLException;

/**
 * Interfaz para operaciones de escritura (creación y actualización).
 * Principio ISP: las entidades que solo necesitan escritura
 * no son forzadas a implementar lectura ni eliminación.
 *
 * @param <T> Tipo de la entidad
 */
public interface WritableDAO<T> {

    boolean crear(T entidad) throws SQLException;

    boolean actualizar(T entidad) throws SQLException;
}
