package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.mpaz_real_real.ui.utils.colorFondoEstado

@Composable
fun FilaAlternativa(
    letra: String,
    valor: String,
    onValorChange: (String) -> Unit,
    esCorrecta: Boolean,
    error: String?,
    onMarcarCorrecta: () -> Unit
) {
    val forma = MaterialTheme.shapes.medium

    var ultimoError by remember { mutableStateOf("") }
    if (error != null) {
        ultimoError = error
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = valor,
                onValueChange = onValorChange,
                label = { Text("Alternativa $letra") },
                singleLine = true,
                shape = forma,
                modifier = if (error != null) {
                    Modifier
                        .weight(1f)
                        .background(colorFondoEstado("pendiente"), forma)
                        .border(width = 1.dp, color = Color.Black, shape = forma)
                } else {
                    Modifier.weight(1f)
                }
            )
            RadioButton(
                selected = esCorrecta,
                onClick = onMarcarCorrecta
            )
        }
        AnimatedVisibility(
            visible = error != null,
            enter = slideInVertically() + fadeIn()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = ultimoError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}