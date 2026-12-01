package com.example.appinduztek.data.remote

import com.example.appinduztek.data.MedicionEntity
import com.example.appinduztek.data.ProtocoloEntity
import com.example.appinduztek.data.PruebaEntity
import com.example.appinduztek.data.UsuarioEntity

/*
 * Conversores entidad Room <-> DTO del backend.
 * Se usan valores por defecto para que una respuesta incompleta nunca
 * deje campos nulos en las entidades (que son no nulos en Kotlin).
 */

fun UsuarioEntity.aDto(): UsuarioDto = UsuarioDto(
    uuid = uuid,
    nombre = nombre,
    usuario = usuario,
    clave = clave,
    rol = rol,
    activo = activo
)

fun UsuarioDto.aEntidad(): UsuarioEntity = UsuarioEntity(
    uuid = uuid.orEmpty(),
    nombre = nombre.orEmpty(),
    usuario = usuario.orEmpty(),
    clave = clave.orEmpty(),
    rol = rol.orEmpty(),
    activo = activo ?: true
)

fun PruebaEntity.aDto(): PruebaDto = PruebaDto(
    uuid = uuid,
    cliente = cliente,
    instalacion = instalacion,
    ubicacion = ubicacion,
    fecha = fecha,
    hora = hora,
    tecnicoResponsable = tecnicoResponsable,
    tipoEquipo = tipoEquipo,
    codigoEquipo = codigoEquipo,
    marcaEquipo = marcaEquipo,
    modeloEquipo = modeloEquipo,
    numeroSerieEquipo = numeroSerieEquipo,
    observaciones = observaciones,
    estado = estado
)

fun PruebaDto.aEntidad(): PruebaEntity = PruebaEntity(
    uuid = uuid.orEmpty(),
    cliente = cliente.orEmpty(),
    instalacion = instalacion.orEmpty(),
    ubicacion = ubicacion.orEmpty(),
    fecha = fecha.orEmpty(),
    hora = hora.orEmpty(),
    tecnicoResponsable = tecnicoResponsable.orEmpty(),
    tipoEquipo = tipoEquipo.orEmpty(),
    codigoEquipo = codigoEquipo.orEmpty(),
    marcaEquipo = marcaEquipo.orEmpty(),
    modeloEquipo = modeloEquipo.orEmpty(),
    numeroSerieEquipo = numeroSerieEquipo.orEmpty(),
    observaciones = observaciones.orEmpty(),
    estado = estado ?: "Pendiente"
)

/** [pruebaUuid] es el uuid de la prueba duena de la medicion (no el id local). */
fun MedicionEntity.aDto(pruebaUuid: String): MedicionDto = MedicionDto(
    uuid = uuid,
    pruebaUuid = pruebaUuid,
    tipo = tipo,
    valor = valor,
    unidad = unidad,
    observaciones = observaciones,
    fotoRuta = fotoRuta
)

/** [idPrueba] es el id local de la prueba ya resuelta a partir de pruebaUuid. */
fun MedicionDto.aEntidad(idPrueba: Int): MedicionEntity = MedicionEntity(
    idPrueba = idPrueba,
    uuid = uuid.orEmpty(),
    tipo = tipo.orEmpty(),
    valor = valor ?: 0.0,
    unidad = unidad.orEmpty(),
    observaciones = observaciones.orEmpty(),
    fotoRuta = fotoRuta
)

fun ProtocoloEntity.aDto(): ProtocoloDto = ProtocoloDto(
    uuid = uuid,
    nombre = nombre,
    descripcion = descripcion,
    fechaModificacion = fechaModificacion
)

fun ProtocoloDto.aEntidad(): ProtocoloEntity = ProtocoloEntity(
    uuid = uuid.orEmpty(),
    nombre = nombre.orEmpty(),
    descripcion = descripcion.orEmpty(),
    fechaModificacion = fechaModificacion.orEmpty()
)
