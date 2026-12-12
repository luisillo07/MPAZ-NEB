package com.example.mpaz_real_real.model
import android.net.Uri

data class ActividadUiState(
    val actividad: Actividad? = null,
    val asignacion: Asignacion? = null,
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
    val errorResumen: String? = null,
    val errorEnvio: String? = null,
    val mensajePokemon: String? = null,
    val imagenPokemon: String? = null,
    val usuarioEstudiante: String = "",
    val nombreEstudiante: String = "",
    val misActividades: List<ActividadAsignada> = emptyList(),
    val codigoTemporal: String = "",
    val errorCodigo: String? = null,
    val actividadConfirmada: Actividad? = null
) {
    val esUltimaPregunta: Boolean
        get() = indicePregunta == respuestas.size - 1
    val esUltimaRetroalimentacion: Boolean
        get() = indiceRetroalimentacion == respuestas.size - 1

    val intentosRestantes: Int
        get() {
            val restantes = (actividad?.intentosPermitidos ?: 0) - intentosUsados
            return if (restantes < 0) 0 else restantes
        }

    val quedanIntentos: Boolean
        get() = intentosRestantes > 0

    val respondidas: Int
        get() = respuestas.count { it != null }

    val resultadosPorPregunta: List<Boolean?>
        get() = preguntas.mapIndexed { posicion, pregunta ->
            respuestas.getOrNull(posicion)?.let { elegida -> elegida == pregunta.correcta }
        }

    val aciertos: Int
        get() = resultadosPorPregunta.count { it == true }

    val errores: Int
        get() = resultadosPorPregunta.count { it == false }

    val sinResponder: Int
        get() = resultadosPorPregunta.count { it == null }

    fun esCorrecta(indice: Int): Boolean = resultadosPorPregunta.getOrNull(indice) == true

    val porHacer: Int
        get() = misActividades.count { it.quedanIntentos }
}

data class ActividadAsignada(
    val asignacion: Asignacion,
    val actividad: Actividad,
    val intentosUsados: Int
) {
    val quedanIntentos: Boolean
        get() = intentosUsados < (actividad.intentosPermitidos ?: 0)
}