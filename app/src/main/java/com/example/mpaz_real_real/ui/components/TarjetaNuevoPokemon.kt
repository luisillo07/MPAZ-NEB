package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.mpaz_real_real.ui.theme.Beige

@Composable
fun TarjetaNuevoPokemon(
    mensaje: String?,
    imagen: String?
) {
    if (mensaje == null) {
        TarjetaEstudiante(fondo = Beige) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                Text(text = "Buscando tu Pokémon...")
            }
        }
    } else if (imagen == null) {
        MensajeError(texto = mensaje)
    } else {
        TarjetaEstudiante(fondo = Beige) {
            PildoraEstudiante(texto = "¡Nuevo Pokémon!")
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(190.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(width = 1.dp, color = Color.Black, shape = CircleShape)
            ) {
                AsyncImage(
                    model = imagen,
                    contentDescription = "Imagen de tu Pokémon",
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.size(160.dp)
                )
            }
            Text(
                text = mensaje,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
