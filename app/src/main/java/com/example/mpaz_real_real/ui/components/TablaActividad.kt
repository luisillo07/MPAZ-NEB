package com.example.mpaz_real_real.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
fun TablaActividad(
    actividad: Actividad,
    onCambiarEstado: (() -> Unit)? = null,
    mostrarEstado: Boolean = true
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
            FilaDeTexto("Identificador", actividad.codigo)
            LineaSeparadora()
            FilaDeTexto("Módulo", actividad.modulo)
            LineaSeparadora()
            FilaDeTexto("Curso / dificultad", "${actividad.curso} · ${actividad.dificultad}")
            LineaSeparadora()
            FilaDeTexto("Contenido", actividad.contenido)
            LineaSeparadora()
            FilaDeTextoLargo("Objetivo pedagógico", actividad.objetivo.ifBlank { "Sin definir" })
            LineaSeparadora()
            FilaDeTextoLargo("Instrucciones", actividad.instrucciones.ifBlank { "Sin definir" })
            LineaSeparadora()
            FilaDeTexto("Cantidad de preguntas", actividad.cantidadPreguntas?.toString() ?: "Sin definir")
            LineaSeparadora()
            FilaDeTexto("Intentos permitidos", actividad.intentosPermitidos?.toString() ?: "Sin definir")
            LineaSeparadora()
            FilaDeTexto("Docente", actividad.docente.ifBlank { "Sin registrar" })

            if (mostrarEstado) {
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
                    EtiquetaEstadoActividad(estado = actividad.estado, onClick = onCambiarEstado)
                }
            }
        }
    }
}

@Composable
fun TablaActividadPlegable(
    actividad: Actividad,
    onCambiarEstado: (() -> Unit)? = null
) {
    val forma = MaterialTheme.shapes.medium
    var verTodo by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.animateContentSize()) {
        Surface(
            color = fondoTarjetaResumen(),
            shape = forma,
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = Color.Black, shape = forma)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = listOf(actividad.codigo, actividad.modulo, actividad.curso, actividad.dificultad)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    EtiquetaEstadoActividad(estado = actividad.estado, onClick = onCambiarEstado)
                }
                LineaSeparadora()
                Text(
                    text = if (verTodo) "Ocultar los datos ▴" else "Ver todos los datos ▾",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { verTodo = !verTodo }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        }

        AnimatedVisibility(visible = verTodo) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                TablaActividad(actividad = actividad, mostrarEstado = false)
            }
        }
    }
}

@Composable
fun TarjetaTextoLectura(actividad: Actividad) {
    val forma = MaterialTheme.shapes.medium

    var verTexto by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column {
            FilaDeTexto("Título del texto", actividad.tituloTexto.ifBlank { "Sin definir" })
            LineaSeparadora()
            FilaDeTexto("Tipo de texto", actividad.tipoTexto.ifBlank { "Sin definir" })
            LineaSeparadora()
            FilaDeTexto("Nivel de vocabulario", actividad.nivelVocabulario.ifBlank { "Sin definir" })
            LineaSeparadora()

            Text(
                text = if (verTexto) "Ocultar el texto ▴" else "Ver el texto completo ▾",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { verTexto = !verTexto }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            )

            AnimatedVisibility(visible = verTexto) {
                Column {
                    LineaSeparadora()
                    FilaDeTextoLargo(
                        "Contenido del texto",
                        actividad.contenidoTexto.ifBlank { "Esta actividad todavía no tiene texto." }
                    )
                }
            }
        }
    }
}
