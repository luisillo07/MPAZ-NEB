package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mpaz_real_real.model.PerfilUiState
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.CampoRecuperar
import com.example.mpaz_real_real.ui.components.DialogoAviso
import com.example.mpaz_real_real.ui.components.MensajeError
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.Mpaz_real_realTheme
import com.example.mpaz_real_real.ui.utils.colorFondoEstado
import com.example.mpaz_real_real.ui.utils.colorTextoEstado
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.LoginViewModel

@Composable
fun MiPerfilScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val estado by viewModel.state.collectAsState()
    val entradaActual by navController.currentBackStackEntryAsState()
    val medidas = obtenerMedidasAsistente()

    LaunchedEffect(Unit) {
        viewModel.abrirPerfil()
    }

    MiPerfilContenido(
        usuario = estado.usuarioSesion,
        rol = nombreRol(estado.tipoSesion),
        perfil = estado.perfil,
        margen = medidas.margen,
        expandida = medidas.expandida,
        onAliasChange = viewModel::perfilAliasChanged,
        onActualChange = viewModel::perfilActualChanged,
        onNuevaChange = viewModel::perfilNuevaChanged,
        onRepetirChange = viewModel::perfilRepetirChanged,
        onGuardar = viewModel::guardarPerfil,
        onVolver = {
            if (entradaActual?.destination?.route == Screen.MiPerfil.route) {
                navController.popBackStack()
            }
        }
    )

    if (estado.perfil.guardado) {
        DialogoAviso(
            titulo = "Perfil guardado",
            mensaje = "Tus cambios quedaron guardados.",
            fondo = colorFondoEstado("finalizada"),
            onCerrar = viewModel::cerrarAvisoPerfil,
            etiqueta = "Listo",
            colorEtiqueta = colorTextoEstado("finalizada")
        )
    }
}

@Composable
fun MiPerfilContenido(
    usuario: String,
    rol: String,
    perfil: PerfilUiState,
    margen: Dp,
    expandida: Boolean,
    onAliasChange: (String) -> Unit,
    onActualChange: (String) -> Unit,
    onNuevaChange: (String) -> Unit,
    onRepetirChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onVolver: () -> Unit
) {
    val forma = RoundedCornerShape(32.dp)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = margen, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MI PERFIL",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = usuario,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    BotonCatalogo(texto = "Volver", onClick = onVolver)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = margen, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = Beige,
                    shape = forma,
                    modifier = Modifier
                        .fillMaxWidth(if (expandida) 0.6f else 1f)
                        .border(width = 1.dp, color = Color.Black, shape = forma)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = Color.White, shape = CircleShape) {
                            Text(
                                text = rol,
                                color = Color.Black,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Tus datos",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tu usuario es «$usuario». Con él entras a la app y no se puede cambiar.",
                            color = Color.Black,
                            style = MaterialTheme.typography.bodySmall
                        )
                        CampoRecuperar(
                            valor = perfil.alias,
                            onCambio = onAliasChange,
                            etiqueta = "Alias",
                            icono = Icons.Default.Face,
                            error = perfil.errorAlias,
                            ayuda = "Es cómo te verán en la app. Otra persona puede tener el mismo."
                        )

                        Text(
                            text = "Cambiar contraseña (opcional)",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        CampoRecuperar(
                            valor = perfil.nuevaContrasenia,
                            onCambio = onNuevaChange,
                            etiqueta = "Nueva contraseña",
                            icono = Icons.Default.Lock,
                            error = perfil.errorNueva,
                            esContrasenia = true
                        )
                        CampoRecuperar(
                            valor = perfil.repetirContrasenia,
                            onCambio = onRepetirChange,
                            etiqueta = "Repetir contraseña",
                            icono = Icons.Default.Lock,
                            error = perfil.errorRepetir,
                            esContrasenia = true
                        )

                        Text(
                            text = "Para guardar, escribe tu contraseña actual",
                            color = Color.Black,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        CampoRecuperar(
                            valor = perfil.contraseniaActual,
                            onCambio = onActualChange,
                            etiqueta = "Contraseña actual",
                            icono = Icons.Default.Lock,
                            error = perfil.errorActual,
                            esContrasenia = true
                        )

                        if (perfil.errorServidor != null) {
                            MensajeError(texto = perfil.errorServidor)
                        }

                        BotonCatalogo("Guardar", onGuardar, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

private fun nombreRol(tipo: String): String {
    return when (tipo) {
        "estudiante" -> "Estudiante"
        "docente" -> "Docente"
        "asistente" -> "Asistente"
        "administrador" -> "Administrador"
        else -> tipo
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun MiPerfilCompactaPreview() {
    Mpaz_real_realTheme {
        MiPerfilContenido(
            usuario = "docente",
            rol = "Docente",
            perfil = PerfilUiState(alias = "Profe Ana", errorActual = "La contraseña actual no es correcta"),
            margen = 16.dp,
            expandida = false,
            onAliasChange = {},
            onActualChange = {},
            onNuevaChange = {},
            onRepetirChange = {},
            onGuardar = {},
            onVolver = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 1000, heightDp = 700)
@Composable
fun MiPerfilExpandidaPreview() {
    Mpaz_real_realTheme {
        MiPerfilContenido(
            usuario = "asistente1",
            rol = "Asistente",
            perfil = PerfilUiState(alias = "Tía Carla"),
            margen = 40.dp,
            expandida = true,
            onAliasChange = {},
            onActualChange = {},
            onNuevaChange = {},
            onRepetirChange = {},
            onGuardar = {},
            onVolver = {}
        )
    }
}