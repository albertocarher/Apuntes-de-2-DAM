package aula.tareas.mapper;

import aula.tareas.api.TareaRequest;
import aula.tareas.modelo.Tarea;

public final class TareaMapperServicio {
    private TareaMapperServicio() {}

    public static Tarea toDomain(TareaRequest request) {
        // El ID del cuerpo se ignora en el alta.
        return new Tarea(null, request.titulo());
    }

    public static Tarea toDomain(long id, TareaRequest request) {
        // Manda el ID de la URL, no el del cuerpo.
        return new Tarea(id, request.titulo());
    }
}
