package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.entity.JuegoEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

public class JuegoJdbcRepository implements JuegoRepository {

    private static final RowMapper<Juego> FILA = (rs, numero) -> JuegoRowMapper.toDomain(
            new JuegoEntity(rs.getLong("id"), rs.getString("titulo")));

    private final JdbcTemplate jdbc;

    public JuegoJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Juego> listar() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Juego crear(NuevoJuego juego) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean actualizar(Juego juego) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
