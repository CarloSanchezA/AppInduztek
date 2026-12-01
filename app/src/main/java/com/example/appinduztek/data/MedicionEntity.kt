package com.example.appinduztek.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Tabla "mediciones".
 * Cada medición pertenece a una prueba (idPrueba) y se elimina
 * automáticamente si se elimina la prueba (CASCADE).
 * fotoRuta guarda la ruta absoluta de la foto tomada con la cámara.
 * uuid es la clave de sincronización con el backend.
 */
@Entity(
    tableName = "mediciones",
    foreignKeys = [
        ForeignKey(
            entity = PruebaEntity::class,
            parentColumns = ["id"],
            childColumns = ["idPrueba"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idPrueba"]),
        Index(value = ["uuid"], unique = true)
    ]
)
data class MedicionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val idPrueba: Int,
    val tipo: String,
    val valor: Double,
    val unidad: String,
    val observaciones: String = "",
    val fotoRuta: String? = null,
    val uuid: String = UUID.randomUUID().toString()
)
