package com.example.appinduztek.fakes

import com.example.appinduztek.data.remote.ApiService
import com.example.appinduztek.data.remote.LoginRequestDto
import com.example.appinduztek.data.remote.MedicionDto
import com.example.appinduztek.data.remote.ProtocoloDto
import com.example.appinduztek.data.remote.PruebaDto
import com.example.appinduztek.data.remote.UsuarioDto
import java.io.IOException
import java.net.ConnectException

/**
 * Backend Spring Boot falso, completamente en memoria.
 *
 * [usuarios], [pruebas], [mediciones] y [protocolos] son lo que "hay en MySQL":
 * lo que devuelven los GET. Las listas *Subidos* registran lo que la app envio
 * con los PUT, para poder comprobarlo en las aserciones.
 * Con [sinConexion] = true todas las llamadas fallan igual que si el servidor
 * estuviera apagado.
 */
class FakeApiService(
    var usuarios: List<UsuarioDto> = emptyList(),
    var pruebas: List<PruebaDto> = emptyList(),
    var mediciones: List<MedicionDto> = emptyList(),
    var protocolos: List<ProtocoloDto> = emptyList(),
    var sinConexion: Boolean = false
) : ApiService {

    val usuariosSubidos = mutableListOf<UsuarioDto>()
    val pruebasSubidas = mutableListOf<PruebaDto>()
    val medicionesSubidas = mutableListOf<MedicionDto>()
    val protocolosSubidos = mutableListOf<ProtocoloDto>()

    /** Orden real de las llamadas: sirve para comprobar que primero se sube. */
    val llamadas = mutableListOf<String>()

    private fun revisarConexion() {
        if (sinConexion) {
            throw ConnectException("Failed to connect to /10.0.2.2:8080")
        }
    }

    // ---------- Usuarios ----------

    override suspend fun obtenerUsuarios(): List<UsuarioDto> {
        revisarConexion()
        llamadas += "GET usuarios"
        return usuarios
    }

    override suspend fun iniciarSesion(request: LoginRequestDto): UsuarioDto {
        revisarConexion()
        llamadas += "POST login"

        return usuarios.firstOrNull {
            it.usuario == request.usuario && it.clave == request.clave
        } ?: throw IOException("401 Unauthorized")
    }

    override suspend fun guardarUsuario(usuario: UsuarioDto): UsuarioDto {
        revisarConexion()
        llamadas += "PUT usuarios"
        usuariosSubidos += usuario
        return usuario
    }

    // ---------- Pruebas ----------

    override suspend fun obtenerPruebas(): List<PruebaDto> {
        revisarConexion()
        llamadas += "GET pruebas"
        return pruebas
    }

    override suspend fun guardarPrueba(prueba: PruebaDto): PruebaDto {
        revisarConexion()
        llamadas += "PUT pruebas"
        pruebasSubidas += prueba
        return prueba
    }

    // ---------- Mediciones ----------

    override suspend fun obtenerMediciones(): List<MedicionDto> {
        revisarConexion()
        llamadas += "GET mediciones"
        return mediciones
    }

    override suspend fun guardarMedicion(medicion: MedicionDto): MedicionDto {
        revisarConexion()
        llamadas += "PUT mediciones"
        medicionesSubidas += medicion
        return medicion
    }

    // ---------- Protocolos ----------

    override suspend fun obtenerProtocolos(): List<ProtocoloDto> {
        revisarConexion()
        llamadas += "GET protocolos"
        return protocolos
    }

    override suspend fun guardarProtocolo(protocolo: ProtocoloDto): ProtocoloDto {
        revisarConexion()
        llamadas += "PUT protocolos"
        protocolosSubidos += protocolo
        return protocolo
    }
}
