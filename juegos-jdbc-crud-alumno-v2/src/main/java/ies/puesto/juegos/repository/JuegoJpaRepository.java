package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntityOrm;
import ies.puesto.juegos.mapper.JuegoEntityOrmMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("juegoJpaRepository")
public class JuegoJpaRepository implements IJuegoRepository {

    private final IJuegoJpaSpringRepository JpaSpring;

    public JuegoJpaRepository(IJuegoJpaSpringRepository JpaSpring) {
        this.JpaSpring = JpaSpring;
    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntityOrm> listEntityOrm = JpaSpring.findAll();
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public long crear(DatosJuego datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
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
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
