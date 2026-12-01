package com.example.appinduztek.ui.screens

import com.example.appinduztek.ui.components.MensajeAnimado
import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appinduztek.viewmodel.ProtocoloViewModel
import java.util.Calendar

@Composable
fun ProtocolosScreen(
    viewModel: ProtocoloViewModel,
    onVolverClick: () -> Unit = {}
) {
    val protocolos by viewModel.protocolos.collectAsState()
    val protocolo by viewModel.protocoloActual.collectAsState()

    var mensaje by remember { mutableStateOf("") }
    var edicionActiva by remember { mutableStateOf(false) }
    var operacionCorrecta by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var mostrarDatePicker by remember { mutableStateOf(false) }

    if (mostrarDatePicker) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val fechaFormateada = String.format("%02d-%02d-%04d", selectedDay, selectedMonth + 1, selectedYear)
                viewModel.onFechaModificacionChange(fechaFormateada)
                mensaje = ""
                mostrarDatePicker = false
            },
            year,
            month,
            day
        ).apply {
            setOnCancelListener { mostrarDatePicker = false }
            show()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text(
                text = "AppInduztek",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Gestión de protocolos",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = protocolo.nombre,
                onValueChange = {
                    viewModel.onNombreChange(it)
                    mensaje = ""
                },
                label = { Text("Nombre del protocolo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = protocolo.descripcion,
                onValueChange = {
                    viewModel.onDescripcionChange(it)
                    mensaje = ""
                },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = protocolo.fechaModificacion,
                    onValueChange = { },
                    label = { Text("Fecha de modificación") },
                    placeholder = { Text("DD-MM-AAAA") },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { mostrarDatePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    operacionCorrecta = if (edicionActiva) {
                        viewModel.actualizarProtocolo()
                    } else {
                        viewModel.registrarProtocolo()
                    }

                    mensaje = when {
                        operacionCorrecta && edicionActiva ->
                            "Protocolo actualizado correctamente."

                        operacionCorrecta ->
                            "Protocolo registrado correctamente."

                        else ->
                            "Completa todos los campos y verifica que el nombre no esté repetido."
                    }

                    if (operacionCorrecta) {
                        edicionActiva = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (edicionActiva) {
                        "Guardar cambios"
                    } else {
                        "Registrar protocolo"
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = {
                    viewModel.limpiarFormulario()
                    edicionActiva = false
                    mensaje = ""
                    operacionCorrecta = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Limpiar formulario")
            }

            MensajeAnimado(
                mensaje = mensaje,
                esExito = operacionCorrecta
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Protocolos registrados: ${protocolos.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (protocolos.isEmpty()) {
                Text("Todavía no hay protocolos registrados.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = protocolos,
                        key = { it.id }
                    ) { item ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = item.nombre,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(item.descripcion)

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    "Última modificación: ${item.fechaModificacion}"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            viewModel.seleccionarProtocolo(item.id)
                                            edicionActiva = true
                                            mensaje = ""
                                            operacionCorrecta = false
                                        }
                                    ) {
                                        Text("Editar")
                                    }

                                    TextButton(
                                        onClick = {
                                            viewModel.eliminarProtocolo(item.id)

                                            if (protocolo.id == item.id) {
                                                viewModel.limpiarFormulario()
                                                edicionActiva = false
                                            }

                                            mensaje = "Protocolo eliminado."
                                            operacionCorrecta = true
                                        }
                                    ) {
                                        Text(
                                            text = "Eliminar",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al panel")
            }
        }
    }
}