package com.example.mpaz_real_real.model
import android.net.Uri

data class ActividadUiState(
    val actividad: Actividad? = null,
    val preguntas: List<Pregunta> = emptyList(),
    val indicePregunta: Int = 0,
    val respuestas: List<Int?> = emptyList(),
    val errorRespuesta: String? = null,
    val mostrarConfirmacion: Boolean = false,
    val intentosUsados: Int = 0,
    val indiceRetroalimentacion: Int = 0,
    val mensajeRetroalimentacion: String = "",
    val pantallazoPregunta: Uri? = null,
    val resumenGuardado: Boolean = false,
    val mensajePokemon: String? = null,
    val imagenPokemon: String? = null,
    val usuarioEstudiante: String = "",
    val nombreEstudiante: String = "",
    val codigoTemporal: String = "",
    val errorCodigo: String? = null,
    val actividadConfirmada: Actividad? = null
) {
    val esUltimaPregunta: Boolean
        get() = indicePregunta == respuestas.size - 1
    val esUltimaRetroalimentacion: Boolean
        get() = indiceRetroalimentacion == respuestas.size - 1

    val quedanIntentos: Boolean
        get() = intentosUsados < (actividad?.intentosPermitidos ?: 0)

    val respondidas: Int
        get() = respuestas.count { it != null }
}