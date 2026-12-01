package com.example.appinduztek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appinduztek.data.ProtocoloRepository
import com.example.appinduztek.data.aEntidad
import com.example.appinduztek.data.aModelo
import com.example.appinduztek.model.Protocolo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de protocolos, guardados en la tabla "protocolos" de Room.
 */
class ProtocoloViewModel(
    private val repository: ProtocoloRepository
) : ViewModel() {

    // READ: lista de protocolos desde la base de datos
    val protocolos: StateFlow<List<Protocolo>> =
        repository.obtenerTodos()
            .map { lista -> lista.map { it.aModelo() } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Protocolo que se está registrando o editando
    private val _protocoloActual = MutableStateFlow(protocoloVacio())
    val protocoloActual: StateFlow<Protocolo> = _protocoloActual.asStateFlow()

    private fun protocoloVacio() =
        Protocolo(nombre = "", descripcion = "", fechaModificacion = "")

    fun onNombreChange(valor: String) =
        _protocoloActual.update { it.copy(nombre = valor) }

    fun onDescripcionChange(valor: String) =
        _protocoloActual.update { it.copy(descripcion = valor) }

    fun onFechaModificacionChange(valor: String) =
        _protocoloActual.update { it.copy(fechaModificacion = valor) }

    private fun camposCompletos(protocolo: Protocolo) =
        protocolo.nombre.isNotBlank() &&
                protocolo.descripcion.isNotBlank() &&
                protocolo.fechaModificacion.isNotBlank()

    private fun nombreDuplicado(protocolo: Protocolo) =
        protocolos.value.any { existente ->
            existente.id != protocolo.id &&
                    existente.nombre.equals(protocolo.nombre.trim(), ignoreCase = true)
        }

    // CREATE
    fun registrarProtocolo(): Boolean {

        val protocolo = _protocoloActual.value.copy(id = 0)

        if (!camposCompletos(protocolo) || nombreDuplicado(protocolo)) {
            return false
        }

        viewModelScope.launch {
            try {
                repository.registrar(protocolo.aEntidad())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        limpiarFormulario()
        return true
    }

    // Cargar un protocolo en el formulario para editarlo
    fun seleccionarProtocolo(id: Int) {
        protocolos.value.find { it.id == id }?.let {
            _protocoloActual.value = it
        }
    }

    // UPDATE
    fun actualizarProtocolo(): Boolean {

        val protocolo = _protocoloActual.value

        if (
            protocolo.id == 0 ||
            !camposCompletos(protocolo) ||
            nombreDuplicado(protocolo) ||
            protocolos.value.none { it.id == protocolo.id }
        ) {
            return false
        }

        viewModelScope.launch {
            try {
                repository.actualizar(protocolo.aEntidad())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        limpiarFormulario()
        return true
    }

    // DELETE
    fun eliminarProtocolo(id: Int) {
        val protocolo = protocolos.value.find { it.id == id } ?: return

        viewModelScope.launch {
            try {
                repository.eliminar(protocolo.aEntidad())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun limpiarFormulario() {
        _protocoloActual.value = protocoloVacio()
    }
}
