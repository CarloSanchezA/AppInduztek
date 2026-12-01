package com.example.backend.repository;

import com.example.backend.model.Medicion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicionRepository extends JpaRepository<Medicion, Integer> {

    List<Medicion> findAllByOrderByIdAsc();

    List<Medicion> findByPruebaUuidOrderByIdAsc(String pruebaUuid);

    Optional<Medicion> findByUuid(String uuid);

    void deleteByPruebaUuid(String pruebaUuid);
}
