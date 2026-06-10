package com.elbuenprecio.sistema.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz genérica compuesta para operaciones CRUD completas.
 * Compone ReadableDAO + WritableDAO + SoftDeletableDAO
 * siguiendo el Principio de Interface Segregation (ISP).
 *
 * @param <T>  Tipo de la entidad
 * @param <ID> Tipo del identificador (generalmente Integer)
 */
public interface CrudDAO<T, ID> extends ReadableDAO<T, ID>, WritableDAO<T>, SoftDeletableDAO<ID> {
}
