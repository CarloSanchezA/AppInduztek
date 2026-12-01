package com.example.appinduztek.data.remote

/**
 * DTOs que viajan por HTTP y que coinciden con las entidades JPA del backend
 * (backend/src/main/java/com/example/backend/model).
 *
 * Los campos son opcionales a proposito: Gson llena los objetos por reflexion,
 * asi que si un campo faltara en la respuesta no se rompe el parseo.
 */

data class UsuarioDto(
    val id: Int? = null,
    val uuid: String? = null,
    val nombre: String? = null,
    val usuario: String? = null,
    val clave: String? = null,
    val rol: String? = null,
    val activo: Boolean? = null
)

data class PruebaDto(
    val id: Int? = null,
    val uuid: String? = null,
    val cliente: String? = null,
    val instalacion: String? = null,
    val ubicacion: String? = null,
    val fecha: String? = null,
    val hora: String? = null,
    val tecnicoResponsable: String? = null,
    val tipoEquipo: String? = null,
    val codigoEquipo: String? = null,
    val marcaEquipo: String? = null,
    val modeloEquipo: String? = null,
    val numeroSerieEquipo: String? = null,
    val observaciones: String? = null,
    val estado: String? = null
)

data class MedicionDto(
    val id: Int? = null,
    val uuid: String? = null,
    val pruebaUuid: String? = null,
    val tipo: String? = null,
    val valor: Double? = null,
    val unidad: String? = null,
    val observaciones: String? = null,
    val fotoRuta: String? = null
)

data class ProtocoloDto(
    val id: Int? = null,
    val uuid: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val fechaModificacion: String? = null
)

data class LoginRequestDto(
    val usuario: String = "",
    val clave: String = ""
)

/** Cuerpo JSON que devuelve GlobalExceptionHandler ante un error. */
data class ErrorDto(
    val timestamp: String? = null,
    val status: Int? = null,
    val message: String? = null,
    val errors: Map<String, String>? = null
)
