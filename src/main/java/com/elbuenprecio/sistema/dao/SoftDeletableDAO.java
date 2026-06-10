package com.elbuenprecio.sistema.dao;

import java.sql.SQLException;

/**
 * Interfaz para eliminación lógica (soft delete).
 * Principio ISP: no todas las entidades necesitan eliminación lógica.
 *
 * @param <ID> Tipo del identificador
 */
public interface SoftDeletableDAO<ID> {

    boolean eliminarLogico(ID id) throws SQLException;
}
