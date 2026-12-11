package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.R
import com.example.mpaz_real_real.ui.utils.colorFondo

@Composable
fun IlustracionMateria(
    modulo: String,
    tamano: Dp,
    modifier: Modifier = Modifier
) {
    val esMatematica = modulo == "Matemática"
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(colorFondo(modulo))
            .border(width = 2.dp, color = Color.Black, shape = CircleShape)
    ) {
        Image(
            painter = painterResource(if (esMatematica) R.drawable.ic_calculadora else R.drawable.ic_libro),
            contentDescription = if (esMatematica) "Dibujo de una calculadora" else "Dibujo de un libro",
            modifier = Modifier.size(tamano * 0.65f)
        )
    }
}

@Composable
fun PasoEstudiante(
    numero: String,
    texto: String,
    modifier: Modifier = Modifier,
    maxLineas: Int = Int.MAX_VALUE
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(width = 1.dp, color = Color.Black, shape = CircleShape)
        ) {
            Text(
                text = numero,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = texto,
            style = estiloTextoEstudiante(),
            maxLines = maxLineas,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }
}
