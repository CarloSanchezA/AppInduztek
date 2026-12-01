package com.example.backend.service;

import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.model.Medicion;
import com.example.backend.repository.MedicionRepository;
import com.example.backend.repository.PruebaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MedicionService {

    private final MedicionRepository repository;
    private final PruebaRepository pruebaRepository;

    public MedicionService(MedicionRepository repository, PruebaRepository pruebaRepository) {
        this.repository = repository;
        this.pruebaRepository = pruebaRepository;
    }

    @Transactional(readOnly = true)
    public List<Medicion> findAll() {
        return repository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Medicion findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicion no encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<Medicion> findByPruebaUuid(String pruebaUuid) {
        return repository.findByPruebaUuidOrderByIdAsc(pruebaUuid);
    }

    @Transactional
    public Medicion create(Medicion data) {
        validarPrueba(data.getPruebaUuid());
        data.setId(null);
        asegurarUuid(data);
        normalizar(data);
        return repository.save(data);
    }

    @Transactional
    public Medicion update(Integer id, Medicion data) {
        Medicion actual = findById(id);
        validarPrueba(data.getPruebaUuid());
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

    /** Upsert usado por la sincronizacion (busca por uuid). */
    @Transactional
    public Medicion guardar(Medicion data) {
        validarPrueba(data.getPruebaUuid());

        Medicion actual = null;
        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual = repository.findByUuid(data.getUuid().trim()).orElse(null);
        }

        if (actual == null) {
            data.setId(null);
            asegurarUuid(data);
            normalizar(data);
            return repository.save(data);
        }

        copiarCampos(actual, data);
        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual.setUuid(data.getUuid().trim());
        }
        return repository.save(actual);
    }

    private void copiarCampos(Medicion destino, Medicion origen) {
        if (origen.getPruebaUuid() != null) destino.setPruebaUuid(origen.getPruebaUuid().trim());
        if (origen.getTipo() != null) destino.setTipo(origen.getTipo().trim());
        if (origen.getValor() != null) destino.setValor(origen.getValor());
        if (origen.getUnidad() != null) destino.setUnidad(origen.getUnidad().trim());
        if (origen.getObservaciones() != null) destino.setObservaciones(origen.getObservaciones().trim());
        destino.setFotoRuta(origen.getFotoRuta());
    }

    private void normalizar(Medicion m) {
        if (m.getPruebaUuid() != null) m.setPruebaUuid(m.getPruebaUuid().trim());
        if (m.getTipo() != null) m.setTipo(m.getTipo().trim());
        if (m.getUnidad() != null) m.setUnidad(m.getUnidad().trim());
        if (m.getObservaciones() == null) m.setObservaciones("");
        else m.setObservaciones(m.getObservaciones().trim());
    }

    private void validarPrueba(String pruebaUuid) {
        if (pruebaUuid == null || pruebaUuid.isBlank() || !pruebaRepository.existsByUuid(pruebaUuid.trim())) {
            throw new ResourceNotFoundException("Prueba no encontrada: " + pruebaUuid);
        }
    }

    private void asegurarUuid(Medicion m) {
        if (m.getUuid() == null || m.getUuid().isBlank()) {
            m.setUuid(UUID.randomUUID().toString());
        }
    }
}
