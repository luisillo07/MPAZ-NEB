package com.example.mpaz_real_real.model

import com.example.mpaz_real_real.data.model.SolicitudResponse
import com.example.mpaz_real_real.data.model.SolicitudCuentaResponse

data class AdministradorUiState(
    val solicitudes: List<SolicitudResponse> = emptyList(),
    val cuentas: List<SolicitudCuentaResponse> = emptyList(),
    val rolesElegidos: Map<Int, String> = emptyMap(),
    val cuentaSinRol: Int? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null
) {
    fun traeFicha(cuenta: SolicitudCuentaResponse): Boolean =
        !cuenta.nombre.isNullOrBlank() && !cuenta.curso.isNullOrBlank()

    fun rolesPara(cuenta: SolicitudCuentaResponse): List<String> =
        if (traeFicha(cuenta)) listOf("Estudiante", "Docente", "Asistente") else listOf("Docente", "Asistente")

    fun errorRol(cuenta: SolicitudCuentaResponse): String? =
        if (cuentaSinRol == cuenta.id) "Elige un rol" else null
}