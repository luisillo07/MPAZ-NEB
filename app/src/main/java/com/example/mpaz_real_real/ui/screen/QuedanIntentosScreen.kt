package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BotonEstudiante
import com.example.mpaz_real_real.ui.components.DatoEstudiante
import com.example.mpaz_real_real.ui.components.EncabezadoEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaResultadoEstudiante
import com.example.mpaz_real_real.ui.components.TiraPreguntasEstudiante
import com.example.mpaz_real_real.ui.components.estiloTextoEstudiante
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.GrisClaroResumen
import com.example.mpaz_real_real.ui.theme.RojoAviso
import com.example.mpaz_real_real.ui.theme.RosadoError
import com.example.mpaz_real_real.ui.theme.TextoNoDisponible
import com.example.mpaz_real_real.ui.theme.VerdeEstado
import com.example.mpaz_real_real.ui.theme.VerdeFondo
import com.example.mpaz_real_real.ui.utils.colorCabecera
import com.example.mpaz_real_real.ui.utils.colorFondo
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.ActividadViewModel

@Composable
fun QuedanIntentosScreen(
    navController: NavController,
    viewModel: ActividadViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val actividad = estado.actividad
    val medidas = obtenerMedidasAsistente()

    if (actividad == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator()
        }
    } else {
        val restantes = (actividad.intentosPermitidos ?: 0) - estado.intentosUsados
        val porPregunta = estado.preguntas.mapIndexed { posicion, pregunta ->
            estado.respuestas.getOrNull(posicion)?.let { elegida -> elegida == pregunta.correcta }
        }
        val aciertos = porPregunta.count { it == true }
        val errores = porPregunta.count { it == false }
        val sinResponder = porPregunta.count { it == null }
        val unidad = if (actividad.modulo == "Matemática") "ejercicio" else "pregunta"
        val onReintentar: () -> Unit = {
            viewModel.onReintentar()
            navController.navigate(Screen.Pregunta.route) {
                popUpTo(Screen.Instrucciones.route)
            }
        }
        val onSiguiente: () -> Unit = {
            viewModel.buscarPokemon()
            navController.navigate(Screen.Retroalimentacion.route) {
                popUpTo(Screen.Instrucciones.route)
            }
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
                    color = colorCabecera(actividad.modulo)
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = medidas.margen, vertical = if (medidas.alturaCompacta) 6.dp else 12.dp),
                        verticalArrangement = Arrangement.spacedBy(if (medidas.alturaCompacta) 8.dp else 12.dp)
                    ) {
                        TarjetaResultadoEstudiante(
                            aciertos = aciertos,
                            total = porPregunta.size,
                            restantes = restantes,
                            fondo = colorFondo(actividad.modulo),
                            enFila = medidas.expandida
                        )
                        TiraPreguntasEstudiante(
                            resultados = porPregunta,
                            unidad = unidad,
                            compacta = medidas.alturaCompacta
                        )
                        if (!medidas.alturaCompacta) {
                            Row(horizontalArrangement = Arrangement.spacedBy(medidas.separacion)) {
                                DatoEstudiante(
                                    valor = "$aciertos",
                                    titulo = "aciertos",
                                    fondo = VerdeFondo,
                                    colorValor = VerdeEstado,
                                    modifier = Modifier.weight(1f)
                                )
                                DatoEstudiante(
                                    valor = "$errores",
                                    titulo = "errores",
                                    fondo = RosadoError,
                                    colorValor = RojoAviso,
                                    modifier = Modifier.weight(1f)
                                )
                                DatoEstudiante(
                                    valor = "$sinResponder",
                                    titulo = "sin responder",
                                    fondo = GrisClaroResumen,
                                    colorValor = TextoNoDisponible,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (!medidas.alturaCompacta) {
                            TarjetaEstudiante(fondo = Beige) {
                                Text(
                                    text = "Puedes volver a intentarlo para mejorar, o ver tus respuestas para aprender de cada una.",
                                    style = estiloTextoEstudiante(),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.padding(horizontal = medidas.margen, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BotonEstudiante(
                        texto = "Reintentar",
                        onClick = onReintentar,
                        modifier = Modifier.weight(1f)
                    )
                    BotonEstudiante(
                        texto = "Ver mis respuestas",
                        onClick = onSiguiente,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
