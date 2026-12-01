package com.example.appinduztek.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.appinduztek.ui.theme.AppMotion
import com.example.appinduztek.ui.theme.extendedColors

/** Tono semántico de un estado; decide los colores del chip. */
enum class TonoEstado { EXITO, ADVERTENCIA, INFO, NEUTRO, ERROR }

/** Traduce el estado textual de una prueba a un tono de color. */
fun tonoEstadoPrueba(estado: String): TonoEstado = when (estado.trim().lowercase()) {
    "completada" -> TonoEstado.EXITO
    "en proceso" -> TonoEstado.INFO
    "pendiente" -> TonoEstado.ADVERTENCIA
    else -> TonoEstado.NEUTRO
}

/**
 * Chip de estado con colores semánticos.
 * Si el estado cambia, el color y el texto se animan suavemente.
 */
@Composable
fun EstadoChip(
    texto: String,
    tono: TonoEstado,
    modifier: Modifier = Modifier
) {
    val (fondoObjetivo, textoObjetivo) = coloresDeTono(tono)

    val fondo by animateColorAsState(
        targetValue = fondoObjetivo,
        animationSpec = tween(AppMotion.DURACION_MEDIA, easing = AppMotion.Estandar),
        label = "fondoChip"
    )
    val colorTexto by animateColorAsState(
        targetValue = textoObjetivo,
        animationSpec = tween(AppMotion.DURACION_MEDIA, easing = AppMotion.Estandar),
        label = "textoChip"
    )

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = fondo,
        contentColor = colorTexto
    ) {
        AnimatedContent(
            targetState = texto,
            transitionSpec = {
                fadeIn(tween(AppMotion.DURACION_MEDIA)) togetherWith
                        fadeOut(tween(AppMotion.DURACION_CORTA))
            },
            label = "textoEstado"
        ) { valor ->
            Text(
                text = valor,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

/** Atajo para pruebas: EstadoPruebaChip("Pendiente"). */
@Composable
fun EstadoPruebaChip(estado: String, modifier: Modifier = Modifier) {
    EstadoChip(texto = estado, tono = tonoEstadoPrueba(estado), modifier = modifier)
}

@Composable
private fun coloresDeTono(tono: TonoEstado): Pair<Color, Color> {
    val esquema = MaterialTheme.colorScheme
    val extra = MaterialTheme.extendedColors
    return when (tono) {
        TonoEstado.EXITO -> extra.successContainer to extra.onSuccessContainer
        TonoEstado.ADVERTENCIA -> extra.warningContainer to extra.onWarningContainer
        TonoEstado.INFO -> esquema.primaryContainer to esquema.onPrimaryContainer
        TonoEstado.ERROR -> esquema.errorContainer to esquema.onErrorContainer
        TonoEstado.NEUTRO -> esquema.surfaceVariant to esquema.onSurfaceVariant
    }
}
