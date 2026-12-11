package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpaz_real_real.ui.theme.AmarilloVivo
import com.example.mpaz_real_real.ui.theme.GrisClaroResumen
import com.example.mpaz_real_real.ui.theme.RojoAviso
import com.example.mpaz_real_real.ui.theme.RosadoError
import com.example.mpaz_real_real.ui.theme.TextoNoDisponible
import com.example.mpaz_real_real.ui.theme.VerdeEstado
import com.example.mpaz_real_real.ui.theme.VerdeFondo

private fun mensajeResultado(aciertos: Int, total: Int): String {
    if (total <= 0) return "¡Gracias por responder!"
    val porcentaje = aciertos * 100 / total
    return when {
        aciertos == total -> "¡Todo correcto, excelente!"
        porcentaje >= 75 -> "¡Muy bien!"
        porcentaje >= 50 -> "¡Buen intento!"
        else -> "¡Sigue practicando!"
    }
}

@Composable
fun TarjetaResultadoEstudiante(
    aciertos: Int,
    total: Int,
    restantes: Int,
    fondo: Color,
    enFila: Boolean
) {
    val estrellasTotales = total.coerceAtMost(5)
    val estrellasAmarillas = if (total <= 5) aciertos else aciertos * 5 / total
    val textoIntentos = if (restantes == 1) "Te queda 1 intento." else "Te quedan $restantes intentos."
    val tiraEstrellas: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(estrellasTotales) { posicion ->
                Text(
                    text = "★",
                    fontSize = if (enFila) 28.sp else 36.sp,
                    color = if (posicion < estrellasAmarillas) AmarilloVivo else Color(0xFFBDBDBD)
                )
            }
        }
    }
    TarjetaEstudiante(fondo = fondo) {
        if (enFila) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$aciertos de $total",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "respuestas correctas", style = estiloTextoEstudiante())
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    tiraEstrellas()
                    Text(
                        text = mensajeResultado(aciertos, total),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = textoIntentos,
                        style = estiloTextoEstudiante(),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Enviaste tus respuestas.",
                    style = estiloTextoEstudiante(),
                    textAlign = TextAlign.Center
                )
                tiraEstrellas()
                Text(
                    text = "$aciertos de $total",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "respuestas correctas", style = estiloTextoEstudiante())
                Text(
                    text = mensajeResultado(aciertos, total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = textoIntentos,
                    style = estiloTextoEstudiante(),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun TiraPreguntasEstudiante(
    resultados: List<Boolean?>,
    unidad: String,
    compacta: Boolean = false
) {
    val tamano = when {
        compacta -> 36.dp
        resultados.size <= 6 -> 44.dp
        resultados.size <= 9 -> 32.dp
        else -> 24.dp
    }
    TarjetaEstudiante(fondo = Color.White) {
        if (!compacta) {
            Text(
                text = "Así te fue en cada $unidad",
                style = estiloTextoEstudiante(),
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            resultados.forEachIndexed { posicion, acierto ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(tamano)
                            .clip(CircleShape)
                            .background(
                                when (acierto) {
                                    true -> VerdeFondo
                                    false -> RosadoError
                                    null -> GrisClaroResumen
                                }
                            )
                            .border(width = 1.dp, color = Color.Black, shape = CircleShape)
                    ) {
                        Text(
                            text = when (acierto) {
                                true -> "✓"
                                false -> "✗"
                                null -> "–"
                            },
                            color = when (acierto) {
                                true -> VerdeEstado
                                false -> RojoAviso
                                null -> TextoNoDisponible
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(text = "${posicion + 1}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
