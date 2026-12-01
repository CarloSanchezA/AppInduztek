package com.example.backend.repository;

import com.example.backend.model.Protocolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProtocoloRepository extends JpaRepository<Protocolo, Integer> {

    List<Protocolo> findAllByOrderByNombreAsc();

    Optional<Protocolo> findByUuid(String uuid);

    Optional<Protocolo> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Integer id);
}
