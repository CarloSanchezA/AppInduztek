package com.example.appinduztek.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appinduztek.data.AppDatabase
import com.example.appinduztek.data.MedicionRepository
import com.example.appinduztek.data.ProtocoloRepository
import com.example.appinduztek.data.PruebaRepository
import com.example.appinduztek.data.UsuarioRepository
import com.example.appinduztek.data.remote.DetectorServidor
import com.example.appinduztek.data.remote.RetrofitClient
import com.example.appinduztek.data.sync.SincronizacionRepository

/**
 * Fábrica única que entrega a cada ViewModel su repositorio de Room.
 *
 * [context] solo se usa para la búsqueda automática del backend en la red Wi-Fi.
 */
class AppViewModelFactory(
    private val database: AppDatabase,
    context: Context? = null
) : ViewModelProvider.Factory {

    private val contexto = context?.applicationContext

    private val usuarioRepository by lazy { UsuarioRepository(database.usuarioDao()) }
    private val pruebaRepository by lazy { PruebaRepository(database.pruebaDao()) }
    private val medicionRepository by lazy { MedicionRepository(database.medicionDao()) }
    private val protocoloRepository by lazy { ProtocoloRepository(database.protocoloDao()) }

    private val sincronizacionRepository by lazy {
        SincronizacionRepository(
            usuarioRepository = usuarioRepository,
            pruebaRepository = pruebaRepository,
            medicionRepository = medicionRepository,
            protocoloRepository = protocoloRepository,
            api = { RetrofitClient.obtenerApi() }
        )
    }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        val viewModel: ViewModel = when {

            modelClass.isAssignableFrom(UsuarioViewModel::class.java) ->
                UsuarioViewModel(usuarioRepository, sincronizacionRepository)

            modelClass.isAssignableFrom(PruebaViewModel::class.java) ->
                PruebaViewModel(pruebaRepository, medicionRepository)

            modelClass.isAssignableFrom(ProtocoloViewModel::class.java) ->
                ProtocoloViewModel(protocoloRepository)

            modelClass.isAssignableFrom(SincronizacionViewModel::class.java) ->
                SincronizacionViewModel(
                    repository = sincronizacionRepository,
                    buscarServidor = {
                        contexto?.let { DetectorServidor.detectar(it) }
                    }
                )

            else -> throw IllegalArgumentException(
                "ViewModel desconocido: ${modelClass.name}"
            )
        }

        @Suppress("UNCHECKED_CAST")
        return viewModel as T
    }
}
