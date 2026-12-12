package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.model.RecuperarUiState
import com.example.mpaz_real_real.ui.theme.Beige

@Composable
fun DialogoRecuperarContrasenia(
    recuperar: RecuperarUiState,
    onUsuarioChange: (String) -> Unit,
    onNuevaChange: (String) -> Unit,
    onRepetirChange: (String) -> Unit,
    onEnviar: () -> Unit,
    onCancelar: () -> Unit
) {
    DialogoTarjeta(
        etiqueta = "Recuperar",
        colorEtiqueta = Color.Black,
        fondo = Beige,
        titulo = "¿Olvidaste tu contraseña?",
        onCerrar = onCancelar
    ) {
        Text(
            text = "Escribe tu usuario y la contraseña nueva. El administrador debe aprobar el cambio.",
            color = Color.Black,
            style = MaterialTheme.typography.bodyMedium
        )

        CampoRecuperar(
            valor = recuperar.usuario,
            onCambio = onUsuarioChange,
            etiqueta = "Usuario",
            icono = Icons.Default.Person,
            error = recuperar.errorUsuario
        )
        CampoRecuperar(
            valor = recuperar.nuevaContrasenia,
            onCambio = onNuevaChange,
            etiqueta = "Nueva contraseña",
            icono = Icons.Default.Lock,
            error = recuperar.errorNueva
        )
        CampoRecuperar(
            valor = recuperar.repetirContrasenia,
            onCambio = onRepetirChange,
            etiqueta = "Repetir contraseña",
            icono = Icons.Default.Lock,
            error = recuperar.errorRepetir
        )

        if (recuperar.errorServidor != null) {
            MensajeError(texto = recuperar.errorServidor)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BotonCatalogo("Cancelar", onCancelar, Modifier.weight(1f))
            BotonCatalogo("Enviar", onEnviar, Modifier.weight(1f))
        }
    }
}

@Composable
fun CampoRecuperar(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String?,
    ayuda: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(imageVector = icono, contentDescription = null) },
        trailingIcon = if (error != null) {
            { Icon(imageVector = Icons.Default.Warning, contentDescription = "Error") }
        } else {
            null
        },
        isError = error != null,
        supportingText = (error ?: ayuda)?.let { mensaje ->
            { Text(text = mensaje) }
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            errorTextColor = Color.Black
        ),
        modifier = Modifier.fillMaxWidth()
    )
}