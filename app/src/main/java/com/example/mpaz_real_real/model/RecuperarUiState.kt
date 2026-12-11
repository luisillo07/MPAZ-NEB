package com.example.mpaz_real_real.model

data class RecuperarUiState(
    val usuario: String = "",
    val nuevaContrasenia: String = "",
    val repetirContrasenia: String = "",
    val errorUsuario: String? = null,
    val errorNueva: String? = null,
    val errorRepetir: String? = null,
    val errorServidor: String? = null
)