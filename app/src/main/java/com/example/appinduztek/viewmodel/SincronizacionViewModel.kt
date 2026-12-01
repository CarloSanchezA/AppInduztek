package com.example.appinduztek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appinduztek.data.remote.ConfiguracionServidor
import com.example.appinduztek.data.remote.RetrofitClient
import com.example.appinduztek.data.sync.SincronizacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de la pantalla de sincronización. */
data class SincronizacionUiState(
    val sincronizando: Boolean = false,
    val probando: Boolean = false,
    val detectando: Boolean = false,
    val subidos: Int = 0,
    val descargados: Int = 0,
    val mensaje: String? = null,
    val esError: Boolean = false,
    val urlBackend: String = RetrofitClient.URL_POR_DEFECTO
) {
    /** Bloquea los botones mientras hay una operación en curso. */
    val ocupado: Boolean
        get() = sincronizando || probando || detectando
}

/**
 * ViewModel de la sincronización.
 *
 * [buscarServidor] se inyecta desde AppViewModelFactory porque la búsqueda en la
 * red necesita Context; así el ViewModel sigue siendo comprobable en tests.
 */
class SincronizacionViewModel(
    private val repository: SincronizacionRepository,
    private val buscarServidor: suspend () -> String? = { null }
) : ViewModel() {

    private val _estado = MutableStateFlow(
        SincronizacionUiState(urlBackend = ConfiguracionServidor.urlGuardada())
    )

    val estado: StateFlow<SincronizacionUiState> = _estado.asStateFlow()

    fun onUrlChange(url: String) {
        _estado.update { actual -> actual.copy(urlBackend = url) }
    }

    /** Comprueba que el backend responde, sin sincronizar nada. */
    fun probarConexion() {
        if (_estado.value.ocupado) {
            return
        }

        _estado.update { actual ->
            actual.copy(probando = true, mensaje = null, esError = false)
        }

        viewModelScope.launch {
            val url = aplicarUrl()

            try {
                val usuarios = repository.probarConexion()
                ConfiguracionServidor.guardarUrl(url)

                _estado.update { actual ->
                    actual.copy(
                        probando = false,
                        mensaje = "Conexión correcta. El servidor tiene $usuarios usuario(s).",
                        esError = false
                    )
                }
            } catch (e: Exception) {
                _estado.update { actual ->
                    actual.copy(
                        probando = false,
                        mensaje = repository.describirError(e),
                        esError = true
                    )
                }
            }
        }
    }

    /** Busca el backend en la red Wi-Fi del teléfono y deja la URL lista. */
    fun detectarServidor() {
        if (_estado.value.ocupado) {
            return
        }

        _estado.update { actual ->
            actual.copy(
                detectando = true,
                mensaje = "Buscando el servidor en la red Wi-Fi...",
                esError = false
            )
        }

        viewModelScope.launch {
            val encontrada = buscarServidor()

            if (encontrada == null) {
                _estado.update { actual ->
                    actual.copy(
                        detectando = false,
                        mensaje = "No se encontró el servidor. Verifica que el backend esté " +
                            "corriendo y que el teléfono esté en la misma red Wi-Fi que la PC.",
                        esError = true
                    )
                }
                return@launch
            }

            ConfiguracionServidor.guardarUrl(encontrada)
            RetrofitClient.cambiarUrl(encontrada)

            _estado.update { actual ->
                actual.copy(
                    detectando = false,
                    urlBackend = encontrada,
                    mensaje = "Servidor encontrado en $encontrada",
                    esError = false
                )
            }
        }
    }

    /** Sube los datos del teléfono y descarga los del backend. */
    fun sincronizar() {
        if (_estado.value.ocupado) {
            return
        }

        _estado.update { actual ->
            actual.copy(
                sincronizando = true,
                mensaje = null,
                esError = false
            )
        }

        viewModelScope.launch {
            // Aplica la URL escrita en pantalla antes de sincronizar.
            val url = aplicarUrl()

            val resultado = repository.sincronizarTodo()

            if (resultado.exitoso) {
                // Se recuerda la URL que funcionó para la próxima vez.
                ConfiguracionServidor.guardarUrl(url)
            }

            _estado.update { actual ->
                actual.copy(
                    sincronizando = false,
                    subidos = resultado.subidos,
                    descargados = resultado.descargados,
                    mensaje = resultado.mensaje,
                    esError = !resultado.exitoso
                )
            }
        }
    }

    private fun aplicarUrl(): String {
        val url = _estado.value.urlBackend
        RetrofitClient.cambiarUrl(url)
        return url
    }
}
