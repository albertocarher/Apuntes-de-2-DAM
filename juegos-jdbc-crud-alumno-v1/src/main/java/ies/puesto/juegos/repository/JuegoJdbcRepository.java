package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository("JuegoJdbcRepository")
public class JuegoJdbcRepository implements IJuegoRepository {
    private static final String COLUMNAS =
            "id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos";

    private static final RowMapper<Juego> FILA =
            (rs, numero) -> JuegoEntityMapper.toDomain(new JuegoRowMapper().mapRow(rs, numero));

    private final JdbcTemplate jdbc;

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Juego> listar() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos ORDER BY id ASC", FILA);
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        List<Juego> juegos = jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE id = ?", FILA, id);
        if (juegos.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(juegos.get(0));
    }

    @Override
    public long crear(DatosJuego datos) {
        KeyHolder claves = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, "
                            + "max_jugadores, duracion_minutos) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, datos.nombreSolicitado());
            ps.setString(2, datos.categoriaSolicitada());
            ps.setInt(3, datos.precioSolicitado());
            ps.setInt(4, datos.minJugadoresSolicitado());
            ps.setInt(5, datos.maxJugadoresSolicitado());
            ps.setInt(6, datos.duracionSolicitada());
            return ps;
        }, claves);
        Number clave = claves.getKey();
        if (clave == null) {
            throw new IllegalStateException();
        }
        return clave.longValue();
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        int filas = jdbc.update(
                "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, "
                        + "min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?",
                datos.nombreSolicitado(),
                datos.categoriaSolicitada(),
                datos.precioSolicitado(),
                datos.minJugadoresSolicitado(),
                datos.maxJugadoresSolicitado(),
                datos.duracionSolicitada(),
                id);
        if (filas == 0) {
            return Optional.empty();
        }
        return Optional.of(JuegoDominioMapper.aJuego(id, datos));
    }

    @Override
    public boolean eliminar(long id) {
        return jdbc.update("DELETE FROM juegos WHERE id = ?", id) > 0;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE instr(nombre, ?) > 0 ORDER BY id ASC",
                FILA, texto);
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE categoria = ? AND duracion_minutos <= ? "
                + "ORDER BY duracion_minutos ASC, id ASC", FILA, categoria, maxMinutos);
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        List<Juego> juegos = jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE min_jugadores <= ? "
                + "AND max_jugadores >= ? AND duracion_minutos <= ? "
                + "ORDER BY precio_centimos ASC, id ASC LIMIT 1", FILA, jugadores, jugadores, maxMinutos);
        if (juegos.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(juegos.get(0));
    }
}