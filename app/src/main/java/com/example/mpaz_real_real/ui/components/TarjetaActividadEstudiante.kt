package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.ui.theme.GrisClaroResumen
import com.example.mpaz_real_real.ui.utils.colorFondo

@Composable
fun TarjetaActividadEstudiante(
    actividad: Actividad,
    intentosUsados: Int,
    botonAncho: Boolean,
    onEntrar: () -> Unit
) {
    val permitidos = actividad.intentosPermitidos ?: 0
    val quedan = intentosUsados < permitidos
    val informacion: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PildoraEstudiante(texto = actividad.modulo)
            PildoraEstudiante(texto = actividad.curso)
        }
        Text(
            text = actividad.nombre,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Intentos: $intentosUsados de $permitidos  " +
                "●".repeat(intentosUsados.coerceAtMost(permitidos)) +
                "○".repeat((permitidos - intentosUsados).coerceAtLeast(0)),
            style = estiloTextoEstudiante(),
            fontWeight = FontWeight.Bold
        )
    }
    TarjetaEstudiante(
        fondo = if (quedan) colorFondo(actividad.modulo) else GrisClaroResumen
    ) {
        if (botonAncho && quedan) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) { informacion() }
                BotonEstudiante(
                    texto = if (intentosUsados == 0) "Comenzar" else "Continuar",
                    onClick = onEntrar,
                    modifier = Modifier.width(200.dp)
                )
            }
        } else {
            informacion()
            if (quedan) {
                BotonEstudiante(
                    texto = if (intentosUsados == 0) "Comenzar" else "Continuar",
                    onClick = onEntrar
                )
            } else {
                Text(
                    text = "Ya usaste todos los intentos.",
                    style = estiloTextoEstudiante(),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
