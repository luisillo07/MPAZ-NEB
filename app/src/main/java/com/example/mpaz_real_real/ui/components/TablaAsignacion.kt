package com.example.mpaz_real_real.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.model.Actividad

@Composable
fun TablaAsignacion(
    estudiante: String,
    actividad: String,
    cursoDificultad: String,
    asistente: String,
    fecha: String,
    codigoTemporal: String,
    estado: String,
    detalleActividad: Actividad? = null
) {
    val forma = MaterialTheme.shapes.medium

    var verDatos by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column {
            FilaDeTexto("Estudiante", estudiante)
            LineaSeparadora()
            FilaDeTexto("Actividad", actividad)
            LineaSeparadora()
            FilaDeTexto("Curso / dificultad", cursoDificultad)
            LineaSeparadora()
            FilaDeTexto("Asistente", asistente)
            LineaSeparadora()
            FilaDeTexto("Fecha", fecha)
            LineaSeparadora()
            FilaDeTexto("Código temporal", codigoTemporal)
            LineaSeparadora()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estado",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                EtiquetaEstado(estado = estado)
            }

            if (detalleActividad != null) {
                LineaSeparadora()

                Text(
                    text = if (verDatos) "Ocultar datos de la actividad ▴" else "Ver datos de la actividad ▾",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { verDatos = !verDatos }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )

                AnimatedVisibility(visible = verDatos) {
                    Column {
                        LineaSeparadora()
                        FilaDeTexto("Módulo", detalleActividad.modulo)
                        LineaSeparadora()
                        FilaDeTexto("Contenido", detalleActividad.contenido)
                        LineaSeparadora()
                        FilaDeTextoLargo("Objetivo", detalleActividad.objetivo)
                        LineaSeparadora()
                        FilaDeTextoLargo("Instrucciones", detalleActividad.instrucciones)
                        LineaSeparadora()
                        FilaDeTexto("Cantidad de preguntas", detalleActividad.cantidadPreguntas?.toString() ?: "")
                        LineaSeparadora()
                        FilaDeTexto("Intentos permitidos", detalleActividad.intentosPermitidos?.toString() ?: "")
                    }
                }
            }
        }
    }
}

@Composable
fun TablaDatosActividad(
    actividad: String,
    cursoDificultad: String,
    asistente: String
) {
    val forma = MaterialTheme.shapes.medium

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column {
            FilaDeTexto("Actividad asignada", actividad)
            LineaSeparadora()
            FilaDeTexto("Curso / dificultad", cursoDificultad)
            LineaSeparadora()
            FilaDeTexto("Asistente responsable", asistente)
        }
    }
}

@Composable
fun FilaDeTexto(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun FilaDeTextoLargo(etiqueta: String, texto: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun LineaSeparadora() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.Black)
    )
}
