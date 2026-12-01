package com.example.backend.repository;

import com.example.backend.model.Prueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PruebaRepository extends JpaRepository<Prueba, Integer> {

    List<Prueba> findAllByOrderByIdDesc();

    List<Prueba> findByTecnicoResponsableIgnoreCaseOrderByIdDesc(String tecnicoResponsable);

    List<Prueba> findByEstadoOrderByIdDesc(String estado);

    Optional<Prueba> findByUuid(String uuid);

    boolean existsByUuid(String uuid);
}
