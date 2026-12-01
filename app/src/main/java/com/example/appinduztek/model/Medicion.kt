package com.example.appinduztek.model

data class Medicion(
    val id: Int = 0,
    val tipo: String,
    val valor: Double,
    val unidad: String,
    val observaciones: String = "",
    val fotoRuta: String? = null
)
