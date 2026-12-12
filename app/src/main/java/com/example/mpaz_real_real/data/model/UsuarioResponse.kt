package com.example.mpaz_real_real.data.model

data class UsuarioResponse(
    val usuario: String,
    val tipoUsuario: String,
    val alias: String? = null
)