package com.example.backend.controller;

import com.example.backend.model.Medicion;
import com.example.backend.service.MedicionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/mediciones")
public class MedicionController {

    private final MedicionService service;

    public MedicionController(MedicionService service) {
        this.service = service;
    }

    // GET /api/mediciones
    @GetMapping
    public List<Medicion> getAll() {
        return service.findAll();
    }

    // GET /api/mediciones/{id}
    @GetMapping("/{id}")
    public Medicion getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // GET /api/mediciones/prueba/{pruebaUuid}
    @GetMapping("/prueba/{pruebaUuid}")
    public List<Medicion> getByPrueba(@PathVariable String pruebaUuid) {
        return service.findByPruebaUuid(pruebaUuid);
    }

    // POST /api/mediciones
    @PostMapping
    public ResponseEntity<Medicion> create(@Valid @RequestBody Medicion medicion) {
        Medicion created = service.create(medicion);
        return ResponseEntity.created(URI.create("/api/mediciones/" + created.getId())).body(created);
    }

    // PUT /api/mediciones  (upsert por uuid, usado por la sincronizacion Android)
    @PutMapping
    public Medicion guardar(@Valid @RequestBody Medicion medicion) {
        return service.guardar(medicion);
    }

    // PUT /api/mediciones/{id}
    @PutMapping("/{id}")
    public Medicion update(@PathVariable Integer id, @Valid @RequestBody Medicion medicion) {
        return service.update(id, medicion);
    }

    // DELETE /api/mediciones/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
