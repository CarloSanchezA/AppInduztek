package com.example.appinduztek.viewmodel

import com.example.appinduztek.data.UsuarioEntity
import com.example.appinduztek.data.UsuarioRepository
import com.example.appinduztek.fakes.FakeUsuarioDao
import com.example.appinduztek.model.Usuario
import com.example.appinduztek.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * PRUEBA DE CORRUTINAS 2 (mia): inicio de sesion desde el ViewModel.
 *
 * Que demuestra:
 *  - Como probar codigo que usa viewModelScope: MainDispatcherRule cambia
 *    Dispatchers.Main por un dispatcher de prueba y advanceUntilIdle() ejecuta
 *    la corrutina antes de revisar el resultado.
 *  - El callback onResultado se revisa despues de advanceUntilIdle(), nunca antes,
 *    porque con StandardTestDispatcher la corrutina corre en cola.
 *  - Todos los caminos del login: campos vacios, usuario inexistente, cuenta
 *    desactivada, clave incorrecta y login correcto.
 *  - Que actualizar un usuario conserva su uuid de sincronizacion.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    @get:Rule
    val reglaMain = MainDispatcherRule()

    private lateinit var usuarioDao: FakeUsuarioDao
    private lateinit var viewModel: UsuarioViewModel

    @Before
    fun preparar() {
        usuarioDao = FakeUsuarioDao(
            listOf(
                UsuarioEntity(
                    id = 1, nombre = "Administrador", usuario = "admin",
                    clave = "Admin1234", rol = "Administrador", uuid = "uuid-admin"
                ),
                UsuarioEntity(
                    id = 2, nombre = "Tecnico Activo", usuario = "tecnico",
                    clave = "Tecnico1234", rol = "Tecnico", uuid = "uuid-tecnico"
                ),
                UsuarioEntity(
                    id = 3, nombre = "Tecnico Inactivo", usuario = "inactivo",
                    clave = "Inactivo1234", rol = "Tecnico", activo = false,
                    uuid = "uuid-inactivo"
                )
            )
        )

        // Sin SincronizacionRepository: el ViewModel trabaja solo con Room local.
        viewModel = UsuarioViewModel(UsuarioRepository(usuarioDao))
    }

    @Test
    fun `un login correcto devuelve el usuario y abre la sesion`() =
        runTest(reglaMain.dispatcher) {
            var usuario: Usuario? = null
            var error: String? = null

            viewModel.iniciarSesion("admin", "Admin1234") { encontrado, mensaje ->
                usuario = encontrado
                error = mensaje
            }
            advanceUntilIdle()

            assertNull(error)
            assertNotNull(usuario)
            assertEquals("admin", usuario?.usuario)
            assertEquals("Administrador", usuario?.rol)
            assertEquals("uuid-admin", viewModel.obtenerUsuarioActual()?.uuid)
        }

    @Test
    fun `una clave incorrecta devuelve error y no abre la sesion`() =
        runTest(reglaMain.dispatcher) {
            var usuario: Usuario? = null
            var error: String? = null

            viewModel.iniciarSesion("admin", "clave-mala") { encontrado, mensaje ->
                usuario = encontrado
                error = mensaje
            }
            advanceUntilIdle()

            assertNull(usuario)
            assertEquals("La contraseña es incorrecta.", error)
            assertNull(viewModel.obtenerUsuarioActual())
        }

    @Test
    fun `una cuenta desactivada no puede iniciar sesion`() =
        runTest(reglaMain.dispatcher) {
            var error: String? = null

            viewModel.iniciarSesion("inactivo", "Inactivo1234") { _, mensaje ->
                error = mensaje
            }
            advanceUntilIdle()

            assertEquals("La cuenta está desactivada.", error)
            assertNull(viewModel.obtenerUsuarioActual())
        }

    @Test
    fun `los campos vacios se rechazan antes de consultar la base`() =
        runTest(reglaMain.dispatcher) {
            var error: String? = null

            viewModel.iniciarSesion("   ", "Admin1234") { _, mensaje ->
                error = mensaje
            }
            advanceUntilIdle()

            assertEquals("Completa el usuario y la contraseña.", error)
        }

    @Test
    fun `un usuario que no existe devuelve error`() = runTest(reglaMain.dispatcher) {
        var usuario: Usuario? = null
        var error: String? = null

        viewModel.iniciarSesion("fantasma", "Clave1234") { encontrado, mensaje ->
            usuario = encontrado
            error = mensaje
        }
        advanceUntilIdle()

        assertNull(usuario)
        assertEquals("El usuario no existe.", error)
    }

    @Test
    fun `no se puede registrar un usuario repetido`() = runTest(reglaMain.dispatcher) {
        var exito = true
        var mensaje = ""

        viewModel.registrarUsuario("Otro Admin", "admin", "Clave1234", "Tecnico") { ok, texto ->
            exito = ok
            mensaje = texto
        }
        advanceUntilIdle()

        assertFalse(exito)
        assertEquals("El nombre de usuario ya existe.", mensaje)
        assertEquals(3, usuarioDao.contenido().size)
    }

    @Test
    fun `registrar un usuario nuevo lo guarda en la base`() = runTest(reglaMain.dispatcher) {
        var exito = false
        var mensaje = ""

        viewModel.registrarUsuario("Nuevo Tecnico", "  nuevo  ", "Clave1234", "Tecnico") { ok, texto ->
            exito = ok
            mensaje = texto
        }
        advanceUntilIdle()

        assertTrue(exito)
        assertEquals("Usuario registrado correctamente.", mensaje)

        val guardado = usuarioDao.contenido().firstOrNull { it.usuario == "nuevo" }
        assertNotNull(guardado)
        assertTrue(guardado?.activo == true)
        assertTrue(guardado?.uuid?.isNotBlank() == true)
    }

    @Test
    fun `cambiar el estado desactiva al usuario y conserva su uuid`() =
        runTest(reglaMain.dispatcher) {
            viewModel.cambiarEstadoUsuario(2)
            advanceUntilIdle()

            val tecnico = usuarioDao.contenido().first { it.id == 2 }
            assertFalse(tecnico.activo)
            assertEquals("uuid-tecnico", tecnico.uuid)
        }
}
