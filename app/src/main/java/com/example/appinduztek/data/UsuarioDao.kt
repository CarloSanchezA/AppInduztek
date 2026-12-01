package com.example.appinduztek.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // READ: todos los usuarios
    @Query("SELECT * FROM usuarios ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<UsuarioEntity>>

    // READ: un usuario por su ID
    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: Int): UsuarioEntity?

    // READ: un usuario por su nombre de acceso
    @Query("SELECT * FROM usuarios WHERE usuario = :usuario LIMIT 1")
    suspend fun obtenerPorUsuario(usuario: String): UsuarioEntity?

    // READ: usuarios de un rol (por ejemplo, técnicos activos)
    @Query("SELECT * FROM usuarios WHERE rol = :rol AND activo = 1 ORDER BY nombre ASC")
    fun obtenerActivosPorRol(rol: String): Flow<List<UsuarioEntity>>

    // READ: cantidad de administradores activos
    @Query("SELECT COUNT(*) FROM usuarios WHERE rol = 'Administrador' AND activo = 1")
    suspend fun contarAdministradoresActivos(): Int

    // SYNC: un usuario por su uuid (clave compartida con el backend)
    @Query("SELECT * FROM usuarios WHERE uuid = :uuid LIMIT 1")
    suspend fun obtenerPorUuid(uuid: String): UsuarioEntity?

    // SYNC: snapshot completo sin Flow, para subir los datos al backend
    @Query("SELECT * FROM usuarios ORDER BY id ASC")
    suspend fun obtenerTodosLista(): List<UsuarioEntity>

    // CREATE
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    // UPDATE
    @Update
    suspend fun actualizar(usuario: UsuarioEntity)

    // DELETE
    @Delete
    suspend fun eliminar(usuario: UsuarioEntity)
}
