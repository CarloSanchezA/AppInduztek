package com.example.backend.controller;

import com.example.backend.model.Medicion;
import com.example.backend.model.Prueba;
import com.example.backend.service.PruebaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pruebas")
public class PruebaController {

    private final PruebaService service;

    public PruebaController(PruebaService service) {
        this.service = service;
    }

    // GET /api/pruebas
    @GetMapping
    public List<Prueba> getAll() {
        return service.findAll();
    }

    // GET /api/pruebas/{id}
    @GetMapping("/{id}")
    public Prueba getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // GET /api/pruebas/tecnico/{tecnico}
    @GetMapping("/tecnico/{tecnico}")
    public List<Prueba> getByTecnico(@PathVariable String tecnico) {
        return service.findByTecnico(tecnico);
    }

    // GET /api/pruebas/estado/{estado}
    @GetMapping("/estado/{estado}")
    public List<Prueba> getByEstado(@PathVariable String estado) {
        return service.findByEstado(estado);
    }

    // GET /api/pruebas/{id}/mediciones
    @GetMapping("/{id}/mediciones")
    public List<Medicion> getMediciones(@PathVariable Integer id) {
        return service.mediciones(id);
    }

    // POST /api/pruebas
    @PostMapping
    public ResponseEntity<Prueba> create(@Valid @RequestBody Prueba prueba) {
        Prueba created = service.create(prueba);
        return ResponseEntity.created(URI.create("/api/pruebas/" + created.getId())).body(created);
    }

    // PUT /api/pruebas  (upsert por uuid, usado por la sincronizacion Android)
    @PutMapping
    public Prueba guardar(@Valid @RequestBody Prueba prueba) {
        return service.guardar(prueba);
    }

    // PUT /api/pruebas/{id}
    @PutMapping("/{id}")
    public Prueba update(@PathVariable Integer id, @Valid @RequestBody Prueba prueba) {
        return service.update(id, prueba);
    }

    // PUT /api/pruebas/{id}/estado?estado=Completada
    @PutMapping("/{id}/estado")
    public Prueba cambiarEstado(@PathVariable Integer id, @RequestParam String estado) {
        return service.cambiarEstado(id, estado);
    }

    // DELETE /api/pruebas/{id}  (elimina tambien sus mediciones)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}
