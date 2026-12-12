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
import androidx.compose.material3.IconButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.mpaz_real_real.R
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.tooling.preview.Preview
import com.example.mpaz_real_real.ui.theme.Mpaz_real_realTheme

@Composable
fun DialogoRecuperarContrasenia(
    recuperar: RecuperarUiState,
    onUsuarioChange: (String) -> Unit,
    onNuevaChange: (String) -> Unit,
    onRepetirChange: (String) -> Unit,
    onEnviar: () -> Unit,
    onCancelar: () -> Unit,
    horizontal: Boolean = false
) {
    val forma = MaterialTheme.shapes.medium
    val anchoVentana = if (horizontal) Modifier.fillMaxWidth(0.75f) else Modifier.fillMaxWidth()

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = !horizontal)
    ) {
        Surface(
            color = Beige,
            shape = forma,
            modifier = anchoVentana.border(width = 1.dp, color = Color.Black, shape = forma)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(color = Color.White, shape = CircleShape) {
                    Text(
                        text = "Recuperar",
                        color = Color.Black,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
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
                    error = recuperar.errorUsuario,
                    ayuda = "El mismo con que entras a la app"
                )

                if (horizontal) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CampoNuevaContrasenia(recuperar, onNuevaChange)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            CampoRepetirContrasenia(recuperar, onRepetirChange)
                        }
                    }
                } else {
                    CampoNuevaContrasenia(recuperar, onNuevaChange)
                    CampoRepetirContrasenia(recuperar, onRepetirChange)
                }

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
    }
}

@Composable
private fun CampoNuevaContrasenia(
    recuperar: RecuperarUiState,
    onNuevaChange: (String) -> Unit
) {
    CampoRecuperar(
        valor = recuperar.nuevaContrasenia,
        onCambio = onNuevaChange,
        etiqueta = "Nueva contraseña",
        icono = Icons.Default.Lock,
        error = recuperar.errorNueva,
        ayuda = "Entre 4 y 30 caracteres",
        esContrasenia = true
    )
}

@Composable
private fun CampoRepetirContrasenia(
    recuperar: RecuperarUiState,
    onRepetirChange: (String) -> Unit
) {
    CampoRecuperar(
        valor = recuperar.repetirContrasenia,
        onCambio = onRepetirChange,
        etiqueta = "Repetir contraseña",
        icono = Icons.Default.Lock,
        error = recuperar.errorRepetir,
        ayuda = "Escríbela igual que la nueva",
        esContrasenia = true
    )
}

@Composable
fun CampoRecuperar(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String?,
    ayuda: String? = null,
    esContrasenia: Boolean = false
) {
    var contraseniaVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(imageVector = icono, contentDescription = null) },
        trailingIcon = if (error != null || esContrasenia) {
            {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (error != null) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Error")
                    }
                    if (esContrasenia) {
                        IconButton(onClick = { contraseniaVisible = !contraseniaVisible }) {
                            Icon(
                                painter = painterResource(
                                    id = if (contraseniaVisible) R.drawable.ic_ojo_abierto else R.drawable.ic_ojo_tachado
                                ),
                                contentDescription = if (contraseniaVisible) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    }
                }
            }
        } else {
            null
        },
        visualTransformation = if (esContrasenia && !contraseniaVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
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

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun DialogoRecuperarContraseniaPreview() {
    Mpaz_real_realTheme {
        DialogoRecuperarContrasenia(
            recuperar = RecuperarUiState(usuario = "docente"),
            onUsuarioChange = {},
            onNuevaChange = {},
            onRepetirChange = {},
            onEnviar = {},
            onCancelar = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 891, heightDp = 411)
@Composable
fun DialogoRecuperarContraseniaHorizontalPreview() {
    Mpaz_real_realTheme {
        DialogoRecuperarContrasenia(
            recuperar = RecuperarUiState(usuario = "docente"),
            onUsuarioChange = {},
            onNuevaChange = {},
            onRepetirChange = {},
            onEnviar = {},
            onCancelar = {},
            horizontal = true
        )
    }
}