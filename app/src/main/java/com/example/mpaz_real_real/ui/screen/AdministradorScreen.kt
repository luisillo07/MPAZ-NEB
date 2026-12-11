package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.example.mpaz_real_real.data.model.SolicitudResponse
import com.example.mpaz_real_real.model.AdministradorUiState
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.TarjetaVacia
import com.example.mpaz_real_real.ui.components.fondoTarjetaResumen
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.Mpaz_real_realTheme
import com.example.mpaz_real_real.ui.utils.colorFondoEstado
import com.example.mpaz_real_real.ui.utils.colorTextoEstado
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.DialogoAviso
import com.example.mpaz_real_real.ui.components.DialogoConfirmar
import com.example.mpaz_real_real.ui.components.DialogoError
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.LoginViewModel
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun AdministradorScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val estadoLogin by viewModel.state.collectAsState()
    val estado = estadoLogin.administrador
    val entradaActual by navController.currentBackStackEntryAsState()
    val medidas = obtenerMedidasAsistente()

    var porConfirmar by remember { mutableStateOf<Pair<SolicitudResponse, Boolean>?>(null) }
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    var ultimaFueAceptar by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.cargarSolicitudes()
    }

    AdministradorContenido(
        estado = estado,
        expandida = medidas.expandida,
        onAceptar = { porConfirmar = Pair(it, true) },
        onRechazar = { porConfirmar = Pair(it, false) },
        onActualizar = viewModel::cargarSolicitudes,
        onSalir = { confirmarSalida = true }
    )

    val pendiente = porConfirmar
    if (pendiente != null) {
        val (solicitud, aceptar) = pendiente
        DialogoConfirmar(
            titulo = if (aceptar) "¿Aceptar el cambio?" else "¿Rechazar el cambio?",
            mensaje = if (aceptar) {
                "La contraseña de ${solicitud.usuario} pasará a ser «${solicitud.contraseniaSolicitada}»."
            } else {
                "${solicitud.usuario} seguirá entrando con su contraseña actual."
            },
            textoConfirmar = if (aceptar) "Aceptar" else "Rechazar",
            textoCancelar = "Cancelar",
            onConfirmar = {
                porConfirmar = null
                ultimaFueAceptar = aceptar
                if (aceptar) viewModel.aceptarSolicitud(solicitud) else viewModel.rechazarSolicitud(solicitud)
            },
            onCancelar = { porConfirmar = null }
        )
    }

    val mensajeExito = estado.mensajeExito
    val mensajeError = estado.mensajeError
    if (mensajeExito != null) {
        DialogoAviso(
            titulo = if (ultimaFueAceptar) "Solicitud aceptada" else "Solicitud rechazada",
            mensaje = mensajeExito,
            fondo = colorFondoEstado("finalizada"),
            onCerrar = viewModel::cerrarMensajeAdministrador,
            etiqueta = "Listo",
            colorEtiqueta = colorTextoEstado("finalizada")
        )
    } else if (mensajeError != null) {
        DialogoError("No se pudo completar", mensajeError, viewModel::cerrarMensajeAdministrador)
    }

    if (confirmarSalida) {
        DialogoConfirmar(
            titulo = "¿Salir de la sesión?",
            mensaje = "Volverás a la pantalla de inicio de sesión.",
            textoConfirmar = "Salir",
            textoCancelar = "Cancelar",
            onConfirmar = {
                confirmarSalida = false
                if (entradaActual?.destination?.route == Screen.Administrador.route) {
                    navController.popBackStack()
                }
            },
            onCancelar = { confirmarSalida = false }
        )
    }
}

@Composable
fun AdministradorContenido(
    estado: AdministradorUiState,
    expandida: Boolean,
    onAceptar: (SolicitudResponse) -> Unit,
    onRechazar: (SolicitudResponse) -> Unit,
    onActualizar: () -> Unit,
    onSalir: () -> Unit
) {
    val margen = if (expandida) 40.dp else 16.dp
    val total = estado.solicitudes.size

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            EncabezadoAdministrador(
                titulo = if (expandida) "Cambios de contraseña" else "Contraseñas",
                margen = margen,
                onSalir = onSalir
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = margen),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Solicitudes pendientes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = Beige,
                            shape = CircleShape,
                            modifier = Modifier.border(width = 1.dp, color = Color.Black, shape = CircleShape)
                        ) {
                            Text(
                                text = if (total == 1) "1 solicitud" else "$total solicitudes",
                                color = Color.Black,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (estado.cargando && estado.solicitudes.isEmpty()) {
                    item { Text(text = "Cargando…", style = MaterialTheme.typography.bodyMedium) }
                } else if (estado.solicitudes.isEmpty()) {
                    item {
                        TarjetaVacia(
                            titulo = "No hay solicitudes",
                            mensaje = "Cuando alguien use «¿Olvidaste tu contraseña?» aparecerá aquí."
                        )
                    }
                } else if (expandida) {
                    item {
                        TablaSolicitudes(
                            solicitudes = estado.solicitudes,
                            onAceptar = onAceptar,
                            onRechazar = onRechazar
                        )
                    }
                } else {
                    items(estado.solicitudes) { solicitud ->
                        TarjetaSolicitud(
                            solicitud = solicitud,
                            onAceptar = { onAceptar(solicitud) },
                            onRechazar = { onRechazar(solicitud) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(4.dp)) }
            }

            BotonCatalogo(
                texto = "Actualizar",
                onClick = onActualizar,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = margen, vertical = 12.dp)
                    .height(48.dp)
            )
        }
    }
}

@Composable
private fun EncabezadoAdministrador(
    titulo: String,
    margen: Dp,
    onSalir: () -> Unit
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
                    text = "ADMINISTRADOR",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            BotonCatalogo(texto = "Cerrar sesión", onClick = onSalir)
        }
    }
}

@Composable
private fun TablaSolicitudes(
    solicitudes: List<SolicitudResponse>,
    onAceptar: (SolicitudResponse) -> Unit,
    onRechazar: (SolicitudResponse) -> Unit
) {
    val forma = MaterialTheme.shapes.medium

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                TextoColumna("Usuario", Modifier.weight(1f), negrita = true)
                TextoColumna("Contraseña actual", Modifier.weight(1f), negrita = true)
                TextoColumna("Contraseña solicitada", Modifier.weight(1f), negrita = true)
                TextoColumna("Acciones", Modifier.weight(1.4f), negrita = true)
            }
            solicitudes.forEach { solicitud ->
                LineaNegra()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextoColumna(solicitud.usuario, Modifier.weight(1f), negrita = true)
                    TextoColumna(solicitud.contraseniaActual, Modifier.weight(1f), clave = true)
                    TextoColumna(solicitud.contraseniaSolicitada, Modifier.weight(1f), clave = true, negrita = true)
                    Row(
                        modifier = Modifier.weight(1.4f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BotonAceptar { onAceptar(solicitud) }
                        BotonRechazar { onRechazar(solicitud) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaSolicitud(
    solicitud: SolicitudResponse,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit
) {
    val forma = MaterialTheme.shapes.medium

    Surface(
        color = fondoTarjetaResumen(),
        shape = forma,
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = Color.Black, shape = forma)
    ) {
        Column {
            FilaDato("Usuario", solicitud.usuario, clave = false)
            LineaNegra()
            FilaDato("Contraseña actual", solicitud.contraseniaActual, clave = true)
            LineaNegra()
            FilaDato("Contraseña solicitada", solicitud.contraseniaSolicitada, clave = true)
            LineaNegra()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonAceptar(Modifier.weight(1f), onAceptar)
                BotonRechazar(Modifier.weight(1f), onRechazar)
            }
        }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String, clave: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = if (clave) FontFamily.Monospace else null
        )
    }
}

@Composable
private fun TextoColumna(
    texto: String,
    modifier: Modifier,
    negrita: Boolean = false,
    clave: Boolean = false
) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (negrita) FontWeight.Bold else null,
        fontFamily = if (clave) FontFamily.Monospace else null,
        modifier = modifier
    )
}

@Composable
private fun BotonAceptar(modifier: Modifier = Modifier, onClick: () -> Unit) {
    BotonAccion("Aceptar", Icons.Default.Check, "finalizada", modifier, onClick)
}

@Composable
private fun BotonRechazar(modifier: Modifier = Modifier, onClick: () -> Unit) {
    BotonAccion("Rechazar", Icons.Default.Close, "pendiente", modifier, onClick)
}

@Composable
private fun BotonAccion(
    texto: String,
    icono: ImageVector,
    estado: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = colorFondoEstado(estado),
            contentColor = colorTextoEstado(estado)
        ),
        border = BorderStroke(1.dp, Color.Black),
        modifier = modifier
    ) {
        Icon(imageVector = icono, contentDescription = null)
        Text(text = texto, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun LineaNegra() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.Black)
    )
}

private val solicitudesDePrueba = listOf(
    SolicitudResponse(1, "docente", "1234", "Docente.2026", "pendiente", ""),
    SolicitudResponse(2, "asistente1", "1234.1", "Aula.25", "pendiente", ""),
    SolicitudResponse(3, "estudiante3", "1234.3", "Sol.33", "pendiente", "")
)

@Preview(showBackground = true, widthDp = 1000, heightDp = 700)
@Composable
fun AdministradorExpandidaPreview() {
    Mpaz_real_realTheme {
        AdministradorContenido(
            estado = AdministradorUiState(solicitudes = solicitudesDePrueba),
            expandida = true,
            onAceptar = {},
            onRechazar = {},
            onActualizar = {},
            onSalir = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun AdministradorCompactaPreview() {
    Mpaz_real_realTheme {
        AdministradorContenido(
            estado = AdministradorUiState(solicitudes = solicitudesDePrueba),
            expandida = false,
            onAceptar = {},
            onRechazar = {},
            onActualizar = {},
            onSalir = {}
        )
    }
}