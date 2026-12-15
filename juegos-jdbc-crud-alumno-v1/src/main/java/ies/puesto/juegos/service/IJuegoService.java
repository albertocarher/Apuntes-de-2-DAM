package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

/**
 * Casos de uso del catálogo de juegos de mesa.
 * Es la capa intermedia entre el controlador y el repositorio: recibe datos ya validados,
 * delega la persistencia en {@code IJuegoRepository} y devuelve objetos de dominio.
 * Los resultados ausentes se expresan con listas vacías, {@link Optional#empty()} o {@code false},
 * nunca con excepciones.
 */
public interface IJuegoService {
    /**
     * Lista todos los juegos del catálogo.
     *
     * @return juegos ordenados por ID ascendente; lista vacía si el catálogo está vacío
     */
    List<Juego> listar();

    /**
     * Consulta un juego por su identificador.
     *
     * @param id identificador del juego
     * @return el juego, o {@link Optional#empty()} si no existe
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Guarda un juego nuevo. El ID lo genera SQLite y se usa para construir el juego devuelto.
     *
     * @param datos valores completos del juego
     * @return el juego guardado, con su ID generado
     */
    Juego crear(DatosJuego datos);

    /**
     * Sustituye los valores de un juego existente conservando su ID.
     *
     * @param id    identificador del juego que se actualiza
     * @param datos nuevos valores completos del juego
     * @return el juego actualizado, o {@link Optional#empty()} si no existe ningún juego con ese ID
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Elimina un juego.
     *
     * @param id identificador del juego
     * @return {@code true} si se eliminó el juego; {@code false} si no existía
     */
    boolean eliminar(long id);

    /**
     * Busca los juegos cuyo nombre contiene el texto como fragmento literal, distinguiendo mayúsculas,
     * minúsculas y tildes.
     *
     * @param texto fragmento que debe contener el nombre
     * @return juegos coincidentes ordenados por ID ascendente; lista vacía si ninguno coincide
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca los juegos de una categoría exacta con duración menor o igual que el máximo.
     *
     * @param categoria  categoría exacta
     * @param maxMinutos duración máxima en minutos, inclusive
     * @return juegos ordenados por duración ascendente y, en empate, por ID ascendente; lista vacía
     *         si ninguno coincide
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Obtiene el juego más barato que admite a un grupo y cuya duración no supera el máximo.
     * En caso de empate de precio gana el menor ID.
     *
     * @param jugadores  tamaño del grupo
     * @param maxMinutos duración máxima en minutos, inclusive
     * @return el juego elegido, o {@link Optional#empty()} si ningún juego cumple los filtros
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
