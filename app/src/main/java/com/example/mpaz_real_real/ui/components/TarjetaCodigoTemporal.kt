package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TarjetaCodigoTemporal(
    codigo: String,
    error: String?,
    onCodigoChange: (String) -> Unit,
    onEntrar: () -> Unit,
    modifier: Modifier = Modifier,
    enFila: Boolean = false
) {
    TarjetaSeccion(titulo = "Código temporal", modifier = modifier) {
        Text(
            text = "Escribe el código que te dio tu profesor o profesora.",
            style = estiloTextoEstudiante()
        )
        if (enFila) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                CampoFormulario(
                    etiqueta = "Código de 6 números",
                    valor = codigo,
                    onValorChange = onCodigoChange,
                    error = error,
                    numerico = true,
                    modifier = Modifier.weight(1f)
                )
                BotonEstudiante(
                    texto = "Entrar",
                    onClick = onEntrar,
                    modifier = Modifier
                        .width(120.dp)
                        .padding(top = 28.dp)
                )
            }
        } else {
            CampoFormulario(
                etiqueta = "Código de 6 números",
                valor = codigo,
                onValorChange = onCodigoChange,
                error = error,
                numerico = true
            )
            BotonEstudiante(texto = "Entrar", onClick = onEntrar)
        }
    }
}
