package com.example.appinduztek.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente HTTP unico de la app.
 *
 * URL por defecto: http://10.0.2.2:8080/ -> 10.0.2.2 es la PC anfitriona
 * vista desde el emulador de Android Studio. En un telefono fisico hay que
 * usar la IP local de la PC, por ejemplo http://192.168.1.10:8080/
 */
object RetrofitClient {

    const val URL_POR_DEFECTO = "http://10.0.2.2:8080/"

    private val clienteHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
            .build()
    }

    private var urlActual: String = URL_POR_DEFECTO
    private var servicio: ApiService? = null

    /** Devuelve el servicio apuntando a [baseUrl] (por defecto la del emulador). */
    fun obtenerApi(baseUrl: String = urlActual): ApiService {
        val normalizada = normalizar(baseUrl)
        val actual = servicio

        if (actual != null && normalizada == urlActual) {
            return actual
        }

        return crear(normalizada).also {
            urlActual = normalizada
            servicio = it
        }
    }

    /** Permite cambiar la IP del backend sin reiniciar la app. */
    fun cambiarUrl(baseUrl: String): ApiService {
        servicio = null
        return obtenerApi(baseUrl)
    }

    private fun crear(baseUrl: String): ApiService =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

    /**
     * Deja la URL lista para Retrofit: agrega "http://" si falta y la "/" final.
     * Tambien la usa DetectorServidor para probar cada IP de la red.
     */
    fun normalizar(baseUrl: String): String {
        var url = baseUrl.trim()

        if (url.isEmpty()) {
            return URL_POR_DEFECTO
        }

        if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) {
            url = "http://$url"
        }

        if (!url.endsWith("/")) {
            url = "$url/"
        }

        return url
    }
}
