package com.example.appinduztek.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appinduztek.ui.components.DialogoConfirmacion
import com.example.appinduztek.ui.components.EstadoPruebaChip
import com.example.appinduztek.viewmodel.PruebaViewModel

@Composable
fun HistorialPruebasScreen(
    viewModel: PruebaViewModel,
    onVolverClick: () -> Unit = {},
    onVerDetalleClick: (Int) -> Unit = {}
) {
    val pruebas by viewModel.pruebas.collectAsState()

    // La búsqueda se hace con una consulta SQL (LIKE) en PruebaDao.buscar()
    val busqueda by viewModel.busqueda.collectAsState()
    val pruebasFiltradas by viewModel.resultadosBusqueda.collectAsState()

    var pruebaAEliminar by remember { mutableStateOf<Int?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                text = "AppInduztek",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Historial de pruebas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Pruebas registradas: ${pruebas.size}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = busqueda,
                onValueChange = { viewModel.onBusquedaChange(it) },
                label = {
                    Text("Buscar prueba")
                },
                placeholder = {
                    Text("Cliente, técnico, equipo o estado")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (pruebasFiltradas.isEmpty()) {

                Text(
                    text = if (pruebas.isEmpty()) {
                        "Todavía no hay pruebas registradas."
                    } else {
                        "No se encontraron pruebas con esa búsqueda."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )

            } else {

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = pruebasFiltradas,
                        key = { it.id }
                    ) { prueba ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = "Prueba #${prueba.id}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text("Cliente: ${prueba.cliente}")

                                Text("Instalación: ${prueba.instalacion}")

                                Text("Ubicación: ${prueba.ubicacion}")

                                Text("Fecha: ${prueba.fecha}")

                                Text("Hora: ${prueba.hora}")

                                Text(
                                    text = "Técnico: ${prueba.tecnicoResponsable}"
                                )

                                Text(
                                    text = "Equipo: ${prueba.equipo.tipo}"
                                )

                                Text(
                                    text = "Código: ${prueba.equipo.codigo}"
                                )

                                EstadoPruebaChip(estado = prueba.estado)

                                Text(
                                    text = "Mediciones: ${prueba.mediciones.size}",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = { pruebaAEliminar = prueba.id }
                                    ) {
                                        Text(
                                            text = "Eliminar",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            onVerDetalleClick(prueba.id)
                                        }
                                    ) {
                                        Text("Ver detalle")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al panel")
            }
        }
    }

    pruebaAEliminar?.let { id ->
        DialogoConfirmacion(
            titulo = "Eliminar prueba",
            mensaje = "¿Eliminar la prueba #$id? Se borrarán también sus mediciones y fotos.",
            onConfirmar = {
                viewModel.eliminarPrueba(id)
                pruebaAEliminar = null
            },
            onCancelar = { pruebaAEliminar = null }
        )
    }
}
