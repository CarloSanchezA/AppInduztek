package com.example.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica por HTTP real el contrato que consume la app Android con Retrofit:
 * los PUT sin id (upsert por uuid), el login y las consultas por uuid.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = "server.port=18080"
)
@ActiveProfiles("test")
class ApiSincronizacionTests {

    private static final String BASE = "http://localhost:18080";
    private static final String JSON = "application/json";

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void elUpsertPorUuidNoDuplicaYElLoginFunciona() throws Exception {

        String uuid = UUID.randomUUID().toString();
        String usuario = "tecnico" + uuid.substring(0, 8);

        // 1. Subida inicial del telefono (PUT sin id)
        HttpResponse<String> alta = enviar("PUT", "/api/usuarios", """
                {"uuid":"%s","nombre":"Tecnico Prueba","usuario":"%s","clave":"Clave1234","rol":"Tecnico","activo":true}
                """.formatted(uuid, usuario));

        assertThat(alta.statusCode()).isEqualTo(200);
        assertThat(alta.body()).contains(uuid);

        // 2. Segunda subida del mismo uuid: debe actualizar, no duplicar
        HttpResponse<String> actualizacion = enviar("PUT", "/api/usuarios", """
                {"uuid":"%s","nombre":"Tecnico Actualizado","usuario":"%s","clave":"Clave1234","rol":"Tecnico","activo":true}
                """.formatted(uuid, usuario));

        assertThat(actualizacion.statusCode()).isEqualTo(200);
        assertThat(actualizacion.body()).contains("Tecnico Actualizado");

        String listado = enviar("GET", "/api/usuarios", null).body();
        assertThat(apariciones(listado, uuid)).isEqualTo(1);

        // 3. Login contra el backend
        HttpResponse<String> login = enviar("POST", "/api/usuarios/login", """
                {"usuario":"%s","clave":"Clave1234"}
                """.formatted(usuario));

        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(login.body()).contains(uuid);

        HttpResponse<String> loginMal = enviar("POST", "/api/usuarios/login", """
                {"usuario":"%s","clave":"incorrecta"}
                """.formatted(usuario));

        assertThat(loginMal.statusCode()).isEqualTo(401);
    }

    @Test
    void lasMedicionesSeEnlazanPorElUuidDeLaPrueba() throws Exception {

        String pruebaUuid = UUID.randomUUID().toString();
        String medicionUuid = UUID.randomUUID().toString();

        HttpResponse<String> prueba = enviar("PUT", "/api/pruebas", """
                {"uuid":"%s","cliente":"Cliente Demo","instalacion":"Planta 1","ubicacion":"Sala electrica",
                 "fecha":"2026-01-15","hora":"09:30","tecnicoResponsable":"Tecnico Demo",
                 "tipoEquipo":"Tablero","codigoEquipo":"EQ-01","marcaEquipo":"Marca","modeloEquipo":"Modelo",
                 "numeroSerieEquipo":"SN-01","observaciones":"","estado":"Pendiente"}
                """.formatted(pruebaUuid));

        assertThat(prueba.statusCode()).isEqualTo(200);
        assertThat(enviar("GET", "/api/pruebas/tecnico/Tecnico%20Demo", null).body())
                .contains(pruebaUuid);

        HttpResponse<String> medicion = enviar("PUT", "/api/mediciones", """
                {"uuid":"%s","pruebaUuid":"%s","tipo":"Voltaje","valor":220.5,"unidad":"V",
                 "observaciones":"","fotoRuta":null}
                """.formatted(medicionUuid, pruebaUuid));

        assertThat(medicion.statusCode()).isEqualTo(200);

        assertThat(enviar("GET", "/api/mediciones/prueba/" + pruebaUuid, null).body())
                .contains(medicionUuid);

        // Una medicion sin prueba valida debe rechazarse con 404
        HttpResponse<String> huerfana = enviar("PUT", "/api/mediciones", """
                {"uuid":"%s","pruebaUuid":"%s","tipo":"Voltaje","valor":1.0,"unidad":"V","observaciones":""}
                """.formatted(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(huerfana.statusCode()).isEqualTo(404);
    }

    @Test
    void losProtocolosSeSincronizanPorUuid() throws Exception {

        String uuid = UUID.randomUUID().toString();

        HttpResponse<String> alta = enviar("PUT", "/api/protocolos", """
                {"uuid":"%s","nombre":"Protocolo %s","descripcion":"Revision de tablero",
                 "fechaModificacion":"2026-01-15"}
                """.formatted(uuid, uuid.substring(0, 8)));

        assertThat(alta.statusCode()).isEqualTo(200);

        HttpResponse<String> actualizacion = enviar("PUT", "/api/protocolos", """
                {"uuid":"%s","nombre":"Protocolo %s","descripcion":"Revision completa",
                 "fechaModificacion":"2026-02-01"}
                """.formatted(uuid, uuid.substring(0, 8)));

        assertThat(actualizacion.statusCode()).isEqualTo(200);
        assertThat(actualizacion.body()).contains("Revision completa");

        assertThat(apariciones(enviar("GET", "/api/protocolos", null).body(), uuid)).isEqualTo(1);
    }

    private HttpResponse<String> enviar(String metodo, String ruta, String cuerpo)
            throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE + ruta));

        if (cuerpo == null) {
            builder.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", JSON)
                    .method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo, StandardCharsets.UTF_8));
        }

        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private int apariciones(String texto, String buscado) {
        int total = 0;
        int desde = 0;

        while ((desde = texto.indexOf(buscado, desde)) >= 0) {
            total++;
            desde += buscado.length();
        }

        return total;
    }
}
