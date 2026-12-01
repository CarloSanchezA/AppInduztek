package com.example.appinduztek.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.appinduztek.ui.theme.AppMotion
import com.example.appinduztek.ui.theme.extendedColors

/**
 * Mensaje de resultado (éxito o error) que aparece y desaparece con animación.
 *
 * - Se oculta cuando [mensaje] está vacío.
 * - Conserva el último texto mientras se anima la salida, para que no
 *   "parpadee" en blanco.
 * - Usa liveRegion para que TalkBack lo lea automáticamente.
 */
@Composable
fun MensajeAnimado(
    mensaje: String,
    esExito: Boolean,
    modifier: Modifier = Modifier
) {
    val ultimo = remember { UltimoMensaje() }
    if (mensaje.isNotBlank()) {
        ultimo.texto = mensaje
        ultimo.exito = esExito
    }

    AnimatedVisibility(
        visible = mensaje.isNotBlank(),
        modifier = modifier,
        enter = fadeIn(tween(AppMotion.DURACION_MEDIA)) +
                expandVertically(tween(AppMotion.DURACION_MEDIA, easing = AppMotion.EntradaEnfatizada)),
        exit = fadeOut(tween(AppMotion.DURACION_CORTA)) +
                shrinkVertically(tween(AppMotion.DURACION_MEDIA, easing = AppMotion.SalidaEnfatizada))
    ) {
        val fondoObjetivo = if (ultimo.exito) {
            MaterialTheme.extendedColors.successContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        }
        val textoObjetivo = if (ultimo.exito) {
            MaterialTheme.extendedColors.onSuccessContainer
        } else {
            MaterialTheme.colorScheme.onErrorContainer
        }

        val fondo by animateColorAsState(
            targetValue = fondoObjetivo,
            animationSpec = tween(AppMotion.DURACION_MEDIA),
            label = "fondoMensaje"
        )
        val colorTexto by animateColorAsState(
            targetValue = textoObjetivo,
            animationSpec = tween(AppMotion.DURACION_MEDIA),
            label = "textoMensaje"
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            color = fondo,
            contentColor = colorTexto,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = ultimo.texto,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

/** Contenedor simple (no observable) para recordar el último mensaje mostrado. */
private class UltimoMensaje {
    var texto: String = ""
    var exito: Boolean = false
}
