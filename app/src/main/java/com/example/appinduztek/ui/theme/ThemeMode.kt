package com.example.appinduztek.ui.theme

/** Preferencia de tema elegida por el usuario. */
enum class ThemeMode(val etiqueta: String) {
    SISTEMA("Sistema"),
    CLARO("Claro"),
    OSCURO("Oscuro");

    /** Siguiente modo en el ciclo Sistema → Claro → Oscuro → Sistema. */
    fun siguiente(): ThemeMode = entries[(ordinal + 1) % entries.size]
}
