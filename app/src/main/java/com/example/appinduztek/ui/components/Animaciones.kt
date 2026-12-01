package com.example.appinduztek.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.appinduztek.ui.theme.AppMotion

/**
 * Hace aparecer su contenido con un fundido + deslizamiento hacia arriba
 * la primera vez que se compone.
 *
 * @param indice posición del elemento en un grupo; cada índice se retrasa
 *        un poco para lograr un efecto escalonado (menús, encabezados).
 */
@Composable
fun AparicionAnimada(
    modifier: Modifier = Modifier,
    indice: Int = 0,
    content: @Composable () -> Unit
) {
    // MutableTransitionState(false) -> true dispara la animación al entrar.
    val estadoVisible = remember {
        MutableTransitionState(false).apply { targetState = true }
    }

    val retraso = indice * AppMotion.RETRASO_ESCALONADO

    AnimatedVisibility(
        visibleState = estadoVisible,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(
                durationMillis = AppMotion.DURACION_MEDIA,
                delayMillis = retraso,
                easing = AppMotion.EntradaEnfatizada
            )
        ) + slideInVertically(
            animationSpec = tween(
                durationMillis = AppMotion.DURACION_LARGA,
                delayMillis = retraso,
                easing = AppMotion.EntradaEnfatizada
            ),
            initialOffsetY = { altura -> altura / 3 }
        ),
        exit = fadeOut(tween(AppMotion.DURACION_CORTA))
    ) {
        content()
    }
}
