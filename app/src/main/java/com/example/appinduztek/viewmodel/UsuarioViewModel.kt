package com.example.appinduztek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appinduztek.data.UsuarioEntity
import com.example.appinduztek.data.UsuarioRepository
import com.example.appinduztek.data.sync.SincronizacionRepository
import com.example.appinduztek.model.Usuario
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UsuarioViewModel(
    private val repository: UsuarioRepository,
    private val sincronizacion: SincronizacionRepository? = null
) : ViewModel() {

    // Lista de usuarios registrados
    val usuarios: StateFlow<List<UsuarioEntity>> =
        repository.obtenerTodos().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var usuarioActual: UsuarioEntity? = null

    // Registrar un usuario
    fun registrarUsuario(
        nombre: String,
        usuario: String,
        clave: String,
        rol: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val nombreLimpio = nombre.trim()
                val usuarioLimpio = usuario.trim()
                val rolLimpio = rol.trim()

                if (
                    nombreLimpio.isBlank() ||
                    usuarioLimpio.isBlank() ||
                    clave.isBlank() ||
                    rolLimpio.isBlank()
                ) {
                    onResultado(false, "Completa todos los campos.")
                    return@launch
                }

                if (repository.obtenerPorUsuario(usuarioLimpio) != null) {
                    onResultado(false, "El nombre de usuario ya existe.")
                    return@launch
                }

                val nuevoUsuario = UsuarioEntity(
                    nombre = nombreLimpio,
                    usuario = usuarioLimpio,
                    clave = clave,
                    rol = rolLimpio,
                    activo = true
                )

                repository.registrar(nuevoUsuario)

                onResultado(true, "Usuario registrado correctamente.")

            } catch (e: Exception) {
                onResultado(false, "No se pudo registrar el usuario.")
            }
        }
    }

    // Iniciar sesión
    fun iniciarSesion(
        nombreUsuario: String,
        clave: String,
        onResultado: (Usuario?, String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val usuarioLimpio = nombreUsuario.trim()

                if (usuarioLimpio.isBlank() || clave.isBlank()) {
                    onResultado(null, "Completa el usuario y la contraseña.")
                    return@launch
                }

                val usuarioEncontrado =
                    repository.obtenerPorUsuario(usuarioLimpio)

                if (usuarioEncontrado == null) {
                    // Puede estar registrado en el backend pero no en este telefono:
                    // se valida contra el servidor (si esta disponible) y se guarda local.
                    val usuarioRemoto = sincronizacion
                        ?.iniciarSesionRemoto(usuarioLimpio, clave)
                        ?.takeIf { it.clave == clave }

                    if (usuarioRemoto == null) {
                        onResultado(null, "El usuario no existe.")
                        return@launch
                    }

                    if (!usuarioRemoto.activo) {
                        onResultado(null, "La cuenta está desactivada.")
                        return@launch
                    }

                    usuarioActual = usuarioRemoto
                    onResultado(usuarioRemoto.aModelo(), null)
                    return@launch
                }

                if (!usuarioEncontrado.activo) {
                    onResultado(null, "La cuenta está desactivada.")
                    return@launch
                }

                if (usuarioEncontrado.clave != clave) {
                    onResultado(null, "La contraseña es incorrecta.")
                    return@launch
                }

                usuarioActual = usuarioEncontrado

                onResultado(usuarioEncontrado.aModelo(), null)

            } catch (e: Exception) {
                onResultado(null, "Error al consultar la base de datos.")
            }
        }
    }

    // Obtener el usuario que inició sesión
    private fun UsuarioEntity.aModelo(): Usuario = Usuario(
        id = id,
        nombre = nombre,
        usuario = usuario,
        clave = clave,
        rol = rol,
        activo = activo
    )

    fun obtenerUsuarioActual(): UsuarioEntity? {
        return usuarioActual
    }

    // Cerrar sesión
    fun cerrarSesion() {
        usuarioActual = null
    }

    // Activar o desactivar un usuario
    fun cambiarEstadoUsuario(id: Int) {
        viewModelScope.launch {
            try {
                val usuario = repository.obtenerPorId(id) ?: return@launch

                repository.actualizar(
                    usuario.copy(activo = !usuario.activo)
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Editar nombre, rol y (opcionalmente) contraseña de un usuario
    fun actualizarUsuario(
        id: Int,
        nombre: String,
        rol: String,
        nuevaClave: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val usuario = repository.obtenerPorId(id)

                if (usuario == null) {
                    onResultado(false, "El usuario ya no existe.")
                    return@launch
                }

                val nombreLimpio = nombre.trim()
                val rolLimpio = rol.trim()

                if (nombreLimpio.isBlank() || rolLimpio.isBlank()) {
                    onResultado(false, "El nombre y el rol son obligatorios.")
                    return@launch
                }

                if (nuevaClave.isNotEmpty() && nuevaClave.length < 4) {
                    onResultado(false, "La contraseña debe tener al menos 4 caracteres.")
                    return@launch
                }

                // No dejar el sistema sin administradores activos
                val dejaDeSerAdmin =
                    usuario.rol == "Administrador" && rolLimpio != "Administrador"
                if (dejaDeSerAdmin && usuario.activo &&
                    repository.contarAdministradoresActivos() <= 1
                ) {
                    onResultado(false, "Debe existir al menos un administrador activo.")
                    return@launch
                }

                repository.actualizar(
                    usuario.copy(
                        nombre = nombreLimpio,
                        rol = rolLimpio,
                        clave = nuevaClave.ifEmpty { usuario.clave }
                    )
                )

                onResultado(true, "Usuario actualizado correctamente.")

            } catch (e: Exception) {
                onResultado(false, "No se pudo actualizar el usuario.")
            }
        }
    }

    // Eliminar un usuario
    fun eliminarUsuario(id: Int, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val usuario = repository.obtenerPorId(id) ?: return@launch

                if (usuario.usuario == "admin") {
                    onResultado(false, "El administrador principal no se puede eliminar.")
                    return@launch
                }

                if (usuario.id == usuarioActual?.id) {
                    onResultado(false, "No puedes eliminar tu propia cuenta.")
                    return@launch
                }

                repository.eliminar(usuario)
                onResultado(true, "Usuario eliminado.")
            } catch (e: Exception) {
                onResultado(false, "No se pudo eliminar el usuario.")
            }
        }
    }
}
