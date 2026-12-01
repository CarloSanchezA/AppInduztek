package com.example.backend.service;

import com.example.backend.exception.ConflictException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.model.Protocolo;
import com.example.backend.repository.ProtocoloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProtocoloService {

    private final ProtocoloRepository repository;

    public ProtocoloService(ProtocoloRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Protocolo> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Protocolo findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Protocolo no encontrado: " + id));
    }

    @Transactional
    public Protocolo create(Protocolo data) {
        String nombre = data.getNombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe el protocolo: " + nombre);
        }
        data.setId(null);
        data.setNombre(nombre);
        asegurarUuid(data);
        normalizar(data);
        return repository.save(data);
    }

    @Transactional
    public Protocolo update(Integer id, Protocolo data) {
        Protocolo actual = findById(id);
        String nombre = data.getNombre().trim();
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe el protocolo: " + nombre);
        }
        actual.setNombre(nombre);
        copiarCampos(actual, data);
        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual.setUuid(data.getUuid().trim());
        }
        return repository.save(actual);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    /**
     * Upsert usado por la sincronizacion.
     * Busca por uuid y, si no existe, por nombre (para no duplicar).
     */
    @Transactional
    public Protocolo guardar(Protocolo data) {
        Protocolo actual = null;

        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual = repository.findByUuid(data.getUuid().trim()).orElse(null);
        }
        if (actual == null && data.getNombre() != null && !data.getNombre().isBlank()) {
            actual = repository.findByNombreIgnoreCase(data.getNombre().trim()).orElse(null);
        }

        if (actual == null) {
            data.setId(null);
            data.setNombre(data.getNombre().trim());
            asegurarUuid(data);
            normalizar(data);
            return repository.save(data);
        }

        actual.setNombre(data.getNombre().trim());
        copiarCampos(actual, data);
        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual.setUuid(data.getUuid().trim());
        }
        return repository.save(actual);
    }

    private void copiarCampos(Protocolo destino, Protocolo origen) {
        if (origen.getDescripcion() != null) destino.setDescripcion(origen.getDescripcion().trim());
        if (origen.getFechaModificacion() != null) {
            destino.setFechaModificacion(origen.getFechaModificacion().trim());
        }
    }

    private void normalizar(Protocolo p) {
        if (p.getDescripcion() != null) p.setDescripcion(p.getDescripcion().trim());
        if (p.getFechaModificacion() != null) {
            p.setFechaModificacion(p.getFechaModificacion().trim());
        }
    }

    private void asegurarUuid(Protocolo p) {
        if (p.getUuid() == null || p.getUuid().isBlank()) {
            p.setUuid(UUID.randomUUID().toString());
        }
    }
}
