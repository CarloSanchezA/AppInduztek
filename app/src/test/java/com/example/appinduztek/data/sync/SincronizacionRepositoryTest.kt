package com.example.appinduztek.data.sync

import com.example.appinduztek.data.MedicionEntity
import com.example.appinduztek.data.MedicionRepository
import com.example.appinduztek.data.ProtocoloEntity
import com.example.appinduztek.data.ProtocoloRepository
import com.example.appinduztek.data.PruebaEntity
import com.example.appinduztek.data.PruebaRepository
import com.example.appinduztek.data.UsuarioEntity
import com.example.appinduztek.data.UsuarioRepository
import com.example.appinduztek.data.remote.MedicionDto
import com.example.appinduztek.data.remote.ProtocoloDto
import com.example.appinduztek.data.remote.PruebaDto
import com.example.appinduztek.data.remote.UsuarioDto
import com.example.appinduztek.fakes.FakeApiService
import com.example.appinduztek.fakes.FakeMedicionDao
import com.example.appinduztek.fakes.FakeProtocoloDao
import com.example.appinduztek.fakes.FakePruebaDao
import com.example.appinduztek.fakes.FakeUsuarioDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * PRUEBA DE CORRUTINAS 1 (para el companero): sincronizacion con el backend.
 *
 * Que demuestra:
 *  - runTest como forma de probar funciones suspend sin esperas reales.
 *  - Los DAO y el ApiService se reemplazan por dobles en memoria: el test no
 *    necesita MySQL, ni el backend corriendo, ni un telefono.
 *  - El uuid es la clave de sincronizacion: primero se suben los datos locales
 *    con PUT /api/<recurso> y despues se descargan los del servidor.
 *  - Las mediciones viajan con el uuid de su prueba, nunca con el id local,
 *    y una medicion cuya prueba no existe se descarta en vez de romper el proceso.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SincronizacionRepositoryTest {

    private lateinit var usuarioDao: FakeUsuarioDao
    private lateinit var pruebaDao: FakePruebaDao
    private lateinit var medicionDao: FakeMedicionDao
    private lateinit var protocoloDao: FakeProtocoloDao

    private lateinit var servidor: FakeApiService
    private lateinit var repositorio: SincronizacionRepository

    @Before
    fun preparar() {
        // ---- Lo que hay en el telefono (Room simulado) ----
        usuarioDao = FakeUsuarioDao(
            listOf(
                UsuarioEntity(
                    id = 1, nombre = "Administrador", usuario = "admin",
                    clave = "Admin1234", rol = "Administrador",
                    uuid = "uuid-usuario-local"
                )
            )
        )

        pruebaDao = FakePruebaDao(
            listOf(
                pruebaLocal(id = 1, uuid = "uuid-prueba-1"),
                pruebaLocal(id = 2, uuid = "uuid-prueba-2")
            )
        )

        medicionDao = FakeMedicionDao(
            listOf(
                MedicionEntity(
                    id = 1, idPrueba = 1, tipo = "Aislamiento", valor = 500.0,
                    unidad = "MOhm", uuid = "uuid-medicion-1"
                ),
                // Apunta a una prueba que no existe en el telefono.
                MedicionEntity(
                    id = 2, idPrueba = 99, tipo = "Continuidad", valor = 0.2,
                    unidad = "Ohm", uuid = "uuid-medicion-huerfana"
                )
            )
        )

        protocoloDao = FakeProtocoloDao(
            listOf(
                ProtocoloEntity(
                    id = 1, nombre = "Protocolo local", descripcion = "Revision anual",
                    fechaModificacion = "2026-05-01", uuid = "uuid-protocolo-local"
                )
            )
        )

        // ---- Lo que hay en el servidor (MySQL simulado) ----
        servidor = FakeApiService(
            usuarios = listOf(
                UsuarioDto(
                    uuid = "uuid-usuario-remoto", nombre = "Tecnico Remoto",
                    usuario = "remoto", clave = "Remoto123", rol = "Tecnico", activo = true
                )
            ),
            pruebas = listOf(
                PruebaDto(
                    uuid = "uuid-prueba-remota", cliente = "Cliente remoto",
                    instalacion = "Planta 2", ubicacion = "Sala electrica",
                    fecha = "2026-05-02", hora = "09:30",
                    tecnicoResponsable = "Tecnico Remoto", tipoEquipo = "Motor",
                    codigoEquipo = "EQ-R1", estado = "Pendiente"
                )
            ),
            mediciones = listOf(
                // Valida: su prueba se descarga antes.
                MedicionDto(
                    uuid = "uuid-medicion-remota", pruebaUuid = "uuid-prueba-remota",
                    tipo = "Resistencia", valor = 5.0, unidad = "MOhm"
                ),
                // Su prueba no existe en el telefono: se debe ignorar.
                MedicionDto(
                    uuid = "uuid-medicion-fantasma", pruebaUuid = "uuid-prueba-inexistente",
                    tipo = "Resistencia", valor = 7.0, unidad = "MOhm"
                ),
                // Sin uuid: no se puede guardar porque el uuid es la clave.
                MedicionDto(
                    uuid = null, pruebaUuid = "uuid-prueba-remota",
                    tipo = "Tension", valor = 1.0, unidad = "V"
                )
            ),
            protocolos = listOf(
                ProtocoloDto(
                    uuid = "uuid-protocolo-remoto", nombre = "Protocolo remoto",
                    descripcion = "Termografia", fechaModificacion = "2026-05-02"
                )
            )
        )

        repositorio = SincronizacionRepository(
            usuarioRepository = UsuarioRepository(usuarioDao),
            pruebaRepository = PruebaRepository(pruebaDao),
            medicionRepository = MedicionRepository(medicionDao),
            protocoloRepository = ProtocoloRepository(protocoloDao),
            api = { servidor }
        )
    }

    @Test
    fun `sincronizarTodo sube lo local y descarga lo del servidor`() = runTest {
        val resultado = repositorio.sincronizarTodo()

        assertTrue(resultado.exitoso)
        // 1 usuario + 2 pruebas + 1 medicion valida + 1 protocolo
        assertEquals(5, resultado.subidos)
        // 1 usuario + 1 prueba + 1 medicion valida + 1 protocolo
        assertEquals(4, resultado.descargados)
        assertEquals(
            "Sincronizacion completada: 5 enviados y 4 recibidos.",
            resultado.mensaje
        )

        assertEquals(1, servidor.usuariosSubidos.size)
        assertEquals(2, servidor.pruebasSubidas.size)
        assertEquals(1, servidor.protocolosSubidos.size)
    }

    @Test
    fun `la medicion se sube con el uuid de su prueba y no con el id local`() = runTest {
        repositorio.sincronizarTodo()

        // La medicion huerfana (idPrueba = 99) no se pudo subir.
        val subida = servidor.medicionesSubidas.single()
        assertEquals("uuid-prueba-1", subida.pruebaUuid)
        assertEquals("Aislamiento", subida.tipo)
    }

    @Test
    fun `primero se suben los datos locales y despues se descargan`() = runTest {
        repositorio.sincronizarTodo()

        val primerPut = servidor.llamadas.indexOfFirst { it.startsWith("PUT") }
        val primerGet = servidor.llamadas.indexOfFirst { it.startsWith("GET") }

        assertTrue(primerPut >= 0)
        assertTrue(primerGet > primerPut)
    }

    @Test
    fun `la medicion remota se guarda con el id local de la prueba descargada`() = runTest {
        repositorio.sincronizarTodo()

        val pruebaRemotaLocal = pruebaDao.contenido()
            .first { it.uuid == "uuid-prueba-remota" }
        val medicionRemota = medicionDao.contenido()
            .first { it.uuid == "uuid-medicion-remota" }

        // El id 99 no se reutiliza: la prueba remota recibio el id 3.
        assertEquals(3, pruebaRemotaLocal.id)
        assertEquals(pruebaRemotaLocal.id, medicionRemota.idPrueba)
    }

    @Test
    fun `las mediciones remotas sin uuid o con prueba desconocida se ignoran`() = runTest {
        repositorio.sincronizarTodo()

        val uuids = medicionDao.contenido().map { it.uuid }

        assertFalse(uuids.contains("uuid-medicion-fantasma"))
        // 2 mediciones locales + 1 remota valida
        assertEquals(3, medicionDao.contenido().size)
    }

    @Test
    fun `si el backend esta apagado devuelve un mensaje claro`() = runTest {
        servidor.sinConexion = true

        val resultado = repositorio.sincronizarTodo()

        assertFalse(resultado.exitoso)
        assertTrue(resultado.mensaje.contains("No se pudo conectar"))
        assertEquals(0, resultado.subidos)
        assertEquals(0, resultado.descargados)
    }

    @Test
    fun `probarConexion devuelve la cantidad de usuarios del servidor`() = runTest {
        val usuarios = repositorio.probarConexion()

        assertEquals(1, usuarios)
        assertTrue(servidor.llamadas.contains("GET usuarios"))
    }

    @Test
    fun `probarConexion falla con mensaje util si el servidor esta apagado`() = runTest {
        servidor.sinConexion = true

        val error = try {
            repositorio.probarConexion()
            null
        } catch (e: Exception) {
            e
        }

        assertNotNull(error)
        assertTrue(repositorio.describirError(error!!).contains("No se pudo conectar"))
    }

    @Test
    fun `el login remoto valido guarda el usuario en Room`() = runTest {
        val usuario = repositorio.iniciarSesionRemoto("  remoto  ", "Remoto123")

        assertNotNull(usuario)
        assertEquals("uuid-usuario-remoto", usuario?.uuid)
        assertNotNull(
            usuarioDao.contenido().firstOrNull { it.uuid == "uuid-usuario-remoto" }
        )
    }

    @Test
    fun `el login remoto con clave incorrecta devuelve null y no guarda nada`() = runTest {
        val usuario = repositorio.iniciarSesionRemoto("remoto", "clave-mala")

        assertNull(usuario)
        assertNull(usuarioDao.contenido().firstOrNull { it.usuario == "remoto" })
    }

    @Test
    fun `el login remoto sin uuid en la respuesta no guarda nada`() = runTest {
        servidor.usuarios = listOf(
            UsuarioDto(
                uuid = null, nombre = "Sin uuid", usuario = "sinuuid",
                clave = "Clave1234", rol = "Tecnico", activo = true
            )
        )

        val usuario = repositorio.iniciarSesionRemoto("sinuuid", "Clave1234")

        assertNull(usuario)
        assertNull(usuarioDao.contenido().firstOrNull { it.usuario == "sinuuid" })
    }
}

private fun pruebaLocal(id: Int, uuid: String) = PruebaEntity(
    id = id,
    cliente = "Cliente $id",
    instalacion = "Instalacion $id",
    ubicacion = "Sala electrica",
    fecha = "2026-05-01",
    hora = "08:00",
    tecnicoResponsable = "Tecnico",
    tipoEquipo = "Motor",
    codigoEquipo = "EQ-$id",
    marcaEquipo = "Marca",
    modeloEquipo = "Modelo",
    numeroSerieEquipo = "SN-$id",
    uuid = uuid
)
