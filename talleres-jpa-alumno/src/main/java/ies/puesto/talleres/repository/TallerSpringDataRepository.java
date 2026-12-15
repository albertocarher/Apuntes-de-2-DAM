package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TallerSpringDataRepository extends JpaRepository<TallerEntity, Long> {

    // Sustituye estos métodos default por declaraciones con @Query y parámetros enlazados.
    default List<TallerEntity> buscarPorNombreLiteral(String texto) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default List<TallerEntity> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    default List<TallerEntity> buscarCandidatosParaGrupo(int participantes, int maxMinutos, Pageable pagina) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    // Declara la consulta de modificación con @Modifying.
    default int eliminarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
