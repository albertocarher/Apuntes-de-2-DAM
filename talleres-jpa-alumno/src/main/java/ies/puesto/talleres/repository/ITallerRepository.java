package ies.puesto.talleres.repository;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

import java.util.List;
import java.util.Optional;

public interface ITallerRepository {
    /**
     * Lista todos los talleres.
     *
     * @return los talleres ordenados por ID ascendente, o una lista vacía
     */
    List<Taller> listar();

    /**
     * Busca un taller por su ID.
     *
     * @param id identificador positivo del taller
     * @return el taller, o vacío si no existe
     */
    Optional<Taller> buscarPorId(long id);

    /**
     * Da de alta un taller.
     *
     * @param datos los seis datos validados del taller
     * @return el ID generado por la base de datos
     */
    long crear(DatosTaller datos);

    /**
     * Sustituye los datos de un taller conservando su ID.
     *
     * @param id identificador positivo del taller
     * @param datos los seis datos validados del taller
     * @return el taller actualizado, o vacío si no existe
     */
    Optional<Taller> actualizar(long id, DatosTaller datos);

    /**
     * Elimina un taller.
     *
     * @param id identificador positivo del taller
     * @return {@code true} si se eliminó, {@code false} si no existía
     */
    boolean eliminar(long id);

    /**
     * Busca los talleres cuyo nombre contiene un texto.
     *
     * @param texto fragmento literal del nombre; distingue mayúsculas y tildes
     * @return las coincidencias ordenadas por ID ascendente, o una lista vacía
     */
    List<Taller> buscarPorNombre(String texto);

    /**
     * Busca talleres de una categoría que no superen una duración.
     *
     * @param categoria categoría exacta
     * @param maxMinutos duración máxima en minutos, incluida
     * @return las coincidencias ordenadas por duración e ID ascendentes, o una lista vacía
     */
    List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Busca el taller más barato que admite al grupo y cabe en el tiempo disponible.
     *
     * @param participantes número de personas del grupo
     * @param maxMinutos duración máxima en minutos, incluida
     * @return el taller de menor precio y, en caso de empate, de menor ID, o vacío si ninguno cumple
     */
    Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos);
}
