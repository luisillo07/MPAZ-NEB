package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.DialogoConfirmar
import com.example.mpaz_real_real.ui.components.EncabezadoAsistente
import com.example.mpaz_real_real.ui.components.TarjetaActividadEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaCodigoTemporal
import com.example.mpaz_real_real.ui.components.TarjetaEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaVacia
import com.example.mpaz_real_real.ui.components.estiloTextoEstudiante
import com.example.mpaz_real_real.ui.utils.colorFondo
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.ActividadViewModel
import com.example.mpaz_real_real.viewmodel.LoginViewModel
import androidx.compose.runtime.LaunchedEffect

@Composable
fun MisActividadesScreen(
    navController: NavController,
    viewModel: ActividadViewModel,
    loginViewModel: LoginViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val actividades by viewModel.actividades.collectAsState()
    val resultados by viewModel.resultados.collectAsState()
    val sesion by loginViewModel.state.collectAsState()
    val medidas = obtenerMedidasAsistente()
    val entradaActual by navController.currentBackStackEntryAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarEstudiante(sesion.usuarioSesion)
    }

    val onEntrar: (String) -> Unit = { codigoActividad ->
        viewModel.cargarActividad(codigoActividad)
        navController.navigate(Screen.Instrucciones.route)
    }
    val onSalir: () -> Unit = {
        if (entradaActual?.destination?.route == Screen.MisActividades.route) {
            navController.popBackStack()
        }
    }

    val porHacer = actividades.count { actividad ->
        resultados.count { it.codigoActividad == actividad.codigo } < (actividad.intentosPermitidos ?: 0)
    }

    val saludo: @Composable () -> Unit = {
        TarjetaEstudiante(fondo = Color.White) {
            Text(
                text = "¡Hola, ${estado.nombreEstudiante}!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = when (porHacer) {
                    0 -> "No tienes actividades por hacer."
                    1 -> "Tienes 1 actividad por hacer."
                    else -> "Tienes $porHacer actividades por hacer."
                },
                style = estiloTextoEstudiante()
            )
        }
    }
    val tarjetaCodigo: @Composable () -> Unit = {
        TarjetaCodigoTemporal(
            codigo = estado.codigoTemporal,
            error = estado.errorCodigo,
            onCodigoChange = viewModel::onCodigoChange,
            onEntrar = { viewModel.onValidarCodigo(sesion.usuarioSesion) },
            enFila = !medidas.expandida
        )
    }
    val itemsActividades: LazyListScope.() -> Unit = {
        item {
            Text(
                text = "Tus actividades",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        if (actividades.isEmpty()) {
            item {
                TarjetaVacia(
                    titulo = "No hay actividades por ahora",
                    mensaje = "Cuando tu profesor o profesora active una, aparecerá aquí."
                )
            }
        }
        items(items = actividades, key = { actividad -> actividad.codigo }) { actividad ->
            TarjetaActividadEstudiante(
                actividad = actividad,
                intentosUsados = resultados.count { it.codigoActividad == actividad.codigo },
                botonAncho = medidas.expandida,
                onEntrar = { onEntrar(actividad.codigo) }
            )
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            EncabezadoAsistente(
                titulo = "Mis actividades",
                etiqueta = "ESTUDIANTE · 2.º BÁSICO",
                derecha = { BotonCatalogo("Salir sesión", onSalir) }
            )
            if (medidas.expandida) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = medidas.margen, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(medidas.separacion)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        saludo()
                        tarjetaCodigo()
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1.4f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = itemsActividades
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = medidas.margen),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { saludo() }
                    item { tarjetaCodigo() }
                    itemsActividades()
                }
            }
        }
    }

    val actividadElegida = estado.actividadConfirmada
    if (actividadElegida != null) {
        DialogoConfirmar(
            titulo = "¿Entrar a la actividad?",
            mensaje = "Entrarás a «${actividadElegida.nombre}».",
            textoConfirmar = "Entrar",
            textoCancelar = "Cancelar",
            onConfirmar = { onEntrar(actividadElegida.codigo) },
            onCancelar = viewModel::onCancelarCodigo,
            etiqueta = "Código temporal",
            fondo = colorFondo(actividadElegida.modulo)
        )
    }
}