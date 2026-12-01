package com.example.appinduztek.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "pruebas",
    indices = [Index(value = ["uuid"], unique = true)]
)
data class PruebaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cliente: String,
    val instalacion: String,
    val ubicacion: String,
    val fecha: String,
    val hora: String,
    val tecnicoResponsable: String,
    val tipoEquipo: String,
    val codigoEquipo: String,
    val marcaEquipo: String,
    val modeloEquipo: String,
    val numeroSerieEquipo: String,
    val observaciones: String = "",
    val estado: String = "Pendiente",
    val uuid: String = UUID.randomUUID().toString()
)

