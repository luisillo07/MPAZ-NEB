package com.example.mpaz_real_real.data.model

data class SolicitudResponse(
    val id: Int,
    val usuario: String,
    val contraseniaActual: String,
    val contraseniaSolicitada: String,
    val estado: String,
    val fecha: String
)