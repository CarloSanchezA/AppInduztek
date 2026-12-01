package com.example.appinduztek.data

import android.content.Context
import androidx.core.content.edit
import com.example.appinduztek.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guarda la preferencia de tema (Sistema / Claro / Oscuro) en SharedPreferences
 * y la expone como StateFlow para que la UI reaccione al instante.
 *
 * Es un singleton para que todas las pantallas compartan el mismo estado.
 */
class ThemePreferencesRepository private constructor(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NOMBRE_ARCHIVO, Context.MODE_PRIVATE)

    private val _modoTema = MutableStateFlow(leerModoGuardado())
    val modoTema: StateFlow<ThemeMode> = _modoTema.asStateFlow()

    fun guardarModoTema(modo: ThemeMode) {
        prefs.edit { putString(CLAVE_MODO, modo.name) }
        _modoTema.value = modo
    }

    private fun leerModoGuardado(): ThemeMode {
        val guardado = prefs.getString(CLAVE_MODO, null)
        return ThemeMode.entries.firstOrNull { it.name == guardado } ?: ThemeMode.SISTEMA
    }

    companion object {
        private const val NOMBRE_ARCHIVO = "preferencias_tema"
        private const val CLAVE_MODO = "modo_tema"

        @Volatile
        private var instancia: ThemePreferencesRepository? = null

        fun obtenerInstancia(context: Context): ThemePreferencesRepository =
            instancia ?: synchronized(this) {
                instancia ?: ThemePreferencesRepository(context).also { instancia = it }
            }
    }
}
