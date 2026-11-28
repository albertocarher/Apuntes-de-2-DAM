package aula.tareas.repository;

import aula.tareas.entity.TareaEntityCsv;
import aula.tareas.mapper.TareaMapperCsv;
import aula.tareas.modelo.Tarea;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Qualifier("tareaRepositoryCsv")
public class TareaRepositoryCsv implements ITareaRepository {
    private final Path path;

    public TareaRepositoryCsv() {
        this(Path.of("data", "tarea.csv"));
    }

    public TareaRepositoryCsv(Path path) {
        this.path = path;
    }

    private static final CSVFormat ENTRADA = CSVFormat.DEFAULT.builder()
            .setHeader().setSkipHeaderRecord(true).get();
    private static final CSVFormat SALIDA = CSVFormat.DEFAULT.builder()
            .setHeader("id", "titulo").get();

    @Override
    public synchronized List<Tarea> findAll() {
        List<Tarea> tareas = new ArrayList<>();
        if (Files.notExists(path)) {
            return tareas;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            for (CSVRecord registro : ENTRADA.parse(reader)) {
                TareaEntityCsv entity = new TareaEntityCsv(
                        Long.valueOf(registro.get("id")), registro.get("titulo"));
                tareas.add(TareaMapperCsv.toDomain(entity));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + path, e);
        }
        return tareas;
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
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, SALIDA)) {
            for (Tarea tarea : tareas) {
                TareaEntityCsv entity = TareaMapperCsv.toEntity(tarea);
                printer.printRecord(entity.getIdTarea(), entity.getNombreTarea());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + path, e);
        }
    }
}
