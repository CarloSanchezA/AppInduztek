package com.example.appinduztek.data

import kotlinx.coroutines.flow.Flow

class PruebaRepository(
    private val pruebaDao: PruebaDao
) {

    fun obtenerTodas(): Flow<List<PruebaEntity>> =
        pruebaDao.obtenerTodas()

    fun obtenerPorTecnico(tecnico: String): Flow<List<PruebaEntity>> =
        pruebaDao.obtenerPorTecnico(tecnico.trim())

    fun obtenerPorEstado(estado: String): Flow<List<PruebaEntity>> =
        pruebaDao.obtenerPorEstado(estado)

    fun buscar(texto: String): Flow<List<PruebaEntity>> =
        pruebaDao.buscar(texto.trim())

    suspend fun obtenerPorId(id: Int): PruebaEntity? =
        pruebaDao.obtenerPorId(id)

    suspend fun registrar(prueba: PruebaEntity): Long =
        pruebaDao.insertar(prueba)

    suspend fun actualizar(prueba: PruebaEntity) {
        val uuid = pruebaDao.obtenerPorId(prueba.id)?.uuid ?: prueba.uuid
        pruebaDao.actualizar(prueba.copy(uuid = uuid))
    }

    suspend fun actualizarEstado(id: Int, estado: String) =
        pruebaDao.actualizarEstado(id, estado)

    suspend fun eliminar(prueba: PruebaEntity) =
        pruebaDao.eliminar(prueba)

    // SYNC: lista completa para enviar al backend
    suspend fun obtenerTodasLista(): List<PruebaEntity> =
        pruebaDao.obtenerTodasLista()

    // SYNC: buscar por uuid (clave compartida con el backend)
    suspend fun obtenerPorUuid(uuid: String): PruebaEntity? =
        pruebaDao.obtenerPorUuid(uuid)

    // SYNC: guarda una prueba que llega del backend (crea o actualiza por uuid)
    suspend fun guardarDesdeServidor(prueba: PruebaEntity) {
        val existente = pruebaDao.obtenerPorUuid(prueba.uuid)
        if (existente == null) {
            pruebaDao.insertar(prueba)
        } else {
            pruebaDao.actualizar(prueba.copy(id = existente.id))
        }
    }
}
