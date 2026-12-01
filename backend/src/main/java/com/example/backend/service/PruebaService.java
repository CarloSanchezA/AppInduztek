package com.example.backend.service;

import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.model.Medicion;
import com.example.backend.model.Prueba;
import com.example.backend.repository.MedicionRepository;
import com.example.backend.repository.PruebaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PruebaService {

    private final PruebaRepository repository;
    private final MedicionRepository medicionRepository;

    public PruebaService(PruebaRepository repository, MedicionRepository medicionRepository) {
        this.repository = repository;
        this.medicionRepository = medicionRepository;
    }

    @Transactional(readOnly = true)
    public List<Prueba> findAll() {
        return repository.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public Prueba findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prueba no encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public List<Prueba> findByTecnico(String tecnico) {
        return repository.findByTecnicoResponsableIgnoreCaseOrderByIdDesc(tecnico.trim());
    }

    @Transactional(readOnly = true)
    public List<Prueba> findByEstado(String estado) {
        return repository.findByEstadoOrderByIdDesc(estado);
    }

    @Transactional(readOnly = true)
    public List<Medicion> mediciones(Integer id) {
        Prueba prueba = findById(id);
        return medicionRepository.findByPruebaUuidOrderByIdAsc(prueba.getUuid());
    }

    @Transactional
    public Prueba create(Prueba data) {
        data.setId(null);
        asegurarUuid(data);
        normalizar(data);
        return repository.save(data);
    }

    @Transactional
    public Prueba update(Integer id, Prueba data) {
        Prueba actual = findById(id);
        copiarCampos(actual, data);
        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual.setUuid(data.getUuid().trim());
        }
        return repository.save(actual);
    }

    @Transactional
    public Prueba cambiarEstado(Integer id, String estado) {
        Prueba actual = findById(id);
        actual.setEstado(estado.trim());
        return repository.save(actual);
    }

    @Transactional
    public void delete(Integer id) {
        Prueba actual = findById(id);
        medicionRepository.deleteByPruebaUuid(actual.getUuid());
        repository.delete(actual);
    }

    /** Upsert usado por la sincronizacion (busca por uuid). */
    @Transactional
    public Prueba guardar(Prueba data) {
        Prueba actual = null;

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

    private void copiarCampos(Prueba destino, Prueba origen) {
        destino.setCliente(texto(origen.getCliente(), destino.getCliente()));
        destino.setInstalacion(texto(origen.getInstalacion(), destino.getInstalacion()));
        destino.setUbicacion(texto(origen.getUbicacion(), destino.getUbicacion()));
        destino.setFecha(texto(origen.getFecha(), destino.getFecha()));
        destino.setHora(texto(origen.getHora(), destino.getHora()));
        destino.setTecnicoResponsable(texto(origen.getTecnicoResponsable(), destino.getTecnicoResponsable()));
        destino.setTipoEquipo(texto(origen.getTipoEquipo(), destino.getTipoEquipo()));
        destino.setCodigoEquipo(texto(origen.getCodigoEquipo(), destino.getCodigoEquipo()));
        destino.setMarcaEquipo(texto(origen.getMarcaEquipo(), destino.getMarcaEquipo()));
        destino.setModeloEquipo(texto(origen.getModeloEquipo(), destino.getModeloEquipo()));
        destino.setNumeroSerieEquipo(texto(origen.getNumeroSerieEquipo(), destino.getNumeroSerieEquipo()));
        destino.setObservaciones(texto(origen.getObservaciones(), destino.getObservaciones()));
        if (origen.getEstado() != null && !origen.getEstado().isBlank()) {
            destino.setEstado(origen.getEstado().trim());
        }
    }

    private void normalizar(Prueba p) {
        p.setCliente(texto(p.getCliente(), ""));
        p.setInstalacion(texto(p.getInstalacion(), ""));
        p.setUbicacion(texto(p.getUbicacion(), ""));
        p.setFecha(texto(p.getFecha(), ""));
        p.setHora(texto(p.getHora(), ""));
        p.setTecnicoResponsable(texto(p.getTecnicoResponsable(), ""));
        p.setTipoEquipo(texto(p.getTipoEquipo(), ""));
        p.setCodigoEquipo(texto(p.getCodigoEquipo(), ""));
        p.setMarcaEquipo(texto(p.getMarcaEquipo(), ""));
        p.setModeloEquipo(texto(p.getModeloEquipo(), ""));
        p.setNumeroSerieEquipo(texto(p.getNumeroSerieEquipo(), ""));
        p.setObservaciones(texto(p.getObservaciones(), ""));
        if (p.getEstado() == null || p.getEstado().isBlank()) {
            p.setEstado("Pendiente");
        } else {
            p.setEstado(p.getEstado().trim());
        }
    }

    private String texto(String valor, String porDefecto) {
        return valor == null ? porDefecto : valor.trim();
    }

    private void asegurarUuid(Prueba p) {
        if (p.getUuid() == null || p.getUuid().isBlank()) {
            p.setUuid(UUID.randomUUID().toString());
        }
    }
}
