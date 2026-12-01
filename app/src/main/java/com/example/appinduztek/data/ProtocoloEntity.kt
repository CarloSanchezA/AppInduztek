package com.example.appinduztek.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Tabla "protocolos".
 */
@Entity(
    tableName = "protocolos",
    indices = [Index(value = ["uuid"], unique = true)]
)
data class ProtocoloEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val fechaModificacion: String,
    val uuid: String = UUID.randomUUID().toString()
)
