package com.example.mpaz_real_real.model

import com.example.mpaz_real_real.data.model.SolicitudResponse

data class AdministradorUiState(
    val solicitudes: List<SolicitudResponse> = emptyList(),
    val cargando: Boolean = false,
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)