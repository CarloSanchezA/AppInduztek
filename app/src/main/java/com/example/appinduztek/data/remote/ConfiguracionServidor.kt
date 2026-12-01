package com.example.appinduztek.data.remote

import android.content.Context
import android.content.SharedPreferences

/**
 * Guarda la URL del backend en SharedPreferences.
 *
 * Sin esto, la direccion se perdia al cerrar la app y habia que escribir la IP
 * de la PC cada vez. En un telefono fisico la IP es la de la PC en la red Wi-Fi
 * (por ejemplo http://192.168.1.10:8080/), no la del emulador.
 *
 * Se inicializa una sola vez desde MainActivity; si no se inicializa,
 * [urlGuardada] devuelve la URL por defecto del emulador.
 */
object ConfiguracionServidor {

    private const val ARCHIVO = "appinduztek_config"
    private const val CLAVE_URL = "url_backend"

    @Volatile
    private var preferencias: SharedPreferences? = null

    fun inicializar(context: Context) {
        if (preferencias == null) {
            preferencias = context.applicationContext
                .getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        }
    }

    /** URL guardada o, si no hay ninguna, la del emulador. */
    fun urlGuardada(): String =
        preferencias?.getString(CLAVE_URL, null)
            ?.takeIf { it.isNotBlank() }
            ?: RetrofitClient.URL_POR_DEFECTO

    fun guardarUrl(url: String) {
        val limpia = url.trim()

        if (limpia.isNotEmpty()) {
            preferencias?.edit()?.putString(CLAVE_URL, limpia)?.apply()
        }
    }

    fun olvidarUrl() {
        preferencias?.edit()?.remove(CLAVE_URL)?.apply()
    }
}
