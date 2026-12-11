package com.example.mpaz_real_real.ui.components

import androidx.compose.runtime.Composable
import android.net.Uri
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

@Composable
fun PantallazoPregunta(uri: Uri?) {
    if (uri != null) {
        AsyncImage(
            model = uri,
            contentDescription = "Pantallazo de la pregunta que más le costó",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(MaterialTheme.shapes.medium)
                .border(1.dp, Color.Black, MaterialTheme.shapes.medium)
        )
    }
}