package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente

@Composable
fun EncabezadoEstudiante(
    titulo: String,
    etiqueta: String,
    color: Color,
    derecha: @Composable () -> Unit = {}
) {
    val medidas = obtenerMedidasAsistente()
    val compacta = medidas.alturaCompacta
    Surface(
        color = color,
        contentColor = Color.Black,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = medidas.margen, vertical = if (compacta) 2.dp else 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = etiqueta,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = titulo,
                    style = if (compacta) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = if (compacta) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            derecha()
        }
    }
}
