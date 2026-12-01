package com.example.appinduztek.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.example.appinduztek.data.crearArchivoFoto
import com.example.appinduztek.data.eliminarArchivoFoto

/**
 * Botón que abre la cámara del teléfono y guarda la foto en la
 * memoria interna de la app (filesDir/fotos).
 *
 * Cada foto usa un archivo nuevo, así cada medición conserva la suya.
 * Devuelve la ruta absoluta del archivo, que se guarda en la columna
 * fotoRuta de la tabla mediciones.
 */
@Composable
fun Camara(
    modifier: Modifier = Modifier,
    texto: String = "Tomar foto",
    onFotoTomada: (String) -> Unit
) {
    val context = LocalContext.current

    // Ruta del archivo que la cámara está llenando (sobrevive a rotaciones)
    var rutaPendiente by rememberSaveable { mutableStateOf<String?>(null) }

    val abrirCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { guardada ->
        val ruta = rutaPendiente
        rutaPendiente = null

        if (guardada && ruta != null) {
            onFotoTomada(ruta)
        } else {
            // Se canceló: borrar el archivo vacío
            eliminarArchivoFoto(ruta)
        }
    }

    Button(
        onClick = {
            try {
                val archivo = crearArchivoFoto(context)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    archivo
                )
                rutaPendiente = archivo.absolutePath
                abrirCamara.launch(uri)
            } catch (e: Exception) {
                rutaPendiente = null
                Toast.makeText(
                    context,
                    "No se pudo abrir la cámara.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        modifier = modifier.fillMaxWidth()
    ) {
        Text(texto)
    }
}
