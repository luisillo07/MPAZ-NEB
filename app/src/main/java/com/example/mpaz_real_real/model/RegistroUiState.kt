package com.example.mpaz_real_real.model

data class RegistroUiState(
    val usuario: String = "",
    val alias: String = "",
    val contrasenia: String = "",
    val repetirContrasenia: String = "",
    val nombre: String = "",
    val curso: String = "",
    val errorUsuario: String? = null,
    val errorAlias: String? = null,
    val errorContrasenia: String? = null,
    val errorRepetir: String? = null,
    val errorNombre: String? = null,
    val errorCurso: String? = null,
    val errorServidor: String? = null
)