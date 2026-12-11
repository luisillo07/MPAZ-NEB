package com.example.mpaz_real_real.ui.utils

import com.example.mpaz_real_real.data.local.entity.ResultadoEntity
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.model.Asignacion
import com.example.mpaz_real_real.model.Estudiante

fun mensajeCodigoTemporal(
    codigo: String,
    usuario: String,
    asignaciones: List<Asignacion>,
    estudiantes: List<Estudiante>,
    actividades: List<Actividad>,
    resultados: List<ResultadoEntity>,
    ahora: Long
): String? {
    if (codigo.isEmpty()) return "Escribe tu código."
    if (codigo.length < 6) return "El código tiene 6 números."
    val asignacion = asignaciones.firstOrNull { it.codigoTemporal == codigo }
        ?: return "Ese código no existe."
    val duenio = estudiantes.firstOrNull { it.codigo == asignacion.estudianteCodigo }
    if (duenio?.usuario != usuario) return "Ese código no es tuyo."
    if (asignacion.estado == "finalizada") return "Esa actividad ya fue terminada."
    if (asignacion.fechaLimite < ahora) return "El plazo de esa actividad terminó."
    val actividad = actividades.firstOrNull { it.codigo == asignacion.actividadCodigo }
        ?: return "Esa actividad no está disponible."
    val usados = resultados.count { it.codigoActividad == actividad.codigo }
    if (usados >= (actividad.intentosPermitidos ?: 0)) {
        return "Ya usaste todos los intentos de esa actividad."
    }
    return null
}
