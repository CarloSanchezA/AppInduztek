package com.example.appinduztek.data

import kotlinx.coroutines.flow.Flow

class UsuarioRepository(
    private val usuarioDao: UsuarioDao
) {

    // Obtener todos los usuarios
    fun obtenerTodos(): Flow<List<UsuarioEntity>> {
        return usuarioDao.obtenerTodos()
    }

    // Buscar un usuario por su ID
    suspend fun obtenerPorId(id: Int): UsuarioEntity? {
        return usuarioDao.obtenerPorId(id)
    }

    // Buscar un usuario por su nombre de acceso
    suspend fun obtenerPorUsuario(usuario: String): UsuarioEntity? {
        return usuarioDao.obtenerPorUsuario(usuario.trim())
    }

    // Técnicos activos (para asignar pruebas)
    fun obtenerTecnicosActivos(): Flow<List<UsuarioEntity>> {
        return usuarioDao.obtenerActivosPorRol("Técnico")
    }

    // Cantidad de administradores activos
    suspend fun contarAdministradoresActivos(): Int {
        return usuarioDao.contarAdministradoresActivos()
    }

    // Registrar un nuevo usuario
    suspend fun registrar(usuario: UsuarioEntity): Long {
        return usuarioDao.insertar(usuario)
    }

    // Actualizar un usuario existente (conserva el uuid de sincronización)
    suspend fun actualizar(usuario: UsuarioEntity) {
        val uuid = usuarioDao.obtenerPorId(usuario.id)?.uuid ?: usuario.uuid
        usuarioDao.actualizar(usuario.copy(uuid = uuid))
    }

    // Eliminar un usuario
    suspend fun eliminar(usuario: UsuarioEntity) {
        usuarioDao.eliminar(usuario)
    }

    // SYNC: lista completa para enviar al backend
    suspend fun obtenerTodosLista(): List<UsuarioEntity> =
        usuarioDao.obtenerTodosLista()

    // SYNC: buscar por uuid (clave compartida con el backend)
    suspend fun obtenerPorUuid(uuid: String): UsuarioEntity? =
        usuarioDao.obtenerPorUuid(uuid)

    // SYNC: guarda un usuario que llega del backend (crea o actualiza por uuid)
    suspend fun guardarDesdeServidor(usuario: UsuarioEntity) {
        val existente = usuarioDao.obtenerPorUuid(usuario.uuid)
        if (existente == null) {
            usuarioDao.insertar(usuario)
        } else {
            usuarioDao.actualizar(usuario.copy(id = existente.id))
        }
    }
}

