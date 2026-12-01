package com.example.backend.service;

import com.example.backend.exception.ConflictException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.exception.UnauthorizedException;
import com.example.backend.model.Usuario;
import com.example.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return repository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public Usuario login(String usuario, String clave) {
        return repository.findByUsuarioIgnoreCaseAndClave(usuario.trim(), clave)
                .orElseThrow(() -> new UnauthorizedException("Usuario o contrasena incorrectos"));
    }

    @Transactional
    public Usuario create(Usuario data) {
        String nombreUsuario = data.getUsuario().trim();
        if (repository.existsByUsuarioIgnoreCase(nombreUsuario)) {
            throw new ConflictException("El nombre de usuario ya existe: " + nombreUsuario);
        }
        data.setId(null);
        data.setUsuario(nombreUsuario);
        asegurarUuid(data);
        normalizar(data);
        return repository.save(data);
    }

    @Transactional
    public Usuario update(Integer id, Usuario data) {
        Usuario actual = findById(id);
        String nombreUsuario = data.getUsuario().trim();
        if (repository.existsByUsuarioIgnoreCaseAndIdNot(nombreUsuario, id)) {
            throw new ConflictException("El nombre de usuario ya existe: " + nombreUsuario);
        }
        actual.setUsuario(nombreUsuario);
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
     * Upsert usado por la sincronizacion de la app Android.
     * Primero busca por uuid y, si no existe, por nombre de usuario.
     */
    @Transactional
    public Usuario guardar(Usuario data) {
        Usuario actual = null;

        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual = repository.findByUuid(data.getUuid().trim()).orElse(null);
        }
        if (actual == null && data.getUsuario() != null && !data.getUsuario().isBlank()) {
            actual = repository.findByUsuarioIgnoreCase(data.getUsuario().trim()).orElse(null);
        }

        if (actual == null) {
            data.setId(null);
            data.setUsuario(data.getUsuario().trim());
            asegurarUuid(data);
            normalizar(data);
            return repository.save(data);
        }

        actual.setUsuario(data.getUsuario().trim());
        copiarCampos(actual, data);
        if (data.getUuid() != null && !data.getUuid().isBlank()) {
            actual.setUuid(data.getUuid().trim());
        }
        return repository.save(actual);
    }

    private void copiarCampos(Usuario destino, Usuario origen) {
        if (origen.getNombre() != null) destino.setNombre(origen.getNombre().trim());
        if (origen.getClave() != null) destino.setClave(origen.getClave());
        if (origen.getRol() != null) destino.setRol(origen.getRol().trim());
        if (origen.getActivo() != null) destino.setActivo(origen.getActivo());
    }

    private void normalizar(Usuario u) {
        if (u.getNombre() != null) u.setNombre(u.getNombre().trim());
        if (u.getRol() != null) u.setRol(u.getRol().trim());
        if (u.getActivo() == null) u.setActivo(true);
    }

    private void asegurarUuid(Usuario u) {
        if (u.getUuid() == null || u.getUuid().isBlank()) {
            u.setUuid(UUID.randomUUID().toString());
        }
    }
}
