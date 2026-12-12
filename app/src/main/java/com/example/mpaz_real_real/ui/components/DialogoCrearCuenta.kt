package com.example.mpaz_real_real.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.mpaz_real_real.model.RegistroUiState
import com.example.mpaz_real_real.ui.theme.Beige
import androidx.compose.ui.tooling.preview.Preview
import com.example.mpaz_real_real.ui.theme.Mpaz_real_realTheme
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.fillMaxHeight

private val cursosEstudiante = listOf("Sin curso", "1.º básico", "2.º básico", "3.º básico", "4.º básico")

@Composable
fun DialogoCrearCuenta(
    registro: RegistroUiState,
    onUsuarioChange: (String) -> Unit,
    onAliasChange: (String) -> Unit,
    onContraseniaChange: (String) -> Unit,
    onRepetirChange: (String) -> Unit,
    onNombreChange: (String) -> Unit,
    onCursoChange: (String) -> Unit,
    onEnviar: () -> Unit,
    onCancelar: () -> Unit,
    horizontal: Boolean = false
) {
    val forma = RoundedCornerShape(32.dp)
    val tamanioVentana = if (horizontal) Modifier.fillMaxWidth(0.6f).fillMaxHeight(0.8f) else Modifier.fillMaxWidth()

    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(usePlatformDefaultWidth = !horizontal)
    ) {
        Surface(
            color = Beige,
            shape = forma,
            modifier = tamanioVentana.border(width = 1.dp, color = Color.Black, shape = forma)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(color = Color.White, shape = CircleShape) {
                    Text(
                        text = "Registro",
                        color = Color.Black,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Crear cuenta",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Completa tus datos. El administrador revisará tu solicitud y te asignará un rol.",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyMedium
                )

                CampoRecuperar(
                    valor = registro.usuario,
                    onCambio = onUsuarioChange,
                    etiqueta = "Usuario",
                    icono = Icons.Default.Person,
                    error = registro.errorUsuario,
                    ayuda = "Con él entras a la app. Es único y no se puede cambiar."
                )
                CampoRecuperar(
                    valor = registro.alias,
                    onCambio = onAliasChange,
                    etiqueta = "Alias",
                    icono = Icons.Default.Face,
                    error = registro.errorAlias,
                    ayuda = "Es cómo te verán en la app. Otra persona puede tener el mismo."
                )
                CampoRecuperar(
                    valor = registro.contrasenia,
                    onCambio = onContraseniaChange,
                    etiqueta = "Contraseña",
                    icono = Icons.Default.Lock,
                    error = registro.errorContrasenia,
                    esContrasenia = true
                )
                CampoRecuperar(
                    valor = registro.repetirContrasenia,
                    onCambio = onRepetirChange,
                    etiqueta = "Repetir contraseña",
                    icono = Icons.Default.Lock,
                    error = registro.errorRepetir,
                    esContrasenia = true
                )

                Text(
                    text = "Solo si eres estudiante",
                    color = Color.Black,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tu nombre y tu curso van en tu ficha, para que la asistente te asigne actividades. Si eres docente o asistente, deja el nombre vacío y el curso en «Sin curso».",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodySmall
                )
                CampoRecuperar(
                    valor = registro.nombre,
                    onCambio = onNombreChange,
                    etiqueta = "Nombre",
                    icono = Icons.Default.AccountCircle,
                    error = registro.errorNombre
                )
                CampoDesplegable(
                    valor = if (registro.curso.isEmpty()) "Sin curso" else registro.curso,
                    opciones = cursosEstudiante,
                    onElegir = { curso -> onCursoChange(if (curso == "Sin curso") "" else curso) },
                    etiqueta = "Curso",
                    error = registro.errorCurso,
                    icono = Icons.Default.Home
                )

                if (registro.errorServidor != null) {
                    MensajeError(texto = registro.errorServidor)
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

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun DialogoCrearCuentaPreview() {
    Mpaz_real_realTheme {
        DialogoCrearCuenta(
            registro = RegistroUiState(usuario = "ana.perez", alias = "Anita", nombre = "Ana Pérez", curso = "2.º básico"),
            onUsuarioChange = {},
            onAliasChange = {},
            onContraseniaChange = {},
            onRepetirChange = {},
            onNombreChange = {},
            onCursoChange = {},
            onEnviar = {},
            onCancelar = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun DialogoCrearCuentaHorizontalPreview() {
    Mpaz_real_realTheme {
        DialogoCrearCuenta(
            registro = RegistroUiState(usuario = "ana.perez", alias = "Anita", nombre = "Ana Pérez", curso = "2.º básico"),
            onUsuarioChange = {},
            onAliasChange = {},
            onContraseniaChange = {},
            onRepetirChange = {},
            onNombreChange = {},
            onCursoChange = {},
            onEnviar = {},
            onCancelar = {},
            horizontal = true
        )
    }
}