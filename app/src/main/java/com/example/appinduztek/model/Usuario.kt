package com.example.appinduztek.model

data class Usuario(
    val id: Int = 0,
    val nombre: String,
    val usuario: String,
    val clave: String,
    val rol: String,
    val activo: Boolean = true
)

data class UsuarioErrores(
    val nombre: String? = null,
    val usuario: String? = null,
    val clave: String? = null,
    val rol: String? = null
)