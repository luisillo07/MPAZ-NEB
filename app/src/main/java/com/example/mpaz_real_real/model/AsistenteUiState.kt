package com.example.mpaz_real_real.model

data class AsistenteUiState(
    val modulo: String = "Todos",
    val curso: String = "Todos",
    val contenido: String = "Todos",
    val dificultad: String = "Todos",
    val moduloAplicado: String = "Todos",
    val cursoAplicado: String = "Todos",
    val contenidoAplicado: String = "Todos",
    val dificultadAplicado: String = "Todos",
    val estudiantes: List<Estudiante> = emptyList(),
    val asignaciones: List<Asignacion> = emptyList(),
    val respuestas: List<RespuestaEntregada> = emptyList(),
    val codigoAsignacionRevision: String = "",
    val filtroEstado: String = "",
    val formulario: AsignarFormUiState = AsignarFormUiState(),
    val mensajeExito: String? = null,
    val codigoAsignado: String? = null,
    val mensajeError: String? = null,
    val observacion: String = "",
    val errorObservacion: String? = null,
    val codigoNoDisponible: String? = null
) {
    val asignacionesVisibles: List<Asignacion>
        get() = if (filtroEstado.isEmpty()) {
            asignaciones
        } else {
            asignaciones.filter { it.estado == filtroEstado }
        }

    val pendientes: Int
        get() = asignaciones.count { it.estado == "pendiente" }

    val enDesarrollo: Int
        get() = asignaciones.count { it.estado == "en desarrollo" }

    val finalizadas: Int
        get() = asignaciones.count { it.estado == "finalizada" }

    fun nombreEstudiante(codigo: String): String =
        estudiantes.firstOrNull { it.codigo == codigo }?.nombre ?: codigo

    fun respuestasDe(codigoTemporal: String): List<RespuestaEntregada> =
        respuestas.filter { it.codigoTemporal == codigoTemporal }
}

data class ResultadoAsignacion(
    val aciertos: Int,
    val errores: Int,
    val noRespondidas: Int,
    val intentosUsados: Int,
    val terminada: Boolean
) {
    val erroresMostrados: Int
        get() = if (terminada) errores + noRespondidas else errores
}

data class AsignarFormUiState(
    val actividadCodigo: String = "",
    val estudiante: String = "",
    val fecha: String = "",
    val minutos: String = "",
    val errores: AsignarFormErrores = AsignarFormErrores()
)

data class AsignarFormErrores(
    val estudiante: String? = null,
    val fecha: String? = null,
    val minutos: String? = null
)