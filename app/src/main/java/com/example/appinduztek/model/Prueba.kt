package com.example.appinduztek.model

data class Prueba(
    val id: Int = 0,
    val cliente: String,
    val instalacion: String,
    val ubicacion: String,
    val fecha: String,
    val hora: String,
    val tecnicoResponsable: String,
    val equipo: Equipo,
    val mediciones: List<Medicion> = emptyList(),
    val observaciones: String = "",
    val estado: String = "Pendiente"
)

data class PruebaErrores(
    val cliente: String? = null,
    val instalacion: String? = null,
    val ubicacion: String? = null,
    val fecha: String? = null,
    val hora: String? = null,
    val tecnicoResponsable: String? = null
)