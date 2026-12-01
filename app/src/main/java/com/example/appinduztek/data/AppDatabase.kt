package com.example.appinduztek.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Base de datos local de AppInduztek (Room / SQLite).
 *
 * Tablas:
 *  - usuarios
 *  - pruebas
 *  - mediciones   (FK -> pruebas, ON DELETE CASCADE, con foto)
 *  - protocolos
 */
@Database(
    entities = [
        UsuarioEntity::class,
        PruebaEntity::class,
        MedicionEntity::class,
        ProtocoloEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao

    abstract fun pruebaDao(): PruebaDao

    abstract fun medicionDao(): MedicionDao

    abstract fun protocoloDao(): ProtocoloDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Migración de la versión 1 a la 2:
         *  - agrega la columna fotoRuta a mediciones
         *  - crea la tabla protocolos
         * Así no se pierden los usuarios que ya estaban guardados.
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE mediciones ADD COLUMN fotoRuta TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS protocolos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nombre TEXT NOT NULL,
                        descripcion TEXT NOT NULL,
                        fechaModificacion TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Migración de la versión 2 a la 3: agrega la columna uuid a cada tabla.
         *
         * uuid es la clave estable que comparten la app y el backend, porque los
         * id autoincrementales son distintos en cada dispositivo/servidor.
         * A los registros existentes se les asigna un uuid aleatorio único.
         */
        val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val tablas = listOf("usuarios", "pruebas", "mediciones", "protocolos")

                tablas.forEach { tabla ->
                    db.execSQL("ALTER TABLE $tabla ADD COLUMN uuid TEXT NOT NULL DEFAULT ''")
                    db.execSQL(
                        "UPDATE $tabla SET uuid = lower(hex(randomblob(16))) WHERE uuid = ''"
                    )
                    db.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_${tabla}_uuid ON $tabla (uuid)"
                    )
                }
            }
        }

        fun obtenerInstancia(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "appinduztek.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                    .addCallback(object : RoomDatabase.Callback() {

                        // Se ejecuta cada vez que se abre la base de datos:
                        // garantiza que siempre exista el administrador inicial.
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)

                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.crearAdministradorInicial()
                            }
                        }
                    })
                    .build()
                    .also { instancia ->
                        INSTANCE = instancia
                    }
            }
        }

        private suspend fun AppDatabase.crearAdministradorInicial() {

            val usuarioDao = usuarioDao()

            if (usuarioDao.obtenerPorUsuario("admin") == null) {

                usuarioDao.insertar(
                    UsuarioEntity(
                        nombre = "Administrador",
                        usuario = "admin",
                        clave = "Admin1234",
                        rol = "Administrador",
                        activo = true
                    )
                )
            }
        }
    }
}
