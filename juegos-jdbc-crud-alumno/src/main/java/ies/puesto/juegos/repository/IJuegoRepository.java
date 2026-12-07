package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a los datos del catálogo de juegos almacenado en SQLite.
 * Es responsable de leer y escribir en la tabla {@code juegos}. El filtrado, la ordenación,
 * los desempates y el límite de filas se resuelven en SQL, y los valores de entrada se enlazan
 * como parámetros. No aplica reglas de negocio ni validaciones de entrada.
 */
public interface IJuegoRepository {
    /**
     * Obtiene todos los juegos del catálogo.
     *
     * @return lista de juegos ordenada por ID ascendente; lista vacía si el catálogo no tiene juegos
     */
    List<Juego> listar();

    /**
     * Obtiene un juego por su identificador.
     *
     * @param id identificador del juego
     * @return el juego, o {@link Optional#empty()} si no existe ninguna fila con ese ID
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Inserta un juego nuevo. El identificador lo genera SQLite.
     *
     * @param datos valores del juego que se va a guardar
     * @return el ID generado por SQLite para la fila insertada
     */
    long crear(DatosJuego datos);

    /**
     * Sustituye los seis valores de un juego existente conservando su ID.
     *
     * @param id    identificador del juego que se actualiza
     * @param datos nuevos valores completos del juego
     * @return el juego actualizado, o {@link Optional#empty()} si no existe ninguna fila con ese ID
     *         (en ese caso no se modifica nada)
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Elimina un juego por su identificador.
     *
     * @param id identificador del juego
     * @return {@code true} si se eliminó una fila; {@code false} si no existía ningún juego con ese ID
     */
    boolean eliminar(long id);

    /**
     * Busca los juegos cuyo nombre contiene el texto como fragmento literal en cualquier posición.
     * La comparación distingue mayúsculas, minúsculas y tildes, y {@code %} y {@code _} se tratan
     * como caracteres normales.
     *
     * @param texto fragmento que debe contener el nombre
     * @return juegos coincidentes ordenados por ID ascendente; lista vacía si ninguno coincide
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca los juegos de una categoría exacta cuya duración sea menor o igual que el máximo indicado
     * (límite inclusivo).
     *
     * @param categoria  categoría exacta
     * @param maxMinutos duración máxima en minutos, inclusive
     * @return juegos coincidentes ordenados por duración ascendente y, en caso de empate, por ID
     *         ascendente; lista vacía si ninguno coincide
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Obtiene el juego de menor precio que admite a un grupo y dura como máximo el tiempo indicado.
     * Un juego admite al grupo si {@code minJugadores <= jugadores <= maxJugadores}. En caso de empate
     * de precio gana el menor ID. La consulta entrega como máximo una fila.
     *
     * @param jugadores  tamaño del grupo
     * @param maxMinutos duración máxima en minutos, inclusive
     * @return el juego elegido, o {@link Optional#empty()} si ningún juego cumple los filtros
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
