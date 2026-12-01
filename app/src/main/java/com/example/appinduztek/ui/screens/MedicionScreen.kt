package com.example.appinduztek.ui.screens

import com.example.appinduztek.ui.components.MensajeAnimado
import androidx.compose.foundation.Image
import androidx.compose.runtime.collectAsState
import com.example.appinduztek.data.cargarMiniatura
import com.example.appinduztek.data.eliminarArchivoFoto
import com.example.appinduztek.ui.components.ListaMediciones
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appinduztek.model.Medicion
import com.example.appinduztek.viewmodel.PruebaViewModel

@Composable
fun MedicionScreen(
    idPrueba: Int,
    viewModel: PruebaViewModel,
    onVolverClick: () -> Unit = {}
) {
    // Se lee desde Room y se actualiza sola al guardar/editar/eliminar
    val pruebas by viewModel.pruebas.collectAsState()
    val prueba = pruebas.find { it.id == idPrueba }

    var tipo by rememberSaveable(idPrueba) {
        mutableStateOf("")
    }

    var valor by rememberSaveable(idPrueba) {
        mutableStateOf("")
    }

    var unidad by rememberSaveable(idPrueba) {
        mutableStateOf("")
    }

    var observaciones by rememberSaveable(idPrueba) {
        mutableStateOf("")
    }

    var mensaje by rememberSaveable(idPrueba) {
        mutableStateOf("")
    }

    var registroExitoso by rememberSaveable(idPrueba) {
        mutableStateOf(false)
    }
    // Ruta de la foto tomada para la medición en curso
    var fotoRuta by rememberSaveable(idPrueba) {
        mutableStateOf<String?>(null)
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
                text = "Registro de mediciones",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (prueba == null) {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "No se encontró la prueba #$idPrueba",
                            color = MaterialTheme.colorScheme.error
                        )

                        Text(
                            text = "Regresa al panel y verifica que la prueba esté registrada."
                        )
                    }
                }

            } else {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Información de la prueba",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Número: ${prueba.id}")
                        Text("Cliente: ${prueba.cliente}")
                        Text("Instalación: ${prueba.instalacion}")
                        Text("Equipo: ${prueba.equipo.tipo}")
                        Text("Código: ${prueba.equipo.codigo}")
                        Text("Técnico: ${prueba.tecnicoResponsable}")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Datos de la medición",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = tipo,
                            onValueChange = {
                                tipo = it
                                mensaje = ""
                            },
                            label = { Text("Tipo de medición") },
                            placeholder = {
                                Text("Ej.: Resistencia")
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = valor,
                            onValueChange = {
                                valor = it
                                mensaje = ""
                            },
                            label = { Text("Valor medido") },
                            placeholder = {
                                Text("Ej.: 15.5")
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = unidad,
                            onValueChange = {
                                unidad = it
                                mensaje = ""
                            },
                            label = { Text("Unidad de medida") },
                            placeholder = {
                                Text("Ej.: Ω, V o A")
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = observaciones,
                            onValueChange = {
                                observaciones = it
                                mensaje = ""
                            },
                            label = { Text("Observaciones") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        Camara(
                            texto = if (fotoRuta == null) "Tomar foto" else "Tomar otra foto",
                            onFotoTomada = { ruta ->
                                // Si ya había una foto sin guardar, se reemplaza
                                eliminarArchivoFoto(fotoRuta)
                                fotoRuta = ruta
                                mensaje = "Foto tomada. Se guardará junto con la medición."
                                registroExitoso = true
                            }
                        )

                        fotoRuta?.let { ruta ->
                            val bitmap = remember(ruta) { cargarMiniatura(ruta) }

                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Foto de la medición",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                )
                            }

                            TextButton(
                                onClick = {
                                    eliminarArchivoFoto(ruta)
                                    fotoRuta = null
                                    mensaje = ""
                                }
                            ) {
                                Text("Quitar foto")
                            }
                        }

                        Button(
                            onClick = {
                                val valorNumerico = valor
                                    .trim()
                                    .replace(',', '.')
                                    .toDoubleOrNull()

                                when {
                                    tipo.isBlank() -> {
                                        mensaje = "Ingresa el tipo de medición."
                                        registroExitoso = false
                                    }

                                    valorNumerico == null ||
                                            !valorNumerico.isFinite() -> {
                                        mensaje = "Ingresa un valor numérico válido."
                                        registroExitoso = false
                                    }

                                    unidad.isBlank() -> {
                                        mensaje = "Ingresa la unidad de medida."
                                        registroExitoso = false
                                    }

                                    else -> {
                                        val nuevaMedicion = Medicion(
                                            tipo = tipo.trim(),
                                            valor = valorNumerico,
                                            unidad = unidad.trim(),
                                            observaciones = observaciones.trim(),
                                            fotoRuta = fotoRuta
                                        )

                                        val guardado = viewModel.agregarMedicion(
                                            idPrueba = idPrueba,
                                            medicion = nuevaMedicion
                                        )

                                        if (guardado) {
                                            mensaje = "Medición guardada correctamente."
                                            registroExitoso = true

                                            tipo = ""
                                            valor = ""
                                            unidad = ""
                                            observaciones = ""
                                            // La foto ya quedó asociada a la medición guardada
                                            fotoRuta = null
                                        } else {
                                            mensaje = "No se pudo guardar la medición."
                                            registroExitoso = false
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Guardar medición")
                        }

                        MensajeAnimado(
                            mensaje = mensaje,
                            esExito = registroExitoso
                        )
                    }
                }

                // Mediciones ya guardadas en la base de datos (editar / eliminar)
                ListaMediciones(
                    mediciones = prueba.mediciones,
                    onActualizar = { medicion ->
                        viewModel.actualizarMedicion(idPrueba, medicion)
                    },
                    onEliminar = { medicion ->
                        viewModel.eliminarMedicion(idPrueba, medicion)
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver")
            }
        }
    }
}