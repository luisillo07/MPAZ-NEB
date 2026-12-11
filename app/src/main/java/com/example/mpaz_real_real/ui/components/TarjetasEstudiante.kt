package com.example.mpaz_real_real.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpaz_real_real.ui.theme.RojoAviso
import com.example.mpaz_real_real.ui.theme.RosadoError
import com.example.mpaz_real_real.ui.theme.VerdeEstado
import com.example.mpaz_real_real.ui.theme.VerdeFondo

@Composable
fun estiloTextoEstudiante(): TextStyle {
    return MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 26.sp)
}

@Composable
fun TarjetaEstudiante(
    fondo: Color,
    modifier: Modifier = Modifier,
    centrado: Boolean = false,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = MaterialTheme.shapes.medium
    Surface(
        color = fondo,
        contentColor = Color.Black,
        shape = forma,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = if (centrado) {
                Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            } else {
                Arrangement.spacedBy(8.dp)
            },
            content = contenido
        )
    }
}

@Composable
fun PildoraEstudiante(texto: String) {
    Surface(
        color = Color.White,
        contentColor = Color.Black,
        shape = CircleShape,
        modifier = Modifier.border(width = 1.dp, color = Color.Black, shape = CircleShape)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DatoEstudiante(
    valor: String,
    titulo: String,
    modifier: Modifier = Modifier,
    fondo: Color = Color.White,
    colorValor: Color = Color.Black
) {
    val forma = MaterialTheme.shapes.medium
    Surface(
        color = fondo,
        contentColor = Color.Black,
        shape = forma,
        modifier = modifier.border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorValor,
                textAlign = TextAlign.Center
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AlternativaEstudiante(
    letra: String,
    texto: String,
    seleccionada: Boolean,
    colorMarcada: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = MaterialTheme.shapes.medium
    val colorAnimado by animateColorAsState(
        targetValue = if (seleccionada) colorMarcada else Color.White,
        animationSpec = tween(durationMillis = 500),
        label = ""
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(colorAnimado)
            .border(width = 1.dp, color = Color.Black, shape = forma)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (seleccionada) Color.Black else Color.White)
                .border(width = 1.dp, color = Color.Black, shape = CircleShape)
        ) {
            Text(
                text = letra,
                color = if (seleccionada) Color.White else Color.Black,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = texto,
            color = Color.Black,
            style = estiloTextoEstudiante(),
            fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun FilaRespuestaEstudiante(
    etiqueta: String,
    respuesta: String,
    acierto: Boolean,
    modifier: Modifier = Modifier
) {
    val forma = MaterialTheme.shapes.medium
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .background(if (acierto) VerdeFondo else RosadoError)
            .border(width = 1.dp, color = Color.Black, shape = forma)
            .padding(12.dp)
    ) {
        Text(
            text = if (acierto) "✓" else "✗",
            color = if (acierto) VerdeEstado else RojoAviso,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Column {
            Text(text = etiqueta, style = MaterialTheme.typography.bodySmall)
            Text(
                text = respuesta,
                style = estiloTextoEstudiante(),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BarraAvance(
    actual: Int,
    total: Int,
    etiqueta: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Text(
            text = "$etiqueta $actual de $total",
            style = estiloTextoEstudiante(),
            fontWeight = FontWeight.Bold
        )
        LinearProgressIndicator(
            progress = { actual.toFloat() / total },
            color = color,
            trackColor = Color.White,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .border(width = 1.dp, color = Color.Black, shape = CircleShape)
        )
    }
}

@Composable
fun BotonEstudiante(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BotonCatalogo(
        texto = texto,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    )
}

@Composable
fun DialogoSalirActividad(
    fondo: Color,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    DialogoConfirmar(
        titulo = "¿Salir de la actividad?",
        mensaje = "Si sales ahora, perderás las respuestas de este intento.",
        textoConfirmar = "Salir",
        textoCancelar = "Quedarme",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar,
        fondo = fondo
    )
}

@Composable
fun EtiquetaResultadoEstudiante(correcta: Boolean) {
    Box(modifier = Modifier.border(width = 1.dp, color = Color.Black, shape = CircleShape)) {
        EtiquetaResultado(correcta = correcta)
    }
}
