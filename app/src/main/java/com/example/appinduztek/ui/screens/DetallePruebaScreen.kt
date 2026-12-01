package com.example.appinduztek.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import com.example.appinduztek.ui.components.DialogoConfirmacion
import com.example.appinduztek.ui.components.EstadoPruebaChip
import com.example.appinduztek.ui.components.ListaMediciones
import com.example.appinduztek.viewmodel.PruebaViewModel

/**
 * Detalle de una prueba (vista del administrador).
 * Permite: ver datos y mediciones (READ), cambiar estado / editar (UPDATE)
 * y eliminar la prueba o sus mediciones (DELETE).
 */
@Composable
fun DetallePruebaScreen(
    idPrueba: Int,
    viewModel: PruebaViewModel,
    onAgregarMedicionClick: () -> Unit,
    onEditarPruebaClick: () -> Unit,
    onVolverClick: () -> Unit
) {
    val pruebas by viewModel.pruebas.collectAsState()
    val prueba = pruebas.find { it.id == idPrueba }

    var menuEstadoAbierto by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }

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
                text = "Detalle de la prueba #$idPrueba",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (prueba == null) {
                Text("No se encontró la prueba.")
            } else {

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Cliente: ${prueba.cliente}")
                        Text("Instalación: ${prueba.instalacion}")
                        Text("Ubicación: ${prueba.ubicacion}")
                        Text("Fecha: ${prueba.fecha}")
                        Text("Hora: ${prueba.hora}")
                        Text("Técnico: ${prueba.tecnicoResponsable}")
                        Text("Equipo: ${prueba.equipo.tipo}")
                        Text("Código: ${prueba.equipo.codigo}")
                        Text("Marca: ${prueba.equipo.marca}")
                        Text("Modelo: ${prueba.equipo.modelo}")
                        Text("Número de serie: ${prueba.equipo.numeroSerie}")

                        if (prueba.observaciones.isNotBlank()) {
                            Text("Observaciones: ${prueba.observaciones}")
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EstadoPruebaChip(estado = prueba.estado)

                            // UPDATE: cambiar estado
                            Box {
                                TextButton(onClick = { menuEstadoAbierto = true }) {
                                    Text("Cambiar estado")
                                }
                                DropdownMenu(
                                    expanded = menuEstadoAbierto,
                                    onDismissRequest = { menuEstadoAbierto = false }
                                ) {
                                    PruebaViewModel.ESTADOS.forEach { estado ->
                                        DropdownMenuItem(
                                            text = { Text(estado) },
                                            enabled = estado != prueba.estado,
                                            onClick = {
                                                viewModel.cambiarEstadoPrueba(prueba.id, estado)
                                                menuEstadoAbierto = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditarPruebaClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Editar prueba")
                    }

                    OutlinedButton(
                        onClick = { confirmarEliminar = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }

                ListaMediciones(
                    mediciones = prueba.mediciones,
                    onActualizar = { medicion ->
                        viewModel.actualizarMedicion(prueba.id, medicion)
                    },
                    onEliminar = { medicion ->
                        viewModel.eliminarMedicion(prueba.id, medicion)
                    }
                )

                Button(
                    onClick = onAgregarMedicionClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar medición")
                }
            }

            TextButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }

    if (confirmarEliminar && prueba != null) {
        DialogoConfirmacion(
            titulo = "Eliminar prueba",
            mensaje = "¿Eliminar la prueba #${prueba.id} de ${prueba.cliente}? " +
                    "Se borrarán también sus ${prueba.mediciones.size} mediciones y fotos.",
            onConfirmar = {
                confirmarEliminar = false
                viewModel.eliminarPrueba(prueba.id)
                onVolverClick()
            },
            onCancelar = { confirmarEliminar = false }
        )
    }
}
