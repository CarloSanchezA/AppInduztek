package com.example.appinduztek.data

import kotlinx.coroutines.flow.Flow

class MedicionRepository(
    private val medicionDao: MedicionDao
) {

    fun obtenerTodas(): Flow<List<MedicionEntity>> =
        medicionDao.obtenerTodas()

    fun obtenerPorPrueba(idPrueba: Int): Flow<List<MedicionEntity>> =
        medicionDao.obtenerPorPrueba(idPrueba)

    suspend fun obtenerPorId(id: Int): MedicionEntity? =
        medicionDao.obtenerPorId(id)

    suspend fun obtenerFotosDePrueba(idPrueba: Int): List<String> =
        medicionDao.obtenerFotosDePrueba(idPrueba)

    suspend fun contarPorPrueba(idPrueba: Int): Int =
        medicionDao.contarPorPrueba(idPrueba)

    suspend fun registrar(medicion: MedicionEntity): Long =
        medicionDao.insertar(medicion)

    suspend fun actualizar(medicion: MedicionEntity) {
        val uuid = medicionDao.obtenerPorId(medicion.id)?.uuid ?: medicion.uuid
        medicionDao.actualizar(medicion.copy(uuid = uuid))
    }

    suspend fun eliminar(medicion: MedicionEntity) =
        medicionDao.eliminar(medicion)

    // SYNC: lista completa para enviar al backend
    suspend fun obtenerTodasLista(): List<MedicionEntity> =
        medicionDao.obtenerTodasLista()

    // SYNC: buscar por uuid (clave compartida con el backend)
    suspend fun obtenerPorUuid(uuid: String): MedicionEntity? =
        medicionDao.obtenerPorUuid(uuid)

    // SYNC: guarda una medición que llega del backend (crea o actualiza por uuid)
    suspend fun guardarDesdeServidor(medicion: MedicionEntity) {
        val existente = medicionDao.obtenerPorUuid(medicion.uuid)
        if (existente == null) {
            medicionDao.insertar(medicion)
        } else {
            medicionDao.actualizar(medicion.copy(id = existente.id))
        }
    }
}
