package aula.tareas.repository;

import aula.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia de tareas, común a todas las tecnologías de almacenamiento.
 */
public interface ITareaRepository {

    /**
     * Recupera todas las tareas almacenadas.
     *
     * @return lista de tareas; vacía si no hay ninguna
     */
    List<Tarea> findAll();

    /**
     * Busca una tarea por su identificador.
     *
     * @param id identificador de la tarea
     * @return la tarea encontrada, o {@link Optional#empty()} si el ID no existe
     */
    Optional<Tarea> findById(long id);

    /**
     * Guarda una tarea nueva.
     *
     * @param tarea tarea a guardar, con identificador nulo
     * @return la tarea guardada, con el identificador asignado
     */
    Tarea create(Tarea tarea);

    /**
     * Actualiza una tarea existente.
     *
     * @param tarea tarea con el identificador a modificar y los nuevos datos
     * @return la tarea actualizada, o {@link Optional#empty()} si el ID no existe
     */
    Optional<Tarea> update(Tarea tarea);

    /**
     * Elimina una tarea por su identificador.
     *
     * @param id identificador de la tarea
     * @return {@code true} si se eliminó; {@code false} si el ID no existe
     */
    boolean delete(long id);
}
