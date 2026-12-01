package com.example.appinduztek.data.remote

import android.content.Context
import android.net.ConnectivityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.Inet4Address
import java.util.concurrent.TimeUnit

/**
 * Busca el backend Spring Boot dentro de la red Wi-Fi local.
 *
 * Sirve para el caso del telefono fisico: la IP de la PC cambia segun la red
 * (192.168.1.x, 192.168.0.x, 10.0.0.x...) y escribirla a mano es incomodo.
 * La app toma su propia IP, deduce la red /24 y prueba el puerto 8080 en cada
 * equipo hasta encontrar uno que responda como nuestro backend.
 *
 * Solo se considera encontrado si GET /api/usuarios devuelve un arreglo JSON,
 * para no confundirlo con otro servicio que use el puerto 8080.
 */
object DetectorServidor {

    private const val PUERTO = 8080
    private const val EQUIPOS_POR_LOTE = 32

    private val clienteRapido: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(350, TimeUnit.MILLISECONDS)
            .readTimeout(600, TimeUnit.MILLISECONDS)
            .build()
    }

    /** Devuelve la URL del servidor (terminada en "/") o null si no hay ninguno. */
    suspend fun detectar(context: Context): String? = withContext(Dispatchers.IO) {
        // 1. Casos rapidos: la URL guardada y el host del emulador.
        val rapidas = listOf(
            ConfiguracionServidor.urlGuardada(),
            RetrofitClient.URL_POR_DEFECTO
        ).distinct()

        rapidas.firstNotNullOfOrNull { probar(it) }?.let { return@withContext it }

        // 2. Barrido de la red /24 del telefono.
        val ipLocal = ipLocal(context) ?: return@withContext null
        val prefijo = ipLocal.substringBeforeLast('.', "")

        if (prefijo.isEmpty()) {
            return@withContext null
        }

        for (lote in (1..254).chunked(EQUIPOS_POR_LOTE)) {
            val encontrado = coroutineScope {
                val tareas = lote.map { host ->
                    async { probar("http://$prefijo.$host:$PUERTO/") }
                }
                tareas.firstNotNullOfOrNull { it.await() }
            }

            if (encontrado != null) {
                return@withContext encontrado
            }
        }

        null
    }

    /** true si la URL responde como el backend de AppInduztek. */
    fun probar(baseUrl: String): String? {
        val normalizada = RetrofitClient.normalizar(baseUrl)

        return try {
            val peticion = Request.Builder()
                .url("${normalizada}api/usuarios")
                .get()
                .build()

            clienteRapido.newCall(peticion).execute().use { respuesta ->
                val cuerpo = respuesta.body?.string().orEmpty()

                if (respuesta.isSuccessful && cuerpo.trimStart().startsWith("[")) {
                    normalizada
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /** IP del telefono en la red actual (Wi-Fi), o null si no hay red. */
    private fun ipLocal(context: Context): String? {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return null

        val red = manager.activeNetwork ?: return null
        val propiedades = manager.getLinkProperties(red) ?: return null

        return propiedades.linkAddresses
            .map { it.address }
            .filterIsInstance<Inet4Address>()
            .firstOrNull { it.isSiteLocalAddress }
            ?.hostAddress
    }
}
