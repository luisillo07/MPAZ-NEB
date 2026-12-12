package com.example.mpaz_real_real.model

import com.example.mpaz_real_real.data.model.ActividadResponse

data class CatalogoUiState(
    val modulo: String = "Todos",
    val curso: String = "Todos",
    val contenido: String = "Todos",
    val dificultad: String = "Todos",
    val moduloAplicado: String = "Todos",
    val cursoAplicado: String = "Todos",
    val contenidoAplicado: String = "Todos",
    val dificultadAplicado: String = "Todos",
    val opcionesModulo: List<String> = listOf("Todos", "Lectura", "Matemática"),
    val opcionesCurso: List<String> = listOf("Todos", "1.º básico", "2.º básico", "3.º básico", "4.º básico"),
    val opcionesContenido: List<String> = listOf("Todos", "Comprensión lectora", "Adición y sustracción hasta 100"),
    val opcionesDificultad: List<String> = listOf("Todos", "Fácil", "Medio", "Difícil"),
    val opcionesEstado: List<String> = listOf("Disponible", "Desactivada"),
    val actividades: List<Actividad> = emptyList(),
    val preguntas: List<Pregunta> = emptyList(),
    val codigoRevision: String = "",
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val mensajeAlerta: String? = null,
    val actividadesServidor: List<ActividadResponse> = emptyList(),
    val servidorConectado: Boolean = false,
    val pendientes: List<String> = emptyList(),
    val errorServidor: String = "",
    val enviando: Boolean = false,
    val codigoPorEliminar: String? = null,
    val codigoPorDesactivar: String? = null,
    val filtroEstado: String = "",
    val busqueda: String = "",
    val formulario: FormularioActividadUiState = FormularioActividadUiState(),
    val formularioInicial: FormularioActividadUiState = FormularioActividadUiState(),
    val asistente: AsistenteUiState = AsistenteUiState()
) {
    val actividadesVisibles: List<Actividad>
        get() = actividades.filter { actividad ->
            (moduloAplicado == "Todos" || actividad.modulo == moduloAplicado) &&
                    (cursoAplicado == "Todos" || actividad.curso == cursoAplicado) &&
                    (contenidoAplicado == "Todos" || actividad.contenido == contenidoAplicado) &&
                    (dificultadAplicado == "Todos" || actividad.dificultad == dificultadAplicado) &&
                    (filtroEstado.isEmpty() || actividad.estado == filtroEstado) &&
                    (busqueda.isBlank() ||
                            actividad.nombre.contains(busqueda.trim(), ignoreCase = true) ||
                            actividad.codigo.contains(busqueda.trim(), ignoreCase = true))
        }

    val disponibles: Int
        get() = actividades.count { it.estado == "disponible" }

    val desactivadas: Int
        get() = actividades.count { it.estado == "desactivada" }

    val borradores: Int
        get() = actividades.count { it.estado == "borrador" }

    val filtrosPuestos: Int
        get() = listOf(moduloAplicado, cursoAplicado, contenidoAplicado, dificultadAplicado).count { it != "Todos" }

    val hayFiltros: Boolean
        get() = filtrosPuestos > 0 || filtroEstado.isNotEmpty() || busqueda.isNotBlank()

    val actividadPorEliminar: Actividad?
        get() = actividades.firstOrNull { it.codigo == codigoPorEliminar }

    val actividadPorDesactivar: Actividad?
        get() = actividades.firstOrNull { it.codigo == codigoPorDesactivar }

    val hayCambios: Boolean
        get() = formulario.copy(errores = FormularioActividadErrores()) != formularioInicial

    val opcionesModuloFormulario: List<String>
        get() = opcionesModulo.filter { it != "Todos" }

    val opcionesCursoFormulario: List<String>
        get() = opcionesCurso.filter { it != "Todos" }

    val opcionesContenidoFormulario: List<String>
        get() = opcionesContenido.filter { it != "Todos" }

    val opcionesDificultadFormulario: List<String>
        get() = opcionesDificultad.filter { it != "Todos" }

    val actividadRevisada: Actividad?
        get() = actividades.firstOrNull { it.codigo == codigoRevision }

    val preguntasRevisadas: List<Pregunta>
        get() = preguntas.filter { it.actividadCodigo == codigoRevision }

    val actividadesParaAsignar: List<Actividad>
        get() {
            val filtradas = actividadesAsignables.filter { actividad ->
                (asistente.moduloAplicado == "Todos" || actividad.modulo == asistente.moduloAplicado) &&
                        (asistente.cursoAplicado == "Todos" || actividad.curso == asistente.cursoAplicado) &&
                        (asistente.contenidoAplicado == "Todos" || actividad.contenido == asistente.contenidoAplicado) &&
                        (asistente.dificultadAplicado == "Todos" || actividad.dificultad == asistente.dificultadAplicado)
            }
            return filtradas.filter { it.estado == "disponible" } +
                    filtradas.filter { it.estado != "disponible" }
        }

    private val actividadesAsignables: List<Actividad>
        get() = actividades.filter { it.estado == "disponible" || it.estado == "desactivada" }

    val opcionesModuloAsistente: List<String>
        get() = opcionesModulo.filter { opcion ->
            opcion == "Todos" || actividadesAsignables.any { it.modulo == opcion }
        }

    val opcionesCursoAsistente: List<String>
        get() = opcionesCurso.filter { opcion ->
            opcion == "Todos" || actividadesAsignables.any { it.curso == opcion }
        }

    val opcionesContenidoAsistente: List<String>
        get() = listOf("Todos") + actividadesAsignables.map { it.contenido }.distinct()

    val opcionesDificultadAsistente: List<String>
        get() = opcionesDificultad.filter { opcion ->
            opcion == "Todos" || actividadesAsignables.any { it.dificultad == opcion }
        }

    val opcionesEstudiante: List<String>
        get() = asistente.estudiantes.map { it.codigo + " · " + it.nombre }

    val asignacionRevisada: Asignacion?
        get() = asistente.asignaciones.firstOrNull { it.codigoTemporal == asistente.codigoAsignacionRevision }

    val resultadoRevisado: ResultadoAsignacion?
        get() {
            val asignacion = asignacionRevisada ?: return null
            val preguntasAsignadas = preguntasDe(asignacion.actividadCodigo)
            var aciertos = 0
            var errores = 0
            var noRespondidas = 0
            var intentosUsados = 0
            asistente.respuestasDe(asignacion.codigoTemporal).forEach { respuesta ->
                if (respuesta.cantidadIntentos > intentosUsados) intentosUsados = respuesta.cantidadIntentos
                val indice = respuesta.numeroPregunta - 1
                if (indice in 0..preguntasAsignadas.size - 1) {
                    if (respuesta.alternativaElegida == -1) {
                        noRespondidas = noRespondidas + 1
                    } else if (esRespuestaCorrecta(respuesta, preguntasAsignadas[indice])) {
                        aciertos = aciertos + 1
                    } else {
                        errores = errores + 1
                    }
                }
            }
            return ResultadoAsignacion(
                aciertos = aciertos,
                errores = errores,
                noRespondidas = noRespondidas,
                intentosUsados = intentosUsados,
                terminada = asignacion.estado == "finalizada" || !asignacion.intentoAbierto
            )
        }

    val actividadNoDisponible: Actividad?
        get() = actividades.firstOrNull { it.codigo == asistente.codigoNoDisponible }

    fun actividadPorCodigo(codigo: String): Actividad? =
        actividades.firstOrNull { it.codigo == codigo }

    fun nombreActividad(codigo: String): String =
        actividadPorCodigo(codigo)?.nombre ?: codigo

    fun preguntasDe(codigo: String): List<Pregunta> =
        preguntas.filter { it.actividadCodigo == codigo }

    fun esRespuestaCorrecta(respuesta: RespuestaEntregada, pregunta: Pregunta): Boolean =
        respuesta.alternativaElegida == pregunta.correcta
}