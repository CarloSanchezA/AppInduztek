package com.example.appinduztek.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.appinduztek.data.ThemePreferencesRepository
import com.example.appinduztek.ui.theme.ThemeMode
import kotlinx.coroutines.flow.StateFlow

/** Expone y modifica la preferencia de tema de la app. */
class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ThemePreferencesRepository.obtenerInstancia(application)

    val modoTema: StateFlow<ThemeMode> = repositorio.modoTema

    fun cambiarModo(modo: ThemeMode) {
        repositorio.guardarModoTema(modo)
    }

    fun alternarModo() {
        cambiarModo(modoTema.value.siguiente())
    }
}
