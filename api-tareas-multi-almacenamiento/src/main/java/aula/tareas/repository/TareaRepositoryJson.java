package aula.tareas.repository;

import aula.tareas.entity.TareaEntityJson;
import aula.tareas.mapper.TareaMapperJson;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryJson")
public class TareaRepositoryJson implements ITareaRepository {
    private final Path path;
    private final JsonMapper mapper;

    @Autowired
    public TareaRepositoryJson(JsonMapper mapper) {
        this(Path.of("data", "tarea.json"), mapper);
    }

    public TareaRepositoryJson(Path path, JsonMapper mapper) {
        this.path = path;
        this.mapper = mapper;
    }

    @Override
    public synchronized List<Tarea> findAll() {
        if (Files.notExists(path)) {
            return new ArrayList<>();
        }
        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            List<TareaEntityJson> entities = mapper.readValue(json,
                    new TypeReference<List<TareaEntityJson>>() {});
            return new ArrayList<>(entities.stream()
                    .map(TareaMapperJson::toDomain)
                    .toList());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + path, e);
        }
    }

    @Override
    public synchronized Optional<Tarea> findById(long id) {
        return findAll().stream()
                .filter(tarea -> tarea.identificador() == id)
                .findFirst();
    }

    @Override
    public synchronized Tarea create(Tarea tarea) {
        List<Tarea> tareas = findAll();
        long id = tareas.stream()
                .mapToLong(Tarea::identificador)
                .max()
                .orElse(0) + 1;
        Tarea nueva = new Tarea(id, tarea.nombre());
        tareas.add(nueva);
        saveAll(tareas);
        return nueva;
    }

    @Override
    public synchronized Optional<Tarea> update(Tarea tarea) {
        List<Tarea> tareas = findAll();
        for (int i = 0; i < tareas.size(); i++) {
            if (tareas.get(i).identificador().equals(tarea.identificador())) {
                tareas.set(i, tarea);
                saveAll(tareas);
                return Optional.of(tarea);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized boolean delete(long id) {
        List<Tarea> tareas = findAll();
        boolean eliminada = tareas.removeIf(tarea -> tarea.identificador() == id);
        if (eliminada) {
            saveAll(tareas);
        }
        return eliminada;
    }

    private void saveAll(List<Tarea> tareas) {
        List<TareaEntityJson> entities = tareas.stream()
                .map(TareaMapperJson::toEntity)
                .toList();
        try {
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(entities);
            Files.writeString(path, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + path, e);
        }
    }
}
