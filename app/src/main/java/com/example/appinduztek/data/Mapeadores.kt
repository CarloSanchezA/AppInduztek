package com.example.appinduztek.data

import com.example.appinduztek.model.Equipo
import com.example.appinduztek.model.Medicion
import com.example.appinduztek.model.Protocolo
import com.example.appinduztek.model.Prueba

/*
 * Conversión entre las tablas de Room (Entity) y los modelos
 * que usan las pantallas (model).
 */

fun PruebaEntity.aModelo(mediciones: List<Medicion> = emptyList()): Prueba =
    Prueba(
        id = id,
        cliente = cliente,
        instalacion = instalacion,
        ubicacion = ubicacion,
        fecha = fecha,
        hora = hora,
        tecnicoResponsable = tecnicoResponsable,
        equipo = Equipo(
            tipo = tipoEquipo,
            codigo = codigoEquipo,
            marca = marcaEquipo,
            modelo = modeloEquipo,
            numeroSerie = numeroSerieEquipo
        ),
        mediciones = mediciones,
        observaciones = observaciones,
        estado = estado
    )

fun Prueba.aEntidad(): PruebaEntity =
    PruebaEntity(
        id = id,
        cliente = cliente.trim(),
        instalacion = instalacion.trim(),
        ubicacion = ubicacion.trim(),
        fecha = fecha.trim(),
        hora = hora.trim(),
        tecnicoResponsable = tecnicoResponsable.trim(),
        tipoEquipo = equipo.tipo.trim(),
        codigoEquipo = equipo.codigo.trim(),
        marcaEquipo = equipo.marca.trim(),
        modeloEquipo = equipo.modelo.trim(),
        numeroSerieEquipo = equipo.numeroSerie.trim(),
        observaciones = observaciones.trim(),
        estado = estado
    )

fun MedicionEntity.aModelo(): Medicion =
    Medicion(
        id = id,
        tipo = tipo,
        valor = valor,
        unidad = unidad,
        observaciones = observaciones,
        fotoRuta = fotoRuta
    )

fun Medicion.aEntidad(idPrueba: Int): MedicionEntity =
    MedicionEntity(
        id = id,
        idPrueba = idPrueba,
        tipo = tipo.trim(),
        valor = valor,
        unidad = unidad.trim(),
        observaciones = observaciones.trim(),
        fotoRuta = fotoRuta
    )

fun ProtocoloEntity.aModelo(): Protocolo =
    Protocolo(
        id = id,
        nombre = nombre,
        descripcion = descripcion,
        fechaModificacion = fechaModificacion
    )

fun Protocolo.aEntidad(): ProtocoloEntity =
    ProtocoloEntity(
        id = id,
        nombre = nombre.trim(),
        descripcion = descripcion.trim(),
        fechaModificacion = fechaModificacion.trim()
    )
