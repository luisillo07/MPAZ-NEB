package com.example.mpaz_real_real.ui.utils

import com.example.mpaz_real_real.model.FormularioActividadUiState

fun datosFaltantesDelFormulario(formulario: FormularioActividadUiState): List<String> {
    val faltantes = mutableListOf<String>()
    if (formulario.nombre.isBlank()) faltantes.add("el nombre")
    if (formulario.modulo.isBlank()) faltantes.add("el módulo")
    if (formulario.curso.isBlank()) faltantes.add("el curso")
    if (formulario.contenido.isBlank()) faltantes.add("el contenido")
    if (formulario.objetivo.isBlank()) faltantes.add("el objetivo pedagógico")
    if (formulario.dificultad.isBlank()) faltantes.add("la dificultad")
    if (formulario.instrucciones.isBlank()) faltantes.add("las instrucciones")
    if (formulario.cantidadPreguntas.toIntOrNull() == null) faltantes.add("la cantidad de preguntas")
    if (formulario.intentosPermitidos.toIntOrNull() == null) faltantes.add("los intentos permitidos")
    return faltantes
}

fun firmaDelFormulario(formulario: FormularioActividadUiState): String {
    val preguntas = formulario.preguntas.joinToString("¦") { pregunta ->
        listOf(
            pregunta.enunciado, pregunta.alternativaA, pregunta.alternativaB,
            pregunta.alternativaC, pregunta.correcta.toString()
        ).joinToString("|")
    }
    return listOf(
        formulario.codigo, formulario.nombre, formulario.modulo, formulario.curso,
        formulario.contenido, formulario.objetivo, formulario.dificultad,
        formulario.instrucciones, formulario.cantidadPreguntas, formulario.intentosPermitidos,
        formulario.estado, formulario.nuevaPregunta, formulario.nuevaAlternativaA,
        formulario.nuevaAlternativaB, formulario.nuevaAlternativaC,
        formulario.nuevaCorrecta.toString(), preguntas
    ).joinToString("|")
}

fun estadoSinElegir(formulario: FormularioActividadUiState): Boolean {
    return formulario.estado.isBlank()
}

fun estadoFinalDelFormulario(formulario: FormularioActividadUiState): String {
    return if (formulario.estado == "Disponible") "Disponible" else "Desactivada"
}
