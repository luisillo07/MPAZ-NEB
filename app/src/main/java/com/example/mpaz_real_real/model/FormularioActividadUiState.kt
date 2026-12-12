package com.example.mpaz_real_real.model

data class FormularioActividadUiState(
    val esNuevo: Boolean = false,
    val codigo: String = "",
    val nombre: String = "",
    val modulo: String = "",
    val curso: String = "",
    val contenido: String = "",
    val objetivo: String = "",
    val dificultad: String = "",
    val instrucciones: String = "",
    val cantidadPreguntas: String = "",
    val intentosPermitidos: String = "",
    val estado: String = "",
    val tituloTexto: String = "",
    val tipoTexto: String = "",
    val contenidoTexto: String = "",
    val nivelVocabulario: String = "",
    val preguntas: List<Pregunta> = emptyList(),
    val nuevaPregunta: String = "",
    val nuevaAlternativaA: String = "",
    val nuevaAlternativaB: String = "",
    val nuevaAlternativaC: String = "",
    val nuevaCorrecta: Int = -1,
    val errores: FormularioActividadErrores = FormularioActividadErrores()
) {
    val faltantes: List<String>
        get() {
            val lista = mutableListOf<String>()
            if (nombre.isBlank()) lista.add("el nombre")
            if (modulo.isBlank()) lista.add("el módulo")
            if (curso.isBlank()) lista.add("el curso")
            if (contenido.isBlank()) lista.add("el contenido")
            if (objetivo.isBlank()) lista.add("el objetivo pedagógico")
            if (dificultad.isBlank()) lista.add("la dificultad")
            if (instrucciones.isBlank()) lista.add("las instrucciones")
            if (cantidadPreguntas.toIntOrNull() == null) lista.add("la cantidad de preguntas")
            if (intentosPermitidos.toIntOrNull() == null) lista.add("los intentos permitidos")
            return lista
        }

    val estadoSinElegir: Boolean
        get() = estado.isBlank()

    val esBorrador: Boolean
        get() = faltantes.isNotEmpty() || estadoSinElegir

    val totalFaltan: Int
        get() = faltantes.size + if (estadoSinElegir) 1 else 0

    val estadoFinal: String
        get() = if (estado == "Disponible") "Disponible" else "Desactivada"
}

data class FormularioActividadErrores(
    val codigo: String? = null,
    val modulo: String? = null,
    val cantidadPreguntas: String? = null,
    val intentosPermitidos: String? = null,
    val nuevaPregunta: String? = null,
    val nuevaAlternativaA: String? = null,
    val nuevaAlternativaB: String? = null,
    val nuevaAlternativaC: String? = null,
    val nuevaCorrecta: String? = null,
    val agregarPregunta: String? = null
) {
    val camposConError: List<String>
        get() {
            val campos = mutableListOf<String>()
            if (modulo != null) campos.add("el módulo")
            if (codigo != null) campos.add("el identificador")
            if (cantidadPreguntas != null) campos.add("la cantidad de preguntas")
            if (intentosPermitidos != null) campos.add("los intentos permitidos")
            return campos
        }
}