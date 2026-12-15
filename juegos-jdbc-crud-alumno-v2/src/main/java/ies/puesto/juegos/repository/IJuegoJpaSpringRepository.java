package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntityOrm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IJuegoJpaSpringRepository extends JpaRepository<JuegoEntityOrm, Long> {
    List<JuegoEntityOrm> findByNombre(String nombre);
}
