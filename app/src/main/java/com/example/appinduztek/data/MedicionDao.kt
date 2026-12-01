package com.example.appinduztek.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicionDao {

    // READ: todas las mediciones (se agrupan por prueba en el ViewModel)
    @Query("SELECT * FROM mediciones ORDER BY id ASC")
    fun obtenerTodas(): Flow<List<MedicionEntity>>

    // READ: mediciones de una prueba
    @Query(
        """
        SELECT * FROM mediciones
        WHERE idPrueba = :idPrueba
        ORDER BY id ASC
        """
    )
    fun obtenerPorPrueba(idPrueba: Int): Flow<List<MedicionEntity>>

    // READ: una medición por su ID
    @Query("SELECT * FROM mediciones WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): MedicionEntity?

    // READ: rutas de fotos de una prueba (para borrar los archivos)
    @Query("SELECT fotoRuta FROM mediciones WHERE idPrueba = :idPrueba AND fotoRuta IS NOT NULL")
    suspend fun obtenerFotosDePrueba(idPrueba: Int): List<String>

    // READ: cantidad de mediciones de una prueba
    @Query("SELECT COUNT(*) FROM mediciones WHERE idPrueba = :idPrueba")
    suspend fun contarPorPrueba(idPrueba: Int): Int

    // SYNC: una medicion por su uuid (clave compartida con el backend)
    @Query("SELECT * FROM mediciones WHERE uuid = :uuid LIMIT 1")
    suspend fun obtenerPorUuid(uuid: String): MedicionEntity?

    // SYNC: snapshot completo sin Flow, para subir los datos al backend
    @Query("SELECT * FROM mediciones ORDER BY id ASC")
    suspend fun obtenerTodasLista(): List<MedicionEntity>

    // CREATE
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(medicion: MedicionEntity): Long

    // UPDATE
    @Update
    suspend fun actualizar(medicion: MedicionEntity)

    // DELETE
    @Delete
    suspend fun eliminar(medicion: MedicionEntity)
}
