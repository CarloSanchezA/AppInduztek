package com.example.appinduztek.viewmodel

import androidx.lifecycle.ViewModel
import com.example.appinduztek.model.Equipo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EquipoViewModel : ViewModel() {

    // Lista de equipos registrados
    private val _equipos =
        MutableStateFlow<List<Equipo>>(emptyList())

    val equipos: StateFlow<List<Equipo>> =
        _equipos.asStateFlow()

    // Equipo seleccionado o que se está registrando
    private val _equipoActual = MutableStateFlow(
        Equipo(
            tipo = "",
            codigo = "",
            marca = "",
            modelo = "",
            numeroSerie = ""
        )
    )

    val equipoActual: StateFlow<Equipo> =
        _equipoActual.asStateFlow()

    // Actualizar tipo de equipo
    fun onTipoChange(valor: String) {
        _equipoActual.update {
            it.copy(tipo = valor)
        }
    }

    // Actualizar código
    fun onCodigoChange(valor: String) {
        _equipoActual.update {
            it.copy(codigo = valor)
        }
    }

    // Actualizar marca
    fun onMarcaChange(valor: String) {
        _equipoActual.update {
            it.copy(marca = valor)
        }
    }

    // Actualizar modelo
    fun onModeloChange(valor: String) {
        _equipoActual.update {
            it.copy(modelo = valor)
        }
    }

    // Actualizar número de serie
    fun onNumeroSerieChange(valor: String) {
        _equipoActual.update {
            it.copy(numeroSerie = valor)
        }
    }

    // Registrar equipo
    fun registrarEquipo(): Boolean {

        val equipo = _equipoActual.value

        // Validar campos obligatorios
        if (
            equipo.tipo.isBlank() ||
            equipo.codigo.isBlank() ||
            equipo.marca.isBlank() ||
            equipo.modelo.isBlank() ||
            equipo.numeroSerie.isBlank()
        ) {
            return false
        }

        // Evitar códigos duplicados
        val codigoExiste = _equipos.value.any {
            it.codigo.equals(
                equipo.codigo.trim(),
                ignoreCase = true
            )
        }

        if (codigoExiste) {
            return false
        }

        // Evitar números de serie duplicados
        val serieExiste = _equipos.value.any {
            it.numeroSerie.equals(
                equipo.numeroSerie.trim(),
                ignoreCase = true
            )
        }

        if (serieExiste) {
            return false
        }

        // Generar identificador
        val nuevoId =
            (_equipos.value.maxOfOrNull { it.id } ?: 0) + 1

        val nuevoEquipo = equipo.copy(
            id = nuevoId,
            tipo = equipo.tipo.trim(),
            codigo = equipo.codigo.trim(),
            marca = equipo.marca.trim(),
            modelo = equipo.modelo.trim(),
            numeroSerie = equipo.numeroSerie.trim()
        )

        // Agregar a la lista
        _equipos.update {
            it + nuevoEquipo
        }

        limpiarFormulario()

        return true
    }

    // Seleccionar equipo para editar
    fun seleccionarEquipo(id: Int) {

        val equipo = _equipos.value.find {
            it.id == id
        }

        if (equipo != null) {
            _equipoActual.value = equipo
        }
    }

    // Actualizar equipo existente
    fun actualizarEquipo(): Boolean {

        val equipo = _equipoActual.value

        // Validar campos
        if (
            equipo.tipo.isBlank() ||
            equipo.codigo.isBlank() ||
            equipo.marca.isBlank() ||
            equipo.modelo.isBlank() ||
            equipo.numeroSerie.isBlank()
        ) {
            return false
        }

        // Verificar que el código no pertenezca a otro equipo
        val codigoDuplicado = _equipos.value.any {
            it.id != equipo.id &&
                    it.codigo.equals(
                        equipo.codigo.trim(),
                        ignoreCase = true
                    )
        }

        if (codigoDuplicado) {
            return false
        }

        // Verificar que la serie no pertenezca a otro equipo
        val serieDuplicada = _equipos.value.any {
            it.id != equipo.id &&
                    it.numeroSerie.equals(
                        equipo.numeroSerie.trim(),
                        ignoreCase = true
                    )
        }

        if (serieDuplicada) {
            return false
        }

        // Comprobar que el equipo exista
        val existe = _equipos.value.any {
            it.id == equipo.id
        }

        if (!existe) {
            return false
        }

        // Actualizar equipo
        _equipos.update { lista ->
            lista.map {
                if (it.id == equipo.id) {
                    equipo.copy(
                        tipo = equipo.tipo.trim(),
                        codigo = equipo.codigo.trim(),
                        marca = equipo.marca.trim(),
                        modelo = equipo.modelo.trim(),
                        numeroSerie = equipo.numeroSerie.trim()
                    )
                } else {
                    it
                }
            }
        }

        limpiarFormulario()

        return true
    }

    // Buscar equipo por código
    fun buscarPorCodigo(codigo: String): Equipo? {
        return _equipos.value.find {
            it.codigo.equals(
                codigo.trim(),
                ignoreCase = true
            )
        }
    }

    // Eliminar equipo
    fun eliminarEquipo(id: Int) {
        _equipos.update { lista ->
            lista.filterNot {
                it.id == id
            }
        }
    }

    // Limpiar formulario
    fun limpiarFormulario() {
        _equipoActual.value = Equipo(
            tipo = "",
            codigo = "",
            marca = "",
            modelo = "",
            numeroSerie = ""
        )
    }
}