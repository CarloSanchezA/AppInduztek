package com.example.appinduztek.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appinduztek.model.LoginUiState
import com.example.appinduztek.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())

    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    // Actualizar el usuario
    fun onUsuarioChange(valor: String) {
        _estado.update { actual ->
            actual.copy(
                usuario = valor,
                errorUsuario = null,
                mensajeError = null
            )
        }
    }

    // Actualizar la contraseña
    fun onClaveChange(valor: String) {
        _estado.update { actual ->
            actual.copy(
                clave = valor,
                errorClave = null,
                mensajeError = null
            )
        }
    }

    // Validar los campos del formulario
    fun validarCampos(): Boolean {
        val actual = _estado.value

        val errorUsuario = if (actual.usuario.isBlank()) {
            "Ingresa tu usuario"
        } else {
            null
        }

        val errorClave = if (actual.clave.isBlank()) {
            "Ingresa tu contraseña"
        } else {
            null
        }

        _estado.update { estadoActual ->
            estadoActual.copy(
                errorUsuario = errorUsuario,
                errorClave = errorClave,
                mensajeError = null
            )
        }

        return errorUsuario == null && errorClave == null
    }

    // Autenticar al usuario
    fun autenticar(
        usuarioViewModel: UsuarioViewModel,
        onResultado: (Usuario?) -> Unit
    ) {
        if (!validarCampos()) {
            onResultado(null)
            return
        }

        val actual = _estado.value

        usuarioViewModel.iniciarSesion(
            nombreUsuario = actual.usuario.trim(),
            clave = actual.clave
        ) { usuarioAutenticado, mensaje ->

            if (usuarioAutenticado == null) {
                _estado.update { estadoActual ->
                    estadoActual.copy(
                        mensajeError = mensaje
                            ?: "Usuario o contraseña incorrectos."
                    )
                }

                onResultado(null)
            } else {
                _estado.update { estadoActual ->
                    estadoActual.copy(
                        mensajeError = null
                    )
                }

                onResultado(usuarioAutenticado)
            }
        }
    }
}

