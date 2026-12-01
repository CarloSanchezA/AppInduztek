package com.example.appinduztek.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["uuid"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val usuario: String,
    val clave: String,
    val rol: String,
    val activo: Boolean = true,
    // Clave de sincronizacion con el backend (se genera al crear el registro).
    val uuid: String = UUID.randomUUID().toString()
)