package com.example.appinduztek.data

import kotlinx.coroutines.flow.Flow

class ProtocoloRepository(
    private val protocoloDao: ProtocoloDao
) {

    fun obtenerTodos(): Flow<List<ProtocoloEntity>> =
        protocoloDao.obtenerTodos()

    fun buscar(texto: String): Flow<List<ProtocoloEntity>> =
        protocoloDao.buscar(texto.trim())

    suspend fun obtenerPorId(id: Int): ProtocoloEntity? =
        protocoloDao.obtenerPorId(id)

    suspend fun obtenerPorNombre(nombre: String): ProtocoloEntity? =
        protocoloDao.obtenerPorNombre(nombre.trim())

    suspend fun registrar(protocolo: ProtocoloEntity): Long =
        protocoloDao.insertar(protocolo)

    suspend fun actualizar(protocolo: ProtocoloEntity) {
        val uuid = protocoloDao.obtenerPorId(protocolo.id)?.uuid ?: protocolo.uuid
        protocoloDao.actualizar(protocolo.copy(uuid = uuid))
    }

    suspend fun eliminar(protocolo: ProtocoloEntity) =
        protocoloDao.eliminar(protocolo)

    // SYNC: lista completa para enviar al backend
    suspend fun obtenerTodosLista(): List<ProtocoloEntity> =
        protocoloDao.obtenerTodosLista()

    // SYNC: buscar por uuid (clave compartida con el backend)
    suspend fun obtenerPorUuid(uuid: String): ProtocoloEntity? =
        protocoloDao.obtenerPorUuid(uuid)

    // SYNC: guarda un protocolo que llega del backend (crea o actualiza por uuid)
    suspend fun guardarDesdeServidor(protocolo: ProtocoloEntity) {
        val existente = protocoloDao.obtenerPorUuid(protocolo.uuid)
        if (existente == null) {
            protocoloDao.insertar(protocolo)
        } else {
            protocoloDao.actualizar(protocolo.copy(id = existente.id))
        }
    }
}
