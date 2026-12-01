package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.mapper.ResumenCategoriaRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JuegoJdbcRepository implements JuegoRepository {

    private static final String COLUMNAS =
            "id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos";

    private static final RowMapper<Juego> FILA =
            (rs, numero) -> JuegoEntityMapper.toDomain(new JuegoRowMapper().mapRow(rs, numero));

    private static final RowMapper<ResumenCategoria> RESUMEN = new ResumenCategoriaRowMapper();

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
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE id = ?", FILA, id)
                .stream().findFirst();
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, "
                            + "max_jugadores, duracion_minutos) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, juego.titulo());
            ps.setString(2, juego.genero());
            ps.setInt(3, juego.costeEnCentimos());
            ps.setInt(4, juego.jugadoresMinimos());
            ps.setInt(5, juego.jugadoresMaximos());
            ps.setInt(6, juego.minutosDePartida());
            return ps;
        }, keys);
        Number clave = keys.getKey();
        if (clave == null) {
            throw new IllegalStateException("SQLite no devolvió el identificador generado");
        }
        long id = clave.longValue();
        return new Juego(id, juego.titulo(), juego.genero(), juego.costeEnCentimos(),
                juego.jugadoresMinimos(), juego.jugadoresMaximos(), juego.minutosDePartida());
    }

    @Override
    public boolean actualizar(Juego juego) {
        int filas = jdbc.update(
                "UPDATE juegos SET nombre = ?, categoria = ?, precio_centimos = ?, "
                        + "min_jugadores = ?, max_jugadores = ?, duracion_minutos = ? WHERE id = ?",
                juego.getTitulo(), juego.getGenero(), juego.getCosteEnCentimos(),
                juego.getJugadoresMinimos(), juego.getJugadoresMaximos(),
                juego.getMinutosDePartida(), juego.getIdentificador());
        return filas > 0;
    }

    @Override
    public boolean eliminar(long id) {
        return jdbc.update("DELETE FROM juegos WHERE id = ?", id) > 0;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE nombre LIKE '%' || ? || '%' "
                + "ORDER BY nombre ASC, id ASC", FILA, texto);
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE precio_centimos BETWEEN ? AND ? "
                + "AND duracion_minutos <= ? ORDER BY precio_centimos ASC, id ASC",
                FILA, desde, hasta, maxMinutos);
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE min_jugadores <= ? "
                + "AND max_jugadores >= ? ORDER BY duracion_minutos ASC, id ASC",
                FILA, jugadores, jugadores);
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM juegos WHERE categoria = ? "
                + "ORDER BY duracion_minutos ASC, id ASC LIMIT 1", FILA, categoria)
                .stream().findFirst();
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        return jdbc.query("SELECT categoria AS categoria, COUNT(*) AS total_juegos FROM juegos "
                + "GROUP BY categoria HAVING COUNT(*) >= ? "
                + "ORDER BY total_juegos DESC, categoria ASC", RESUMEN, minimo);
    }
}
