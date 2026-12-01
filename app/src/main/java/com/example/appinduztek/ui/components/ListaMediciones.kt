package com.example.appinduztek.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appinduztek.data.cargarMiniatura
import com.example.appinduztek.data.eliminarArchivoFoto
import com.example.appinduztek.model.Medicion
import com.example.appinduztek.ui.screens.Camara

/**
 * Lista de mediciones guardadas con opciones de editar y eliminar.
 */
@Composable
fun ListaMediciones(
    mediciones: List<Medicion>,
    onActualizar: (Medicion) -> Boolean,
    onEliminar: (Medicion) -> Unit,
    modifier: Modifier = Modifier
) {
    var medicionEnEdicion by remember { mutableStateOf<Medicion?>(null) }
    var medicionAEliminar by remember { mutableStateOf<Medicion?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Mediciones registradas (${mediciones.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (mediciones.isEmpty()) {
            Text("Todavía no hay mediciones.")
        }

        mediciones.forEachIndexed { index, medicion ->
            AparicionAnimada(indice = index) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${index + 1}. ${medicion.tipo}: ${medicion.valor} ${medicion.unidad}",
                            fontWeight = FontWeight.SemiBold
                        )

                        if (medicion.observaciones.isNotBlank()) {
                            Text(
                                text = medicion.observaciones,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        FotoMedicion(ruta = medicion.fotoRuta, alto = 160)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { medicionEnEdicion = medicion }) {
                                Text("Editar")
                            }
                            TextButton(onClick = { medicionAEliminar = medicion }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    medicionEnEdicion?.let { medicion ->
        DialogoEditarMedicion(
            medicion = medicion,
            onGuardar = { actualizada ->
                if (onActualizar(actualizada)) medicionEnEdicion = null
            },
            onCancelar = { medicionEnEdicion = null }
        )
    }

    medicionAEliminar?.let { medicion ->
        DialogoConfirmacion(
            titulo = "Eliminar medición",
            mensaje = "¿Eliminar la medición \"${medicion.tipo}\"? También se borrará su foto.",
            onConfirmar = {
                onEliminar(medicion)
                medicionAEliminar = null
            },
            onCancelar = { medicionAEliminar = null }
        )
    }
}

/**
 * Muestra la foto guardada de una medición (si existe).
 */
@Composable
fun FotoMedicion(ruta: String?, alto: Int = 200) {
    if (ruta.isNullOrBlank()) return

    val bitmap = remember(ruta) { cargarMiniatura(ruta, ladoMaximo = 800) }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto de la medición",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(alto.dp)
        )
    } else {
        Text(
            text = "La foto ya no está disponible.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun DialogoEditarMedicion(
    medicion: Medicion,
    onGuardar: (Medicion) -> Unit,
    onCancelar: () -> Unit
) {
    var tipo by rememberSaveable(medicion.id) { mutableStateOf(medicion.tipo) }
    var valor by rememberSaveable(medicion.id) { mutableStateOf(medicion.valor.toString()) }
    var unidad by rememberSaveable(medicion.id) { mutableStateOf(medicion.unidad) }
    var observaciones by rememberSaveable(medicion.id) { mutableStateOf(medicion.observaciones) }
    var fotoRuta by rememberSaveable(medicion.id) { mutableStateOf(medicion.fotoRuta) }
    var error by remember { mutableStateOf("") }

    // Si se tomó una foto nueva y se cancela, se borra para no dejar basura
    fun descartarFotoNueva() {
        if (fotoRuta != medicion.fotoRuta) eliminarArchivoFoto(fotoRuta)
    }

    AlertDialog(
        onDismissRequest = {
            descartarFotoNueva()
            onCancelar()
        },
        title = { Text("Editar medición") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tipo,
                    onValueChange = { tipo = it; error = "" },
                    label = { Text("Tipo de medición") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it; error = "" },
                    label = { Text("Valor medido") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = unidad,
                    onValueChange = { unidad = it; error = "" },
                    label = { Text("Unidad de medida") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = observaciones,
                    onValueChange = { observaciones = it },
                    label = { Text("Observaciones") },
                    minLines = 2
                )

                FotoMedicion(ruta = fotoRuta, alto = 140)

                Camara(
                    texto = if (fotoRuta == null) "Agregar foto" else "Cambiar foto",
                    onFotoTomada = { ruta ->
                        descartarFotoNueva()
                        fotoRuta = ruta
                    }
                )

                if (fotoRuta != null) {
                    TextButton(onClick = {
                        descartarFotoNueva()
                        fotoRuta = null
                    }) {
                        Text("Quitar foto")
                    }
                }

                if (error.isNotBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val numero = valor.trim().replace(',', '.').toDoubleOrNull()
                when {
                    tipo.isBlank() -> error = "Ingresa el tipo de medición."
                    numero == null || !numero.isFinite() -> error = "Ingresa un valor numérico válido."
                    unidad.isBlank() -> error = "Ingresa la unidad de medida."
                    else -> onGuardar(
                        medicion.copy(
                            tipo = tipo.trim(),
                            valor = numero,
                            unidad = unidad.trim(),
                            observaciones = observaciones.trim(),
                            fotoRuta = fotoRuta
                        )
                    )
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                descartarFotoNueva()
                onCancelar()
            }) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Diálogo genérico para confirmar acciones de eliminación.
 */
@Composable
fun DialogoConfirmacion(
    titulo: String,
    mensaje: String,
    textoConfirmar: String = "Eliminar",
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(textoConfirmar, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
