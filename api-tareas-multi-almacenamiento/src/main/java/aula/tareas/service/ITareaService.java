package aula.tareas.service;

import aula.tareas.api.TareaRequest;
import aula.tareas.modelo.Tarea;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones sobre tareas, comunes a todas las tecnologías de almacenamiento.
 */
public interface ITareaService {
    /**
     * Recupera todas las tareas.
     *
     * @return lista de tareas; vacía si no hay ninguna
     */
    List<Tarea> listar();

    /**
     * Busca una tarea por su identificador.
     *
     * @param id identificador de la tarea
     * @return la tarea encontrada, o {@link Optional#empty()} si el ID no existe
     */
    Optional<Tarea> buscar(long id);

    /**
     * Crea una tarea. El identificador del cuerpo se ignora.
     *
     * @param request datos de la tarea nueva
     * @return la tarea guardada, con su identificador
     */
    Tarea crear(TareaRequest request);

    /**
     * Actualiza el título de una tarea existente.
     *
     * @param id      identificador de la tarea, tomado de la URL
     * @param request nuevos datos; su identificador se ignora
     * @return la tarea actualizada, o {@link Optional#empty()} si el ID no existe
     */
    Optional<Tarea> actualizar(long id, TareaRequest request);

    /**
     * Elimina una tarea.
     *
     * @param id identificador de la tarea
     * @return {@code true} si se eliminó; {@code false} si el ID no existe
     */
    boolean eliminar(long id);
}
