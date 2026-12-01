package com.example.appinduztek.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/*
 * Tokens de movimiento centralizados (duraciones y curvas de Material 3).
 * Usar siempre estos valores en lugar de números sueltos en cada pantalla,
 * así toda la app se siente consistente y es fácil ajustar el ritmo.
 */
object AppMotion {
    const val DURACION_CORTA = 150
    const val DURACION_MEDIA = 300
    const val DURACION_LARGA = 450

    /** Retraso entre elementos en entradas escalonadas. */
    const val RETRASO_ESCALONADO = 60

    /** Curva "emphasized decelerate": elementos que entran. */
    val EntradaEnfatizada: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Curva "emphasized accelerate": elementos que salen. */
    val SalidaEnfatizada: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    /** Curva estándar para cambios de estado en el mismo lugar. */
    val Estandar: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}
