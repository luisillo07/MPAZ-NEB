package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.ui.theme.Beige

@Composable
fun BotonPerfil(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .background(color = Beige, shape = CircleShape)
            .border(width = 2.dp, color = Color.Black, shape = CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Mi perfil",
            tint = Color.Black
        )
    }
}