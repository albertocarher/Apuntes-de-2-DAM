package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJdbc;
import aula.tareas.mapper.TareaMapperJdbc;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJdbc")
public class TareaRepositoryJdbc implements ITareaRepository {
    private static final RowMapper<Tarea> FILA = (rs, numero) -> TareaMapperJdbc.toDomain(
            new TareaEntityJdbc(rs.getLong("id"), rs.getString("titulo")));

    private final JdbcTemplate jdbc;

    public TareaRepositoryJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Tarea> findAll() {
        return jdbc.query("SELECT id, titulo FROM tareas_jdbc ORDER BY id", FILA);
    }

    @Override
    public Optional<Tarea> findById(long id) {
        return jdbc.query("SELECT id, titulo FROM tareas_jdbc WHERE id = ?", FILA, id)
                .stream()
                .findFirst();
    }

    @Override
    public Tarea create(Tarea tarea) {
        TareaEntityJdbc entity = TareaMapperJdbc.toEntity(tarea);
        Long id = jdbc.queryForObject(
                "INSERT INTO tareas_jdbc (titulo) VALUES (?) RETURNING id",
                Long.class, entity.nombreTarea());
        return new Tarea(id, tarea.nombre());
    }

    @Override
    public Optional<Tarea> update(Tarea tarea) {
        TareaEntityJdbc entity = TareaMapperJdbc.toEntity(tarea);
        int filas = jdbc.update("UPDATE tareas_jdbc SET titulo = ? WHERE id = ?",
                entity.nombreTarea(), entity.idTarea());
        return filas == 0 ? Optional.empty() : Optional.of(tarea);
    }

    @Override
    public boolean delete(long id) {
        return jdbc.update("DELETE FROM tareas_jdbc WHERE id = ?", id) > 0;
    }
}
