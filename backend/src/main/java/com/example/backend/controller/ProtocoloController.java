package com.example.backend.controller;

import com.example.backend.model.Protocolo;
import com.example.backend.service.ProtocoloService;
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
@RequestMapping("/api/protocolos")
public class ProtocoloController {

    private final ProtocoloService service;

    public ProtocoloController(ProtocoloService service) {
        this.service = service;
    }

    // GET /api/protocolos
    @GetMapping
    public List<Protocolo> getAll() {
        return service.findAll();
    }

    // GET /api/protocolos/{id}
    @GetMapping("/{id}")
    public Protocolo getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/protocolos
    @PostMapping
    public ResponseEntity<Protocolo> create(@Valid @RequestBody Protocolo protocolo) {
        Protocolo created = service.create(protocolo);
        return ResponseEntity.created(URI.create("/api/protocolos/" + created.getId())).body(created);
    }

    // PUT /api/protocolos  (upsert por uuid, usado por la sincronizacion Android)
    @PutMapping
    public Protocolo guardar(@Valid @RequestBody Protocolo protocolo) {
        return service.guardar(protocolo);
    }

    // PUT /api/protocolos/{id}
    @PutMapping("/{id}")
    public Protocolo update(@PathVariable Integer id, @Valid @RequestBody Protocolo protocolo) {
        return service.update(id, protocolo);
    }

    // DELETE /api/protocolos/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
