package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.mapper.TallerEntityMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TallerJpaRepository implements ITallerRepository {

    private final TallerSpringDataRepository entidades;

    public TallerJpaRepository(TallerSpringDataRepository entidades) {
        this.entidades = entidades;
    }

    @Override
    public List<Taller> listar() {
        List<Taller> talleres = new ArrayList<>();
        for (TallerEntity entidad : entidades.findAll(Sort.by("id"))) {
            talleres.add(TallerEntityMapper.toDomain(entidad));
        }
        return talleres;
    }

    @Override
    public Optional<Taller> buscarPorId(long id) {
        Optional<TallerEntity> entidad = entidades.findById(id);
        if (entidad.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(TallerEntityMapper.toDomain(entidad.get()));
    }

    @Override
    public long crear(DatosTaller datos) {
        TallerEntity entidad = entidades.save(TallerEntityMapper.toEntity(datos));
        return entidad.getId();
    }

    @Override
    @Transactional
    public Optional<Taller> actualizar(long id, DatosTaller datos) {
        Optional<TallerEntity> entidad = entidades.findById(id);
        if (entidad.isEmpty()) {
            return Optional.empty();
        }
        TallerEntityMapper.actualizarEntidad(entidad.get(), datos);
        return Optional.of(TallerEntityMapper.toDomain(entidad.get()));
    }

    @Override
    @Transactional
    public boolean eliminar(long id) {
        return entidades.eliminarPorId(id) == 1;
    }

    @Override
    public List<Taller> buscarPorNombre(String texto) {
        List<Taller> talleres = new ArrayList<>();
        for (TallerEntity entidad : entidades.buscarPorNombreLiteral(texto)) {
            talleres.add(TallerEntityMapper.toDomain(entidad));
        }
        return talleres;
    }

    @Override
    public List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        List<Taller> talleres = new ArrayList<>();
        for (TallerEntity entidad : entidades.buscarPorCategoriaYDuracion(categoria, maxMinutos)) {
            talleres.add(TallerEntityMapper.toDomain(entidad));
        }
        return talleres;
    }

    @Override
    public Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos) {
        List<TallerEntity> candidatos = entidades.buscarCandidatosParaGrupo(
                participantes, maxMinutos, PageRequest.of(0, 1));
        if (candidatos.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(TallerEntityMapper.toDomain(candidatos.get(0)));
    }
}
