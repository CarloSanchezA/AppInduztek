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
import androidx.compose.ui.Alignment
import com.example.appinduztek.ui.components.AparicionAnimada
import com.example.appinduztek.ui.components.EstadoPruebaChip
import com.example.appinduztek.ui.components.SelectorTema
import com.example.appinduztek.ui.theme.ThemeMode
import com.example.appinduztek.viewmodel.PruebaViewModel

@Composable
fun TecnicoScreen(
    nombreTecnico: String,
    viewModel: PruebaViewModel,
    onRealizarMedicionClick: (Int) -> Unit = {},
    onCerrarSesionClick: () -> Unit = {},
    onSincronizarClick: () -> Unit = {},
    modoTema: ThemeMode = ThemeMode.SISTEMA,
    onCambiarModoTema: (ThemeMode) -> Unit = {}
) {
    val todasLasPruebas by viewModel.pruebas.collectAsState()

    var busqueda by remember {
        mutableStateOf("")
    }

    val pruebasAsignadas = todasLasPruebas.filter { prueba ->
        prueba.tecnicoResponsable.equals(
            nombreTecnico,
            ignoreCase = true
        ) &&
                (
                        prueba.cliente.contains(busqueda, ignoreCase = true) ||
                                prueba.instalacion.contains(busqueda, ignoreCase = true) ||
                                prueba.estado.contains(busqueda, ignoreCase = true)
                        )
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

            SelectorTema(
                modoActual = modoTema,
                onCambiarModo = onCambiarModoTema,
                modifier = Modifier.align(Alignment.End)
            )

            Text(
                text = "AppInduztek",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Panel del técnico",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Técnico: $nombreTecnico",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Mis pruebas asignadas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = {
                    Text("Buscar prueba")
                },
                placeholder = {
                    Text("Cliente, instalación o estado")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (pruebasAsignadas.isEmpty()) {

                Text(
                    text = if (busqueda.isBlank()) {
                        "No tienes pruebas asignadas actualmente."
                    } else {
                        "No se encontraron pruebas."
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
                        items = pruebasAsignadas,
                        key = { it.id }
                    ) { prueba ->

                        Card(
                            // animateItem: anima reordenamientos, altas y bajas
                            // al filtrar con la búsqueda.
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    text = "Equipo: ${prueba.equipo.tipo}"
                                )

                                EstadoPruebaChip(estado = prueba.estado)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {

                                    Button(
                                        onClick = {
                                            onRealizarMedicionClick(prueba.id)
                                        }
                                    ) {
                                        Text("Realizar medición")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onSincronizarClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sincronizar con el servidor")
            }

            TextButton(
                onClick = onCerrarSesionClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}