package com.example.appinduztek.data.sync

import com.example.appinduztek.data.MedicionRepository
import com.example.appinduztek.data.ProtocoloRepository
import com.example.appinduztek.data.PruebaRepository
import com.example.appinduztek.data.UsuarioEntity
import com.example.appinduztek.data.UsuarioRepository
import com.example.appinduztek.data.remote.ApiService
import com.example.appinduztek.data.remote.LoginRequestDto
import com.example.appinduztek.data.remote.RetrofitClient
import com.example.appinduztek.data.remote.aDto
import com.example.appinduztek.data.remote.aEntidad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Resultado de una sincronizacion, listo para mostrarse en la interfaz. */
data class ResultadoSincronizacion(
    val exitoso: Boolean,
    val subidos: Int = 0,
    val descargados: Int = 0,
    val mensaje: String = ""
)

/**
 * Sincroniza la base Room (telefono) con el backend Spring Boot + MySQL.
 *
 * Estrategia: el uuid es la clave comun entre ambos lados. Primero se suben los
 * datos locales con PUT /api/<recurso> (upsert por uuid) y luego se descargan
 * los del servidor para guardarlos con "guardarDesdeServidor".
 *
 * Las mediciones viajan con el uuid de su prueba (pruebaUuid), nunca con el id
 * autoincremental, porque ese id cambia entre el telefono y el servidor.
 */
class SincronizacionRepository(
    private val usuarioRepository: UsuarioRepository,
    private val pruebaRepository: PruebaRepository,
    private val medicionRepository: MedicionRepository,
    private val protocoloRepository: ProtocoloRepository,
    // Se resuelve en cada llamada para respetar la URL configurada en pantalla.
    private val api: () -> ApiService = { RetrofitClient.obtenerApi() }
) {

    /** Sube los datos locales y luego descarga los del servidor. */
    suspend fun sincronizarTodo(): ResultadoSincronizacion = withContext(Dispatchers.IO) {
        try {
            val servicio = api()
            val subidos = subirTodo(servicio)
            val descargados = descargarTodo(servicio)

            ResultadoSincronizacion(
                exitoso = true,
                subidos = subidos,
                descargados = descargados,
                mensaje = "Sincronizacion completada: $subidos enviados y $descargados recibidos."
            )
        } catch (e: Exception) {
            ResultadoSincronizacion(exitoso = false, mensaje = describirError(e))
        }
    }

    /**
     * Comprueba que el backend responde y devuelve la cantidad de usuarios del
     * servidor. Es lo que usa el botón "Probar conexión" de la pantalla de sync.
     */
    suspend fun probarConexion(): Int = withContext(Dispatchers.IO) {
        api().obtenerUsuarios().size
    }

    /**
     * Valida las credenciales contra el backend y guarda el usuario en Room.
     * Devuelve null si el servidor rechaza el login o no está disponible.
     */
    suspend fun iniciarSesionRemoto(usuario: String, clave: String): UsuarioEntity? =
        withContext(Dispatchers.IO) {
            try {
                val dto = api().iniciarSesion(LoginRequestDto(usuario.trim(), clave))
                val uuid = dto.uuid

                if (uuid.isNullOrBlank()) {
                    null
                } else {
                    dto.aEntidad().also { usuarioRepository.guardarDesdeServidor(it) }
                }
            } catch (e: Exception) {
                null
            }
        }

    private suspend fun subirTodo(servicio: ApiService): Int {
        var total = 0

        usuarioRepository.obtenerTodosLista().forEach { usuario ->
            if (usuario.uuid.isNotBlank()) {
                servicio.guardarUsuario(usuario.aDto())
                total++
            }
        }

        val pruebasLocales = pruebaRepository.obtenerTodasLista()

        pruebasLocales.forEach { prueba ->
            if (prueba.uuid.isNotBlank()) {
                servicio.guardarPrueba(prueba.aDto())
                total++
            }
        }

        val uuidPorIdPrueba = pruebasLocales.associate { it.id to it.uuid }

        medicionRepository.obtenerTodasLista().forEach { medicion ->
            val pruebaUuid = uuidPorIdPrueba[medicion.idPrueba]

            if (medicion.uuid.isNotBlank() && !pruebaUuid.isNullOrBlank()) {
                servicio.guardarMedicion(medicion.aDto(pruebaUuid))
                total++
            }
        }

        protocoloRepository.obtenerTodosLista().forEach { protocolo ->
            if (protocolo.uuid.isNotBlank()) {
                servicio.guardarProtocolo(protocolo.aDto())
                total++
            }
        }

        return total
    }

    private suspend fun descargarTodo(servicio: ApiService): Int {
        var total = 0

        servicio.obtenerUsuarios().forEach { dto ->
            if (!dto.uuid.isNullOrBlank()) {
                usuarioRepository.guardarDesdeServidor(dto.aEntidad())
                total++
            }
        }

        servicio.obtenerPruebas().forEach { dto ->
            if (!dto.uuid.isNullOrBlank()) {
                pruebaRepository.guardarDesdeServidor(dto.aEntidad())
                total++
            }
        }

        servicio.obtenerMediciones().forEach { dto ->
            val pruebaUuid = dto.pruebaUuid

            if (dto.uuid.isNullOrBlank() || pruebaUuid.isNullOrBlank()) {
                return@forEach
            }

            // Si la prueba aún no está en el telefono no se puede guardar la medición.
            val pruebaLocal = pruebaRepository.obtenerPorUuid(pruebaUuid) ?: return@forEach

            medicionRepository.guardarDesdeServidor(dto.aEntidad(pruebaLocal.id))
            total++
        }

        servicio.obtenerProtocolos().forEach { dto ->
            if (!dto.uuid.isNullOrBlank()) {
                protocoloRepository.guardarDesdeServidor(dto.aEntidad())
                total++
            }
        }

        return total
    }

    /** Traduce la excepción a un mensaje útil para el usuario. */
    fun describirError(e: Exception): String = when (e) {
        is UnknownHostException ->
            "No se encontró el servidor. Revisa la IP del backend en la URL."
        is ConnectException ->
            "No se pudo conectar. Verifica que el backend esté corriendo en el puerto 8080, " +
                "que el firewall de la PC lo permita y que el teléfono esté en la misma red Wi-Fi."
        is SocketTimeoutException ->
            "El servidor tardó demasiado en responder."
        is HttpException ->
            "El servidor respondió con error ${e.code()}."
        else ->
            e.message ?: "Error desconocido durante la sincronización."
    }
}
