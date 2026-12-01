package com.example.appinduztek.ui.screens

import com.example.appinduztek.ui.components.MensajeAnimado
import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.appinduztek.viewmodel.PruebaViewModel
import com.example.appinduztek.viewmodel.UsuarioViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PruebasScreen(
    viewModel: PruebaViewModel,
    usuarioViewModel: UsuarioViewModel,
    onVolverClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val prueba by viewModel.pruebaActual.collectAsState()
    val usuarios by usuarioViewModel.usuarios.collectAsState()
    var mensaje by remember { mutableStateOf("") }
    var registroExitoso by remember { mutableStateOf(false) }

    // Si la prueba ya tiene id, el formulario está en modo edición
    val editando = prueba.id != 0

    var fechaCampo by remember {
        mutableStateOf(TextFieldValue(prueba.fecha))
    }

    var horaCampo by remember {
        mutableStateOf(TextFieldValue(prueba.hora))
    }

    var mostrarDatePicker by remember { mutableStateOf(false) }

    val calendario = Calendar.getInstance()
    val anio = calendario.get(Calendar.YEAR)
    val mes = calendario.get(Calendar.MONTH)
    val dia = calendario.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, y, m, d ->
            val diaFormateado = String.format(Locale.getDefault(), "%02d", d)
            val mesFormateado = String.format(Locale.getDefault(), "%02d", m + 1)
            val fechaSeleccionada = "$diaFormateado-$mesFormateado-$y"

            fechaCampo = TextFieldValue(
                text = fechaSeleccionada,
                selection = TextRange(fechaSeleccionada.length)
            )
            viewModel.onFechaChange(fechaSeleccionada)
            mensaje = ""
            mostrarDatePicker = false
        },
        anio,
        mes,
        dia
    )

    if (mostrarDatePicker) {
        datePickerDialog.show()
        mostrarDatePicker = false
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "AppInduztek",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = if (editando) "Editar prueba #${prueba.id}" else "Crear y asignar pruebas",
                style = MaterialTheme.typography.titleLarge
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Datos de la prueba",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = prueba.cliente,
                        onValueChange = {
                            viewModel.onClienteChange(it)
                            mensaje = ""
                        },
                        label = { Text("Cliente") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.instalacion,
                        onValueChange = {
                            viewModel.onInstalacionChange(it)
                            mensaje = ""
                        },
                        label = { Text("Instalación") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.ubicacion,
                        onValueChange = {
                            viewModel.onUbicacionChange(it)
                            mensaje = ""
                        },
                        label = { Text("Ubicación") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = fechaCampo,
                        onValueChange = { entrada ->
                            val digitos = entrada.text
                                .filter { it.isDigit() }
                                .take(8)

                            val fechaValidada = formatearYValidarFecha(digitos)

                            val cursorOriginal = entrada.selection.start
                                .coerceAtMost(entrada.text.length)

                            val digitosAntesDelCursor = entrada.text
                                .take(cursorOriginal)
                                .count { it.isDigit() }
                                .coerceAtMost(digitos.length)

                            val separadores = when {
                                digitosAntesDelCursor > 4 -> 2
                                digitosAntesDelCursor > 2 -> 1
                                else -> 0
                            }

                            val cursorNuevo = (
                                    digitosAntesDelCursor + separadores
                                    ).coerceAtMost(fechaValidada.length)

                            fechaCampo = TextFieldValue(
                                text = fechaValidada,
                                selection = TextRange(cursorNuevo)
                            )

                            viewModel.onFechaChange(fechaValidada)
                            mensaje = ""
                        },
                        label = { Text("Fecha de la prueba") },
                        placeholder = { Text("DD-MM-AAAA") },
                        singleLine = true,
                        trailingIcon = {
                            TextButton(onClick = { mostrarDatePicker = true }) {
                                Text(
                                    text = "Seleccionar",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = horaCampo,
                        onValueChange = { entrada ->
                            val digitos = entrada.text
                                .filter { it.isDigit() }
                                .take(4)

                            val horaValidada = formatearYValidarHora(digitos)

                            val cursorOriginal = entrada.selection.start
                                .coerceAtMost(entrada.text.length)

                            val digitosAntesDelCursor = entrada.text
                                .take(cursorOriginal)
                                .count { it.isDigit() }
                                .coerceAtMost(digitos.length)

                            val separadores = if (digitosAntesDelCursor > 2) 1 else 0

                            val cursorNuevo = (
                                    digitosAntesDelCursor + separadores
                                    ).coerceAtMost(horaValidada.length)

                            horaCampo = TextFieldValue(
                                text = horaValidada,
                                selection = TextRange(cursorNuevo)
                            )

                            viewModel.onHoraChange(horaValidada)
                            mensaje = ""
                        },
                        label = { Text("Hora") },
                        placeholder = { Text("HH:MM") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val tecnicos = usuarios.filter { usuario ->
                        val rolNormalizado = usuario.rol
                            .trim()
                            .lowercase()
                            .replace("é", "e")

                        usuario.activo &&
                                rolNormalizado.contains("tecnic") &&
                                usuario.nombre.isNotBlank()
                    }

                    var menuTecnicosAbierto by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = menuTecnicosAbierto,
                        onExpandedChange = { menuTecnicosAbierto = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = prueba.tecnicoResponsable,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Técnico responsable") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTecnicosAbierto)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = menuTecnicosAbierto,
                            onDismissRequest = { menuTecnicosAbierto = false },
                            modifier = Modifier.exposedDropdownSize()
                        ) {
                            if (tecnicos.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No hay técnicos activos registrados") },
                                    onClick = { menuTecnicosAbierto = false },
                                    enabled = false
                                )
                            } else {
                                tecnicos.forEach { tecnico ->
                                    DropdownMenuItem(
                                        text = { Text(tecnico.nombre) },
                                        onClick = {
                                            viewModel.onTecnicoResponsableChange(tecnico.nombre)
                                            menuTecnicosAbierto = false
                                            mensaje = ""
                                        },
                                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Datos del equipo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = prueba.equipo.tipo,
                        onValueChange = {
                            viewModel.onEquipoChange(
                                prueba.equipo.copy(tipo = it)
                            )
                            mensaje = ""
                        },
                        label = { Text("Tipo de equipo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.equipo.codigo,
                        onValueChange = {
                            viewModel.onEquipoChange(
                                prueba.equipo.copy(codigo = it)
                            )
                            mensaje = ""
                        },
                        label = { Text("Código del equipo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.equipo.marca,
                        onValueChange = {
                            viewModel.onEquipoChange(
                                prueba.equipo.copy(marca = it)
                            )
                            mensaje = ""
                        },
                        label = { Text("Marca") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.equipo.modelo,
                        onValueChange = {
                            viewModel.onEquipoChange(
                                prueba.equipo.copy(modelo = it)
                            )
                            mensaje = ""
                        },
                        label = { Text("Modelo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.equipo.numeroSerie,
                        onValueChange = {
                            viewModel.onEquipoChange(
                                prueba.equipo.copy(numeroSerie = it)
                            )
                            mensaje = ""
                        },
                        label = { Text("Número de serie") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = prueba.observaciones,
                        onValueChange = {
                            viewModel.onObservacionesChange(it)
                            mensaje = ""
                        },
                        label = { Text("Observaciones") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    when {
                        !esFechaValida(prueba.fecha) -> {
                            registroExitoso = false
                            mensaje = "Ingresa una fecha válida: DD-MM-AAAA."
                        }

                        !esHoraValida(prueba.hora) -> {
                            registroExitoso = false
                            mensaje = "Ingresa una hora válida: HH:MM."
                        }

                        prueba.tecnicoResponsable.isBlank() -> {
                            registroExitoso = false
                            mensaje = "Selecciona un técnico responsable."
                        }

                        else -> {
                            val eraEdicion = editando
                            registroExitoso = viewModel.registrarPrueba()
                            mensaje = when {
                                !registroExitoso ->
                                    "No se pudo guardar la prueba. Revisa los campos."
                                eraEdicion -> "Prueba actualizada correctamente."
                                else -> "Prueba registrada correctamente."
                            }

                            if (registroExitoso) {
                                // Limpiar los campos de fecha y hora del formulario
                                fechaCampo = TextFieldValue("")
                                horaCampo = TextFieldValue("")

                                if (eraEdicion) onVolverClick()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (editando) "Guardar cambios" else "Registrar prueba")
            }

            MensajeAnimado(
                mensaje = mensaje,
                esExito = registroExitoso
            )

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = {
                    // Al salir sin guardar se descarta la edición
                    viewModel.limpiarFormulario()
                    onVolverClick()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al panel")
            }
        }
    }
}

private fun formatearYValidarFecha(digitos: String): String {
    val sb = StringBuilder()

    // 1. Día (primeros 2 dígitos)
    if (digitos.isNotEmpty()) {
        val d1 = digitos[0]
        if (d1 in '0'..'3') sb.append(d1) else sb.append('3')
    }
    if (digitos.length >= 2) {
        val diaNum = (sb[0].toString() + digitos[1]).toIntOrNull() ?: 0
        if (diaNum in 1..31) {
            sb.append(digitos[1])
        } else if (diaNum > 31) {
            sb.clear()
            sb.append("31")
        } else {
            sb.clear()
            sb.append("01")
        }
    }

    if (digitos.length > 2) sb.append('-')

    if (digitos.length >= 3) {
        val m1 = digitos[2]
        if (m1 in '0'..'1') sb.append(m1) else sb.append('1')
    }
    if (digitos.length >= 4) {
        val mesNum = (sb.substring(3, 4) + digitos[3]).toIntOrNull() ?: 0
        if (mesNum in 1..12) {
            sb.append(digitos[3])
        } else if (mesNum > 12) {
            val actual = sb.substring(0, 3)
            sb.clear()
            sb.append(actual).append("12")
        } else {
            val actual = sb.substring(0, 3)
            sb.clear()
            sb.append(actual).append("01")
        }
    }

    if (digitos.length > 4) sb.append('-')

    if (digitos.length > 4) {
        sb.append(digitos.drop(4))
    }

    val fechaResultado = sb.toString()

    if (fechaResultado.length == 10) {
        val partes = fechaResultado.split("-")
        val dia = partes[0].toIntOrNull() ?: 1
        val mes = partes[1].toIntOrNull() ?: 1
        val anio = partes[2].toIntOrNull() ?: 2026

        val maxDiasMes = when (mes) {
            2 -> if (esBisiesto(anio)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

        if (dia > maxDiasMes) {
            val diaAjustado = String.format(Locale.getDefault(), "%02d", maxDiasMes)
            val mesAjustado = String.format(Locale.getDefault(), "%02d", mes)
            return "$diaAjustado-$mesAjustado-$anio"
        }
    }

    return fechaResultado
}

private fun esBisiesto(anio: Int): Boolean {
    return (anio % 4 == 0 && anio % 100 != 0) || (anio % 400 == 0)
}

private fun formatearYValidarHora(digitos: String): String {
    val sb = StringBuilder()

    if (digitos.isNotEmpty()) {
        val h1 = digitos[0]
        if (h1 in '0'..'2') sb.append(h1) else sb.append('2')
    }
    if (digitos.length >= 2) {
        val horaNum = (sb[0].toString() + digitos[1]).toIntOrNull() ?: 0
        if (horaNum in 0..23) {
            sb.append(digitos[1])
        } else {
            sb.clear()
            sb.append("23")
        }
    }

    if (digitos.length > 2) sb.append(':')

    if (digitos.length >= 3) {
        val m1 = digitos[2]
        if (m1 in '0'..'5') sb.append(m1) else sb.append('5')
    }
    if (digitos.length >= 4) {
        val minNum = (sb.substring(3, 4) + digitos[3]).toIntOrNull() ?: 0
        if (minNum in 0..59) {
            sb.append(digitos[3])
        } else {
            val actual = sb.substring(0, 3)
            sb.clear()
            sb.append(actual).append("59")
        }
    }

    return sb.toString()
}

private fun esFechaValida(fecha: String): Boolean {
    if (!fecha.matches(Regex("\\d{2}-\\d{2}-\\d{4}"))) return false

    val formato = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).apply {
        isLenient = false
    }

    return try {
        formato.parse(fecha) != null
    } catch (_: Exception) {
        false
    }
}

private fun esHoraValida(hora: String): Boolean {
    if (!hora.matches(Regex("\\d{2}:\\d{2}"))) return false

    val partes = hora.split(":")
    val horas = partes[0].toInt()
    val minutos = partes[1].toInt()

    return horas in 0..23 && minutos in 0..59
}