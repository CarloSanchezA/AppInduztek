package com.example.backend.controller;

import com.example.backend.model.LoginRequest;
import com.example.backend.model.Usuario;
import com.example.backend.service.UsuarioService;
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
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // GET /api/usuarios
    @GetMapping
    public List<Usuario> getAll() {
        return service.findAll();
    }

    // GET /api/usuarios/{id}
    @GetMapping("/{id}")
    public Usuario getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/usuarios
    @PostMapping
    public ResponseEntity<Usuario> create(@Valid @RequestBody Usuario usuario) {
        Usuario created = service.create(usuario);
        return ResponseEntity.created(URI.create("/api/usuarios/" + created.getId())).body(created);
    }

    // PUT /api/usuarios/{id}
    @PutMapping("/{id}")
    public Usuario update(@PathVariable Integer id, @Valid @RequestBody Usuario usuario) {
        return service.update(id, usuario);
    }

    // DELETE /api/usuarios/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    // POST /api/usuarios/login  { "usuario": "admin", "clave": "Admin1234" }
    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.usuario(), request.clave());
    }

    // PUT /api/usuarios  (upsert por uuid, usado por la sincronizacion Android)
    @PutMapping
    public Usuario guardar(@Valid @RequestBody Usuario usuario) {
        return service.guardar(usuario);
    }
}
