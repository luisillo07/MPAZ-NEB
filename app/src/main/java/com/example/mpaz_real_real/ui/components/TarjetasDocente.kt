package com.example.mpaz_real_real.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.model.Pregunta
import com.example.mpaz_real_real.model.alternativas
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.GrisBarra
import com.example.mpaz_real_real.ui.theme.OcreOscuro
import com.example.mpaz_real_real.ui.theme.RojoAviso
import com.example.mpaz_real_real.ui.utils.colorFondo
import com.example.mpaz_real_real.ui.utils.colorFondoEstado
import com.example.mpaz_real_real.ui.utils.colorTextoEstado

@Composable
fun EtiquetaEstadoActividad(
    estado: String,
    onClick: (() -> Unit)? = null
) {
    val texto = when (estado) {
        "disponible" -> "Disponible"
        "desactivada" -> "Desactivada"
        else -> "Borrador"
    }
    val fondo = when (estado) {
        "disponible" -> colorFondoEstado("finalizada")
        "desactivada" -> GrisBarra
        else -> Beige
    }
    val colorTexto = when (estado) {
        "disponible" -> colorTextoEstado("finalizada")
        "desactivada" -> Color.Black
        else -> OcreOscuro
    }
    val esBoton = onClick != null

    Surface(
        color = fondo,
        shape = CircleShape,
        modifier = if (esBoton) {
            Modifier
                .border(width = 1.dp, color = Color.Black, shape = CircleShape)
                .clickable { onClick() }
        } else {
            Modifier
        }
    ) {
        Text(
            text = if (esBoton) "$texto ⇄" else texto,
            color = colorTexto,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = if (esBoton) 8.dp else 4.dp)
        )
    }
}

@Composable
private fun BotonTarjeta(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorTexto: Color = Color.Black
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = Beige, contentColor = colorTexto),
        border = BorderStroke(2.dp, Color.Black),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(text = texto, maxLines = 1)
    }
}

@Composable
fun TarjetaActividadDocente(
    actividad: Actividad,
    onRevisar: () -> Unit,
    onEditar: () -> Unit,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    val forma = MaterialTheme.shapes.medium

    val tenue = if (actividad.estado == "desactivada") Modifier.alpha(0.65f) else Modifier

    Surface(
        color = colorFondo(actividad.modulo),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
            .clickable { onRevisar() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actividad.nombre,
                    color = Color.Black,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .then(tenue)
                )
                Spacer(modifier = Modifier.width(12.dp))
                EtiquetaEstadoActividad(estado = actividad.estado, onClick = onCambiarEstado)
            }
            Text(
                text = listOf(actividad.codigo, actividad.modulo, actividad.curso)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                color = Color.Black,
                style = MaterialTheme.typography.bodyMedium,
                modifier = tenue
            )
            Text(
                text = listOf(actividad.contenido, actividad.dificultad)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                    .ifBlank { "Faltan datos por completar" },
                color = Color.Black,
                style = MaterialTheme.typography.bodyMedium,
                modifier = tenue
            )
            Text(
                text = "Preguntas: ${actividad.cantidadPreguntas ?: "—"} · Intentos: ${actividad.intentosPermitidos ?: "—"}",
                color = Color.Black,
                style = MaterialTheme.typography.bodySmall,
                modifier = tenue
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BotonTarjeta("Revisar", onRevisar, Modifier.weight(1f))
                BotonTarjeta("Editar", onEditar, Modifier.weight(1f))
                BotonTarjeta("Eliminar", onEliminar, Modifier.weight(1f), colorTexto = RojoAviso)
            }
        }
    }
}

@Composable
fun EtiquetaFiltroActivo(
    texto: String,
    onQuitar: () -> Unit
) {
    Surface(
        color = Beige,
        shape = CircleShape,
        modifier = Modifier
            .border(width = 1.dp, color = Color.Black, shape = CircleShape)
            .clickable { onQuitar() }
    ) {
        Text(
            text = "Mostrando: $texto  ✕",
            color = Color.Black,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CampoBusqueda(
    valor: String,
    onValorChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = MaterialTheme.shapes.medium

    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        placeholder = { Text("Buscar por nombre o ID") },
        singleLine = true,
        shape = forma,
        trailingIcon = {
            if (valor.isNotEmpty()) {
                Text(
                    text = "✕",
                    modifier = Modifier
                        .clickable { onValorChange("") }
                        .padding(12.dp)
                )
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun TarjetaSeccion(
    titulo: String,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = MaterialTheme.shapes.medium

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = titulo.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            contenido()
        }
    }
}

@Composable
fun TarjetaPreguntaDocente(
    titulo: String,
    pregunta: Pregunta,
    onQuitar: (() -> Unit)? = null
) {
    val forma = MaterialTheme.shapes.medium
    val letras = listOf("A", "B", "C")
    val alternativas = pregunta.alternativas()

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (pregunta.tipo.isNotBlank()) {
                    Surface(color = Beige, shape = CircleShape) {
                        Text(
                            text = pregunta.tipo,
                            color = Color.Black,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
                if (onQuitar != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    BotonTarjeta("Quitar", onQuitar, colorTexto = RojoAviso)
                }
            }

            Text(text = pregunta.enunciado, style = MaterialTheme.typography.bodyLarge)

            if (pregunta.datosNumericos.isNotBlank()) {
                Text(text = "Datos: ${pregunta.datosNumericos}", style = MaterialTheme.typography.bodyMedium)
            }
            if (pregunta.operacion.isNotBlank()) {
                Text(text = "Operación: ${pregunta.operacion}", style = MaterialTheme.typography.bodyMedium)
            }

            for (i in 0..2) {
                val correcta = pregunta.correcta == i
                Surface(
                    color = if (correcta) colorFondoEstado("finalizada") else Color.Transparent,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (correcta) {
                            "✔ ${letras[i]}) ${alternativas[i]}"
                        } else {
                            "${letras[i]}) ${alternativas[i]}"
                        },
                        color = if (correcta) Color.Black else Color.Unspecified,
                        fontWeight = if (correcta) FontWeight.Bold else FontWeight.Normal,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            if (pregunta.procedimiento.isNotBlank()) {
                Text(text = "Procedimiento: ${pregunta.procedimiento}", style = MaterialTheme.typography.bodyMedium)
            }
            if (pregunta.retroalimentacion.isNotBlank()) {
                Surface(
                    color = colorFondoEstado("en desarrollo"),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Retroalimentación: ${pregunta.retroalimentacion}",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaAvisoBorrador(
    faltantes: List<String>,
    estadoFinal: String,
    estadoSinElegir: Boolean = false
) {
    val forma = MaterialTheme.shapes.medium
    val incompleta = faltantes.isNotEmpty() || estadoSinElegir

    Surface(
        color = if (incompleta) colorFondoEstado("en desarrollo") else colorFondoEstado("finalizada"),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "RESULTADO AL GUARDAR",
                color = Color.Black,
                fontSize = 12.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color.White, shape = CircleShape) {
                    Text(
                        text = if (incompleta) "Borrador" else estadoFinal,
                        color = if (incompleta) OcreOscuro else colorTextoEstado("finalizada"),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            if (incompleta) {
                Text(
                    text = "Se guardará como borrador. Falta:",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyMedium
                )
                for (dato in faltantes) {
                    Text(
                        text = "•  $dato",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (estadoSinElegir) {
                    Text(
                        text = "•  elegir el estado (selector «Estado» de arriba)",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                Text(
                    text = "Están todos los datos necesarios.",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
