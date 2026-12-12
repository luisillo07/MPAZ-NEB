package com.example.mpaz_real_real.data.model

data class SolicitudCuentaRequest(
    val usuario: String,
    val contrasenia: String,
    val alias: String,
    val nombre: String?,
    val curso: String?
)