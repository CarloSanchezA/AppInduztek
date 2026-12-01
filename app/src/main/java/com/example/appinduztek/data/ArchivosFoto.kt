package com.example.appinduztek.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/*
 * Manejo de los archivos de fotos de las mediciones.
 * Las fotos se guardan en la memoria interna de la app (filesDir/fotos),
 * que Android no borra por su cuenta (a diferencia de cacheDir).
 */

fun carpetaFotos(context: Context): File =
    File(context.filesDir, "fotos").apply { mkdirs() }

fun crearArchivoFoto(context: Context): File =
    File(carpetaFotos(context), "medicion_${System.currentTimeMillis()}.jpg")

fun eliminarArchivoFoto(ruta: String?) {
    if (ruta.isNullOrBlank()) return
    try {
        File(ruta).delete()
    } catch (_: Exception) {
    }
}

/**
 * Carga la foto reducida para mostrarla en pantalla sin gastar
 * demasiada memoria (las fotos de cámara pueden pesar varios MB).
 */
fun cargarMiniatura(ruta: String?, ladoMaximo: Int = 1024): Bitmap? {
    if (ruta.isNullOrBlank() || !File(ruta).exists()) return null

    return try {
        val opcionesTamano = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(ruta, opcionesTamano)

        var escala = 1
        while (
            opcionesTamano.outWidth / (escala * 2) >= ladoMaximo ||
            opcionesTamano.outHeight / (escala * 2) >= ladoMaximo
        ) {
            escala *= 2
        }

        BitmapFactory.decodeFile(
            ruta,
            BitmapFactory.Options().apply { inSampleSize = escala }
        )
    } catch (_: Exception) {
        null
    }
}
