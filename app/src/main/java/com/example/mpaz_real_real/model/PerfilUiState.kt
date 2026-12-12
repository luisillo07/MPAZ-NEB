package com.example.mpaz_real_real.model

data class PerfilUiState(
    val alias: String = "",
    val contraseniaActual: String = "",
    val nuevaContrasenia: String = "",
    val repetirContrasenia: String = "",
    val errorAlias: String? = null,
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null,
    val errorServidor: String? = null,
    val guardado: Boolean = false
)