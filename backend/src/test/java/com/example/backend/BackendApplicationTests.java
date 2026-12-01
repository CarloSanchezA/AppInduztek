package com.example.backend;

import com.example.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de contexto con H2 en memoria (perfil "test").
 * No requiere MySQL instalado: valida entidades, repositorios y data.sql.
 */
@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void contextLoads() {
        assertNotNull(usuarioRepository);
    }

    @Test
    void creaElAdministradorInicial() {
        assertTrue(usuarioRepository.findByUsuarioIgnoreCase("admin").isPresent());
    }
}
