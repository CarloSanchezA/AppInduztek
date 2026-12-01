package com.example.appinduztek.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProtocoloDao {

    // READ: todos los protocolos ordenados por nombre
    @Query("SELECT * FROM protocolos ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<ProtocoloEntity>>

    // READ: un protocolo por su ID
    @Query("SELECT * FROM protocolos WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): ProtocoloEntity?

    // READ: buscar por nombre exacto (sin distinguir mayúsculas)
    @Query("SELECT * FROM protocolos WHERE LOWER(nombre) = LOWER(:nombre) LIMIT 1")
    suspend fun obtenerPorNombre(nombre: String): ProtocoloEntity?

    // READ: búsqueda por nombre o descripción
    @Query(
        """
        SELECT * FROM protocolos
        WHERE nombre LIKE '%' || :texto || '%'
           OR descripcion LIKE '%' || :texto || '%'
        ORDER BY nombre ASC
        """
    )
    fun buscar(texto: String): Flow<List<ProtocoloEntity>>

    // SYNC: un protocolo por su uuid (clave compartida con el backend)
    @Query("SELECT * FROM protocolos WHERE uuid = :uuid LIMIT 1")
    suspend fun obtenerPorUuid(uuid: String): ProtocoloEntity?

    // SYNC: snapshot completo sin Flow, para subir los datos al backend
    @Query("SELECT * FROM protocolos ORDER BY id ASC")
    suspend fun obtenerTodosLista(): List<ProtocoloEntity>

    // CREATE
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(protocolo: ProtocoloEntity): Long

    // UPDATE
    @Update
    suspend fun actualizar(protocolo: ProtocoloEntity)

    // DELETE
    @Delete
    suspend fun eliminar(protocolo: ProtocoloEntity)
}
