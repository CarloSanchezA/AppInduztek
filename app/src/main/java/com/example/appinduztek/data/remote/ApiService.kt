package com.example.appinduztek.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

/**
 * Rutas REST del backend Spring Boot.
 *
 * Las sincronizaciones usan PUT /api/<recurso> (sin id): el servidor busca el
 * registro por su uuid y lo crea o actualiza. Asi el telefono nunca necesita
 * conocer los id autoincrementales del servidor.
 */
interface ApiService {

    // ---------- Usuarios ----------

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(@Body request: LoginRequestDto): UsuarioDto

    @PUT("api/usuarios")
    suspend fun guardarUsuario(@Body usuario: UsuarioDto): UsuarioDto

    // ---------- Pruebas ----------

    @GET("api/pruebas")
    suspend fun obtenerPruebas(): List<PruebaDto>

    @PUT("api/pruebas")
    suspend fun guardarPrueba(@Body prueba: PruebaDto): PruebaDto

    // ---------- Mediciones ----------

    @GET("api/mediciones")
    suspend fun obtenerMediciones(): List<MedicionDto>

    @PUT("api/mediciones")
    suspend fun guardarMedicion(@Body medicion: MedicionDto): MedicionDto

    // ---------- Protocolos ----------

    @GET("api/protocolos")
    suspend fun obtenerProtocolos(): List<ProtocoloDto>

    @PUT("api/protocolos")
    suspend fun guardarProtocolo(@Body protocolo: ProtocoloDto): ProtocoloDto
}
