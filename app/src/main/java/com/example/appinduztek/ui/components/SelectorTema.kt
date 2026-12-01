package com.example.appinduztek.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.appinduztek.ui.theme.AppMotion
import com.example.appinduztek.ui.theme.ThemeMode

/**
 * Chip para alternar el tema: Sistema → Claro → Oscuro.
 * El texto cambia con una animación de deslizamiento vertical.
 */
@Composable
fun SelectorTema(
    modoActual: ThemeMode,
    onCambiarModo: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    AssistChip(
        onClick = { onCambiarModo(modoActual.siguiente()) },
        modifier = modifier.semantics {
            contentDescription = "Cambiar tema. Tema actual: ${modoActual.etiqueta}"
        },
        label = {
            AnimatedContent(
                targetState = modoActual,
                transitionSpec = {
                    (slideInVertically(tween(AppMotion.DURACION_MEDIA)) { it } +
                            fadeIn(tween(AppMotion.DURACION_MEDIA))) togetherWith
                            (slideOutVertically(tween(AppMotion.DURACION_MEDIA)) { -it } +
                                    fadeOut(tween(AppMotion.DURACION_CORTA)))
                },
                label = "etiquetaTema"
            ) { modo ->
                Text("Tema: ${modo.etiqueta}")
            }
        }
    )
}
