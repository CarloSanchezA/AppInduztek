package com.example.appinduztek.fakes

import com.example.appinduztek.data.MedicionDao
import com.example.appinduztek.data.MedicionEntity
import com.example.appinduztek.data.ProtocoloDao
import com.example.appinduztek.data.ProtocoloEntity
import com.example.appinduztek.data.PruebaDao
import com.example.appinduztek.data.PruebaEntity
import com.example.appinduztek.data.UsuarioDao
import com.example.appinduztek.data.UsuarioEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * DAOs en memoria para las pruebas de corrutinas.
 *
 * Room necesita SQLite (un telefono o Robolectric), pero los repositorios solo
 * dependen de estas interfaces: con estas copias los tests corren en la JVM.
 * Se comportan como Room en lo importante: el id 0 se autoincrementa y
 * actualizar reemplaza el registro que tiene el mismo id.
 */

class FakeUsuarioDao(usuarios: List<UsuarioEntity> = emptyList()) : UsuarioDao {

    private val datos = usuarios.toMutableList()
    private var siguienteId = (datos.maxOfOrNull { it.id } ?: 0) + 1

    /** Foto del contenido actual, para las aserciones. */
    fun contenido(): List<UsuarioEntity> = datos.toList()

    override fun obtenerTodos(): Flow<List<UsuarioEntity>> =
        flowOf(datos.sortedBy { it.nombre })

    override suspend fun obtenerPorId(id: Int): UsuarioEntity? =
        datos.firstOrNull { it.id == id }

    override suspend fun obtenerPorUsuario(usuario: String): UsuarioEntity? =
        datos.firstOrNull { it.usuario == usuario }

    override fun obtenerActivosPorRol(rol: String): Flow<List<UsuarioEntity>> =
        flowOf(datos.filter { it.rol == rol && it.activo })

    override suspend fun contarAdministradoresActivos(): Int =
        datos.count { it.rol == "Administrador" && it.activo }

    override suspend fun obtenerPorUuid(uuid: String): UsuarioEntity? =
        datos.firstOrNull { it.uuid == uuid }

    override suspend fun obtenerTodosLista(): List<UsuarioEntity> = datos.toList()

    override suspend fun insertar(usuario: UsuarioEntity): Long {
        val nuevo = if (usuario.id == 0) usuario.copy(id = siguienteId++) else usuario
        datos.removeAll { it.id == nuevo.id }
        datos.add(nuevo)
        return nuevo.id.toLong()
    }

    override suspend fun actualizar(usuario: UsuarioEntity) {
        val posicion = datos.indexOfFirst { it.id == usuario.id }
        if (posicion >= 0) datos[posicion] = usuario
    }

    override suspend fun eliminar(usuario: UsuarioEntity) {
        datos.removeAll { it.id == usuario.id }
    }
}

class FakePruebaDao(pruebas: List<PruebaEntity> = emptyList()) : PruebaDao {

    private val datos = pruebas.toMutableList()
    private var siguienteId = (datos.maxOfOrNull { it.id } ?: 0) + 1

    fun contenido(): List<PruebaEntity> = datos.toList()

    override fun obtenerTodas(): Flow<List<PruebaEntity>> =
        flowOf(datos.sortedByDescending { it.id })

    override suspend fun obtenerPorId(id: Int): PruebaEntity? =
        datos.firstOrNull { it.id == id }

    override fun obtenerPorTecnico(tecnico: String): Flow<List<PruebaEntity>> =
        flowOf(datos.filter { it.tecnicoResponsable.equals(tecnico, ignoreCase = true) })

    override fun obtenerPorEstado(estado: String): Flow<List<PruebaEntity>> =
        flowOf(datos.filter { it.estado == estado })

    override fun buscar(texto: String): Flow<List<PruebaEntity>> =
        flowOf(datos.filter { it.cliente.contains(texto, ignoreCase = true) })

    override suspend fun obtenerPorUuid(uuid: String): PruebaEntity? =
        datos.firstOrNull { it.uuid == uuid }

    override suspend fun obtenerTodasLista(): List<PruebaEntity> = datos.toList()

    override suspend fun insertar(prueba: PruebaEntity): Long {
        val nuevo = if (prueba.id == 0) prueba.copy(id = siguienteId++) else prueba
        datos.removeAll { it.id == nuevo.id }
        datos.add(nuevo)
        return nuevo.id.toLong()
    }

    override suspend fun actualizar(prueba: PruebaEntity) {
        val posicion = datos.indexOfFirst { it.id == prueba.id }
        if (posicion >= 0) datos[posicion] = prueba
    }

    override suspend fun actualizarEstado(id: Int, estado: String) {
        val posicion = datos.indexOfFirst { it.id == id }
        if (posicion >= 0) datos[posicion] = datos[posicion].copy(estado = estado)
    }

    override suspend fun eliminar(prueba: PruebaEntity) {
        datos.removeAll { it.id == prueba.id }
    }
}

class FakeMedicionDao(mediciones: List<MedicionEntity> = emptyList()) : MedicionDao {

    private val datos = mediciones.toMutableList()
    private var siguienteId = (datos.maxOfOrNull { it.id } ?: 0) + 1

    fun contenido(): List<MedicionEntity> = datos.toList()

    override fun obtenerTodas(): Flow<List<MedicionEntity>> =
        flowOf(datos.sortedBy { it.id })

    override fun obtenerPorPrueba(idPrueba: Int): Flow<List<MedicionEntity>> =
        flowOf(datos.filter { it.idPrueba == idPrueba })

    override suspend fun obtenerPorId(id: Int): MedicionEntity? =
        datos.firstOrNull { it.id == id }

    override suspend fun obtenerFotosDePrueba(idPrueba: Int): List<String> =
        datos.filter { it.idPrueba == idPrueba }.mapNotNull { it.fotoRuta }

    override suspend fun contarPorPrueba(idPrueba: Int): Int =
        datos.count { it.idPrueba == idPrueba }

    override suspend fun obtenerPorUuid(uuid: String): MedicionEntity? =
        datos.firstOrNull { it.uuid == uuid }

    override suspend fun obtenerTodasLista(): List<MedicionEntity> = datos.toList()

    override suspend fun insertar(medicion: MedicionEntity): Long {
        val nueva = if (medicion.id == 0) medicion.copy(id = siguienteId++) else medicion
        datos.removeAll { it.id == nueva.id }
        datos.add(nueva)
        return nueva.id.toLong()
    }

    override suspend fun actualizar(medicion: MedicionEntity) {
        val posicion = datos.indexOfFirst { it.id == medicion.id }
        if (posicion >= 0) datos[posicion] = medicion
    }

    override suspend fun eliminar(medicion: MedicionEntity) {
        datos.removeAll { it.id == medicion.id }
    }
}

class FakeProtocoloDao(protocolos: List<ProtocoloEntity> = emptyList()) : ProtocoloDao {

    private val datos = protocolos.toMutableList()
    private var siguienteId = (datos.maxOfOrNull { it.id } ?: 0) + 1

    fun contenido(): List<ProtocoloEntity> = datos.toList()

    override fun obtenerTodos(): Flow<List<ProtocoloEntity>> =
        flowOf(datos.sortedBy { it.nombre })

    override suspend fun obtenerPorId(id: Int): ProtocoloEntity? =
        datos.firstOrNull { it.id == id }

    override suspend fun obtenerPorNombre(nombre: String): ProtocoloEntity? =
        datos.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }

    override fun buscar(texto: String): Flow<List<ProtocoloEntity>> =
        flowOf(datos.filter { it.nombre.contains(texto, ignoreCase = true) })

    override suspend fun obtenerPorUuid(uuid: String): ProtocoloEntity? =
        datos.firstOrNull { it.uuid == uuid }

    override suspend fun obtenerTodosLista(): List<ProtocoloEntity> = datos.toList()

    override suspend fun insertar(protocolo: ProtocoloEntity): Long {
        val nuevo = if (protocolo.id == 0) protocolo.copy(id = siguienteId++) else protocolo
        datos.removeAll { it.id == nuevo.id }
        datos.add(nuevo)
        return nuevo.id.toLong()
    }

    override suspend fun actualizar(protocolo: ProtocoloEntity) {
        val posicion = datos.indexOfFirst { it.id == protocolo.id }
        if (posicion >= 0) datos[posicion] = protocolo
    }

    override suspend fun eliminar(protocolo: ProtocoloEntity) {
        datos.removeAll { it.id == protocolo.id }
    }
}
