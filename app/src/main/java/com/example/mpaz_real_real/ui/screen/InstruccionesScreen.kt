package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.BotonEstudiante
import com.example.mpaz_real_real.ui.components.DatoEstudiante
import com.example.mpaz_real_real.ui.components.DialogoSalirActividad
import com.example.mpaz_real_real.ui.components.EncabezadoEstudiante
import com.example.mpaz_real_real.ui.components.IlustracionMateria
import com.example.mpaz_real_real.ui.components.PasoEstudiante
import com.example.mpaz_real_real.ui.components.PildoraEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaEstudiante
import com.example.mpaz_real_real.ui.components.estiloTextoEstudiante
import com.example.mpaz_real_real.ui.utils.colorCabecera
import com.example.mpaz_real_real.ui.utils.colorFondo
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.ActividadViewModel

@Composable
fun InstruccionesScreen(
    navController: NavController,
    viewModel: ActividadViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val actividad = estado.actividad
    val medidas = obtenerMedidasAsistente()
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }

    if (actividad == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator()
        }
    } else {
        val onComenzar: () -> Unit = {
            if (estado.intentosUsados > 0) viewModel.onReintentar()
            navController.navigate(Screen.Pregunta.route)
        }
        val esMatematica = actividad.modulo == "Matemática"
        val pasos = if (esMatematica) {
            listOf("Lee cada ejercicio", "Marca tu respuesta", "Envía y mira cómo te fue")
        } else {
            listOf("Lee el texto con calma", "Elige una respuesta", "Envía y mira cómo te fue")
        }
        val tarjetaInstrucciones: @Composable () -> Unit = {
            TarjetaEstudiante(fondo = colorFondo(actividad.modulo)) {
                PildoraEstudiante(texto = "Instrucciones")
                Text(text = actividad.instrucciones, style = estiloTextoEstudiante())
            }
        }
        val datos: @Composable (Modifier) -> Unit = { modificador ->
            DatoEstudiante(
                valor = "${estado.preguntas.size}",
                titulo = if (esMatematica) "ejercicios" else "preguntas",
                modifier = modificador
            )
            DatoEstudiante(
                valor = "${estado.intentosUsados} de ${actividad.intentosPermitidos ?: 0}",
                titulo = "intentos usados",
                modifier = modificador
            )
            DatoEstudiante(
                valor = "${((actividad.intentosPermitidos ?: 0) - estado.intentosUsados).coerceAtLeast(0)}",
                titulo = "te quedan",
                modifier = modificador
            )
        }

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EncabezadoEstudiante(
                    titulo = actividad.nombre,
                    etiqueta = "${actividad.modulo.uppercase()} · ${actividad.curso.uppercase()}",
                    color = colorCabecera(actividad.modulo),
                    derecha = { BotonCatalogo(texto = "Salir", onClick = { confirmarSalida = true }) }
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = medidas.margen, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (medidas.expandida) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(medidas.separacion)
                            ) {
                                IlustracionMateria(modulo = actividad.modulo, tamano = 96.dp)
                                Column(modifier = Modifier.weight(1f)) { tarjetaInstrucciones() }
                            }
                            if (!medidas.alturaCompacta) {
                                Row(horizontalArrangement = Arrangement.spacedBy(medidas.separacion)) {
                                    pasos.forEachIndexed { posicion, paso ->
                                        TarjetaEstudiante(
                                            fondo = Color.White,
                                            centrado = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(84.dp)
                                        ) {
                                            PasoEstudiante(
                                                numero = "${posicion + 1}",
                                                texto = paso,
                                                maxLineas = 2
                                            )
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(medidas.separacion)) {
                                datos(Modifier.weight(1f))
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IlustracionMateria(modulo = actividad.modulo, tamano = 120.dp)
                                Text(
                                    text = "¿Todo listo para empezar?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                            tarjetaInstrucciones()
                            TarjetaEstudiante(fondo = Color.White) {
                                pasos.forEachIndexed { posicion, paso ->
                                    PasoEstudiante(numero = "${posicion + 1}", texto = paso)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(medidas.separacion)) {
                                datos(Modifier.weight(1f))
                            }
                        }
                        if (!estado.quedanIntentos) {
                            TarjetaEstudiante(fondo = colorFondo(actividad.modulo)) {
                                Text(
                                    text = "Ya usaste todos los intentos de esta actividad.",
                                    style = estiloTextoEstudiante(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                if (estado.quedanIntentos) {
                    BotonEstudiante(
                        texto = "Comenzar",
                        onClick = onComenzar,
                        modifier = Modifier.padding(horizontal = medidas.margen, vertical = 12.dp)
                    )
                }
            }
        }
        if (confirmarSalida) {
            DialogoSalirActividad(
                fondo = colorFondo(actividad.modulo),
                onConfirmar = {
                    confirmarSalida = false
                    navController.navigate(Screen.MisActividades.route) {
                        popUpTo(Screen.MisActividades.route) { inclusive = true }
                    }
                },
                onCancelar = { confirmarSalida = false }
            )
        }
    }
}