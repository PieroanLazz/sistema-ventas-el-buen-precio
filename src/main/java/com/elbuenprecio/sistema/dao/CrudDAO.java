package com.elbuenprecio.sistema.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz genérica para operaciones CRUD básicas.
 *
 * @param <T>  Tipo de la entidad
 * @param <ID> Tipo del identificador (generalmente Integer)
 */
public interface CrudDAO<T, ID> {

    /**
     * Crea un nuevo registro en la base de datos.
     *
     * @param entidad Entidad a crear
     * @return true si se creó correctamente
     * @throws SQLException si ocurre un error de base de datos
     */
    boolean crear(T entidad) throws SQLException;

    /**
     * Actualiza un registro existente en la base de datos.
     *
     * @param entidad Entidad con los datos actualizados
     * @return true si se actualizó correctamente
     * @throws SQLException si ocurre un error de base de datos
     */
    boolean actualizar(T entidad) throws SQLException;

    /**
     * Realiza una eliminación lógica del registro (activo = false).
     *
     * @param id Identificador del registro
     * @return true si se eliminó lógicamente
     * @throws SQLException si ocurre un error de base de datos
     */
    boolean eliminarLogico(ID id) throws SQLException;

    /**
     * Busca un registro por su identificador.
     *
     * @param id Identificador del registro
     * @return La entidad encontrada o null si no existe
     * @throws SQLException si ocurre un error de base de datos
     */
    T buscarPorId(ID id) throws SQLException;

    /**
     * Lista todos los registros activos.
     *
     * @return Lista de entidades
     * @throws SQLException si ocurre un error de base de datos
     */
    List<T> listarTodos() throws SQLException;
}
