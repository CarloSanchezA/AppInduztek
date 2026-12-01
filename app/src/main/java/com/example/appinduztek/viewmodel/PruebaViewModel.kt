package com.example.appinduztek.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appinduztek.data.MedicionRepository
import com.example.appinduztek.data.PruebaEntity
import com.example.appinduztek.data.PruebaRepository
import com.example.appinduztek.data.aEntidad
import com.example.appinduztek.data.aModelo
import com.example.appinduztek.data.eliminarArchivoFoto
import com.example.appinduztek.model.Equipo
import com.example.appinduztek.model.Medicion
import com.example.appinduztek.model.Prueba
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de pruebas y mediciones.
 * Todos los datos se leen y escriben en Room a través de los repositorios.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PruebaViewModel(
    private val pruebaRepository: PruebaRepository,
    private val medicionRepository: MedicionRepository
) : ViewModel() {

    companion object {
        val ESTADOS = listOf("Pendiente", "En proceso", "Completada", "Cancelada")
    }

    // Une cada prueba con sus mediciones
    private fun unirConMediciones(
        pruebasFlow: Flow<List<PruebaEntity>>
    ): Flow<List<Prueba>> =
        combine(pruebasFlow, medicionRepository.obtenerTodas()) { pruebas, mediciones ->
            val medicionesPorPrueba = mediciones.groupBy { it.idPrueba }
            pruebas.map { entidad ->
                entidad.aModelo(
                    medicionesPorPrueba[entidad.id].orEmpty().map { it.aModelo() }
                )
            }
        }

    // READ: lista de pruebas guardadas en la base de datos (se actualiza sola)
    val pruebas: StateFlow<List<Prueba>> =
        unirConMediciones(pruebaRepository.obtenerTodas())
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // READ: búsqueda con consulta SQL (LIKE) para el historial
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    val resultadosBusqueda: StateFlow<List<Prueba>> =
        _busqueda
            .flatMapLatest { texto -> unirConMediciones(pruebaRepository.buscar(texto)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onBusquedaChange(texto: String) {
        _busqueda.value = texto
    }

    // Datos del formulario (registro o edición)
    private val _pruebaActual = MutableStateFlow(crearPruebaVacia())
    val pruebaActual: StateFlow<Prueba> = _pruebaActual.asStateFlow()

    private fun crearPruebaVacia(): Prueba =
        Prueba(
            cliente = "",
            instalacion = "",
            ubicacion = "",
            fecha = "",
            hora = "",
            tecnicoResponsable = "",
            equipo = Equipo(
                tipo = "",
                codigo = "",
                marca = "",
                modelo = "",
                numeroSerie = ""
            )
        )

    fun onClienteChange(valor: String) = _pruebaActual.update { it.copy(cliente = valor) }
    fun onInstalacionChange(valor: String) = _pruebaActual.update { it.copy(instalacion = valor) }
    fun onUbicacionChange(valor: String) = _pruebaActual.update { it.copy(ubicacion = valor) }
    fun onFechaChange(valor: String) = _pruebaActual.update { it.copy(fecha = valor) }
    fun onHoraChange(valor: String) = _pruebaActual.update { it.copy(hora = valor) }
    fun onTecnicoResponsableChange(valor: String) =
        _pruebaActual.update { it.copy(tecnicoResponsable = valor) }
    fun onEquipoChange(equipo: Equipo) = _pruebaActual.update { it.copy(equipo = equipo) }
    fun onObservacionesChange(valor: String) =
        _pruebaActual.update { it.copy(observaciones = valor) }

    // ¿El formulario está editando una prueba existente?
    fun estaEditando(): Boolean = _pruebaActual.value.id != 0

    // Cargar una prueba en el formulario para editarla
    fun seleccionarPrueba(id: Int) {
        obtenerPrueba(id)?.let { _pruebaActual.value = it }
    }

    /**
     * CREATE / UPDATE: guarda la prueba del formulario.
     * Si tiene id = 0 se inserta; si no, se actualiza.
     */
    fun registrarPrueba(): Boolean {

        val prueba = _pruebaActual.value

        if (
            prueba.cliente.isBlank() ||
            prueba.instalacion.isBlank() ||
            prueba.ubicacion.isBlank() ||
            prueba.fecha.isBlank() ||
            prueba.hora.isBlank() ||
            prueba.tecnicoResponsable.isBlank() ||
            prueba.equipo.tipo.isBlank() ||
            prueba.equipo.codigo.isBlank()
        ) {
            return false
        }

        viewModelScope.launch {
            try {
                if (prueba.id == 0) {
                    pruebaRepository.registrar(
                        prueba.copy(estado = "Pendiente").aEntidad()
                    )
                } else {
                    pruebaRepository.actualizar(prueba.aEntidad())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        limpiarFormulario()
        return true
    }

    // READ: una prueba por su ID
    fun obtenerPrueba(id: Int): Prueba? =
        pruebas.value.find { it.id == id }

    // READ: pruebas asignadas a un técnico
    fun obtenerPruebasPorTecnico(nombreTecnico: String): List<Prueba> =
        pruebas.value.filter {
            it.tecnicoResponsable.equals(nombreTecnico.trim(), ignoreCase = true)
        }

    // READ: mediciones de una prueba
    fun obtenerMediciones(idPrueba: Int): List<Medicion> =
        obtenerPrueba(idPrueba)?.mediciones ?: emptyList()

    // CREATE: agregar una medición (con foto opcional) a una prueba
    fun agregarMedicion(idPrueba: Int, medicion: Medicion): Boolean {

        val prueba = obtenerPrueba(idPrueba) ?: return false

        viewModelScope.launch {
            try {
                medicionRepository.registrar(medicion.copy(id = 0).aEntidad(idPrueba))

                if (prueba.estado == "Pendiente") {
                    pruebaRepository.actualizarEstado(idPrueba, "En proceso")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return true
    }

    // UPDATE: modificar una medición existente
    fun actualizarMedicion(idPrueba: Int, medicion: Medicion): Boolean {

        if (medicion.tipo.isBlank() || medicion.unidad.isBlank() || !medicion.valor.isFinite()) {
            return false
        }

        viewModelScope.launch {
            try {
                val anterior = medicionRepository.obtenerPorId(medicion.id)

                medicionRepository.actualizar(medicion.aEntidad(idPrueba))

                // Si se cambió o quitó la foto, borrar el archivo antiguo
                if (anterior?.fotoRuta != null && anterior.fotoRuta != medicion.fotoRuta) {
                    eliminarArchivoFoto(anterior.fotoRuta)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return true
    }

    // DELETE: eliminar una medición y su foto
    fun eliminarMedicion(idPrueba: Int, medicion: Medicion) {
        viewModelScope.launch {
            try {
                medicionRepository.eliminar(medicion.aEntidad(idPrueba))
                eliminarArchivoFoto(medicion.fotoRuta)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // UPDATE: cambiar el estado de una prueba
    fun cambiarEstadoPrueba(id: Int, nuevoEstado: String) {

        if (nuevoEstado !in ESTADOS) return

        viewModelScope.launch {
            try {
                pruebaRepository.actualizarEstado(id, nuevoEstado)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // DELETE: eliminar una prueba (sus mediciones se borran en cascada)
    fun eliminarPrueba(id: Int) {
        viewModelScope.launch {
            try {
                val entidad = pruebaRepository.obtenerPorId(id) ?: return@launch
                val fotos = medicionRepository.obtenerFotosDePrueba(id)

                pruebaRepository.eliminar(entidad)
                fotos.forEach { eliminarArchivoFoto(it) }

                if (_pruebaActual.value.id == id) limpiarFormulario()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun limpiarFormulario() {
        _pruebaActual.value = crearPruebaVacia()
    }
}
