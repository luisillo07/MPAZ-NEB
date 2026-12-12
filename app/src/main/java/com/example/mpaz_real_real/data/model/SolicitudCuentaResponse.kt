package com.example.mpaz_real_real.data.model

data class SolicitudCuentaResponse(
    val id: Int,
    val usuario: String,
    val alias: String,
    val nombre: String?,
    val curso: String?,
    val tipoUsuario: String?,
    val codigoEstudiante: String?,
    val estado: String,
    val fecha: String
)