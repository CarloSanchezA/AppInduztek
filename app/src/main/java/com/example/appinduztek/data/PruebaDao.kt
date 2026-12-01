package com.example.appinduztek.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PruebaDao {

    // READ: todas las pruebas, la más reciente primero
    @Query("SELECT * FROM pruebas ORDER BY id DESC")
    fun obtenerTodas(): Flow<List<PruebaEntity>>

    // READ: una prueba por su ID
    @Query("SELECT * FROM pruebas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): PruebaEntity?

    // READ: pruebas asignadas a un técnico
    @Query(
        """
        SELECT * FROM pruebas
        WHERE tecnicoResponsable = :tecnico COLLATE NOCASE
        ORDER BY id DESC
        """
    )
    fun obtenerPorTecnico(tecnico: String): Flow<List<PruebaEntity>>

    // READ: pruebas por estado (Pendiente, En proceso, Completada, Cancelada)
    @Query("SELECT * FROM pruebas WHERE estado = :estado ORDER BY id DESC")
    fun obtenerPorEstado(estado: String): Flow<List<PruebaEntity>>

    // READ: búsqueda por cliente, instalación, técnico, equipo o estado
    @Query(
        """
        SELECT * FROM pruebas
        WHERE cliente LIKE '%' || :texto || '%'
           OR instalacion LIKE '%' || :texto || '%'
           OR tecnicoResponsable LIKE '%' || :texto || '%'
           OR codigoEquipo LIKE '%' || :texto || '%'
           OR estado LIKE '%' || :texto || '%'
        ORDER BY id DESC
        """
    )
    fun buscar(texto: String): Flow<List<PruebaEntity>>

    // SYNC: una prueba por su uuid (clave compartida con el backend)
    @Query("SELECT * FROM pruebas WHERE uuid = :uuid LIMIT 1")
    suspend fun obtenerPorUuid(uuid: String): PruebaEntity?

    // SYNC: snapshot completo sin Flow, para subir los datos al backend
    @Query("SELECT * FROM pruebas ORDER BY id ASC")
    suspend fun obtenerTodasLista(): List<PruebaEntity>

    // CREATE
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(prueba: PruebaEntity): Long

    // UPDATE
    @Update
    suspend fun actualizar(prueba: PruebaEntity)

    // UPDATE: solo el estado
    @Query("UPDATE pruebas SET estado = :estado WHERE id = :id")
    suspend fun actualizarEstado(id: Int, estado: String)

    // DELETE (sus mediciones se borran en cascada)
    @Delete
    suspend fun eliminar(prueba: PruebaEntity)
}
