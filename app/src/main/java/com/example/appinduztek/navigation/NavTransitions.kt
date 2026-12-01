package com.example.appinduztek.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry
import com.example.appinduztek.ui.theme.AppMotion

/*
 * Transiciones entre pantallas (patrón "shared axis X" de Material):
 * al avanzar, la nueva pantalla entra desde la derecha; al volver, desde la
 * izquierda. Siempre combinadas con un fundido para que se sientan suaves.
 */

private typealias Escena = AnimatedContentTransitionScope<NavBackStackEntry>

private const val DESPLAZAMIENTO = 0.15f

internal val entradaAvanzar: Escena.() -> EnterTransition = {
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(AppMotion.DURACION_MEDIA, easing = AppMotion.EntradaEnfatizada),
        initialOffset = { (it * DESPLAZAMIENTO).toInt() }
    ) + fadeIn(tween(AppMotion.DURACION_MEDIA))
}

internal val salidaAvanzar: Escena.() -> ExitTransition = {
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(AppMotion.DURACION_MEDIA, easing = AppMotion.SalidaEnfatizada),
        targetOffset = { (it * DESPLAZAMIENTO).toInt() }
    ) + fadeOut(tween(AppMotion.DURACION_CORTA))
}

internal val entradaVolver: Escena.() -> EnterTransition = {
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(AppMotion.DURACION_MEDIA, easing = AppMotion.EntradaEnfatizada),
        initialOffset = { (it * DESPLAZAMIENTO).toInt() }
    ) + fadeIn(tween(AppMotion.DURACION_MEDIA))
}

internal val salidaVolver: Escena.() -> ExitTransition = {
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(AppMotion.DURACION_MEDIA, easing = AppMotion.SalidaEnfatizada),
        targetOffset = { (it * DESPLAZAMIENTO).toInt() }
    ) + fadeOut(tween(AppMotion.DURACION_CORTA))
}
