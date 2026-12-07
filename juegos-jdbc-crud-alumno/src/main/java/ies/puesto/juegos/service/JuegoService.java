package ies.puesto.juegos.service;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.repository.IJuegoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JuegoService implements IJuegoService {
    private final IJuegoRepository repository;

    public JuegoService(IJuegoRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Juego> listar() {
        return repository.listar();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        return repository.buscarPorId(id);
    }

    @Override
    public Juego crear(DatosJuego datos) {
        long id = repository.crear(datos);
        return JuegoDominioMapper.aJuego(id, datos);
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        return repository.actualizar(id, datos);
    }

    @Override
    public boolean eliminar(long id) {
        return repository.eliminar(id);
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return repository.buscarPorNombre(texto);
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return repository.buscarPorCategoriaYDuracion(categoria, maxMinutos);
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        return repository.buscarMasBaratoParaGrupo(jugadores, maxMinutos);
    }
}
