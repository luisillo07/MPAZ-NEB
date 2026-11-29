package com.example.mpaz_real_real.ui.utils

fun prefijoDelModulo(modulo: String): String = when (modulo) {
    "Lectura" -> "LEC"
    "Matemática" -> "MAT"
    else -> ""
}

fun siguienteIdentificador(modulo: String, codigosExistentes: List<String>): String {
    val prefijo = prefijoDelModulo(modulo)
    if (prefijo.isEmpty()) return ""

    val formato = Regex("^" + prefijo + "-([0-9]{3})$", RegexOption.IGNORE_CASE)
    var mayor = 0
    for (codigo in codigosExistentes) {
        val numero = formato.find(codigo.trim())?.groupValues?.get(1)?.toIntOrNull()
        if (numero != null && numero > mayor) {
            mayor = numero
        }
    }

    val siguiente = if (mayor >= 999) 999 else mayor + 1
    return prefijo + "-" + siguiente.toString().padStart(3, '0')
}
