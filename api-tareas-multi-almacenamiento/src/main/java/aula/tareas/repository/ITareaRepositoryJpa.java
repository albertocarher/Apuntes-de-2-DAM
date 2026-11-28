package aula.tareas.repository;

import aula.tareas.entity.TareaEntityOrm;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para la tabla {@code tareas_orm}.
 *
 * <p>Hereda de {@link JpaRepository} las operaciones CRUD. El primer parámetro de tipo
 * es la entidad gestionada ({@link TareaEntityOrm}) y el segundo el tipo de su
 * identificador ({@link Long}).</p>
 *
 * <ul>
 *   <li>{@code findAll()} devuelve una lista, vacía si no hay registros.</li>
 *   <li>{@code findById(id)} recibe el identificador y devuelve un {@code Optional},
 *       vacío si el ID no existe.</li>
 *   <li>{@code save(entidad)} recibe la entidad y devuelve la entidad guardada;
 *       en un alta incluye el ID generado.</li>
 *   <li>{@code existsById(id)} devuelve {@code false} si el ID no existe.</li>
 *   <li>{@code deleteById(id)} borra el registro y no devuelve nada; para saber si
 *       existía hay que consultar antes con {@code existsById(id)}.</li>
 * </ul>
 */
public interface ITareaRepositoryJpa extends JpaRepository<TareaEntityOrm, Long> {
}
