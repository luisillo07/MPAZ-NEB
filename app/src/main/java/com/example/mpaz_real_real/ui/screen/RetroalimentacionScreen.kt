package com.example.mpaz_real_real.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_real_real.model.alternativas
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BarraAvance
import com.example.mpaz_real_real.ui.components.BotonEstudiante
import com.example.mpaz_real_real.ui.components.EncabezadoEstudiante
import com.example.mpaz_real_real.ui.components.EtiquetaResultadoEstudiante
import com.example.mpaz_real_real.ui.components.FilaRespuestaEstudiante
import com.example.mpaz_real_real.ui.components.PantallazoPregunta
import com.example.mpaz_real_real.ui.components.PildoraEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaEstudiante
import com.example.mpaz_real_real.ui.components.TarjetaNuevoPokemon
import com.example.mpaz_real_real.ui.components.TarjetaSeccion
import com.example.mpaz_real_real.ui.components.estiloTextoEstudiante
import com.example.mpaz_real_real.ui.utils.colorCabecera
import com.example.mpaz_real_real.ui.utils.colorFondo
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.ActividadViewModel
import com.example.mpaz_real_real.ui.components.MensajeError

@Composable
fun RetroalimentacionScreen(
    navController: NavController,
    viewModel: ActividadViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val actividad = estado.actividad
    val medidas = obtenerMedidasAsistente()

    val lanzadorGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> viewModel.onPantallazoSeleccionado(uri) }
    val lanzadorArchivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri -> viewModel.guardarResumen(uri) }

    if (actividad == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator()
        }
    } else {
        val pregunta = estado.preguntas[estado.indiceRetroalimentacion]
        val respuesta = estado.respuestas.getOrNull(estado.indiceRetroalimentacion)
        val acierto = estado.esCorrecta(estado.indiceRetroalimentacion)
        val onVolver: () -> Unit = {
            navController.navigate(Screen.MisActividades.route) {
                popUpTo(Screen.MisActividades.route) { inclusive = true }
            }
        }

        val unidad = if (actividad.modulo == "Matemática") "Ejercicio" else "Pregunta"
        val delUnidad = if (actividad.modulo == "Matemática") "del ejercicio" else "de la pregunta"

        val alternativas = pregunta.alternativas()
        val textoAlternativa: (Int) -> String = { posicion ->
            "${listOf("A", "B", "C").getOrElse(posicion) { "" }}) ${alternativas.getOrElse(posicion) { "" }}"
        }

        val tarjetaPregunta: @Composable () -> Unit = {
            TarjetaEstudiante(fondo = colorFondo(actividad.modulo)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PildoraEstudiante(texto = "$unidad ${estado.indiceRetroalimentacion + 1}")
                    if (respuesta == null) {
                        PildoraEstudiante(texto = "Sin responder")
                    } else {
                        EtiquetaResultadoEstudiante(correcta = acierto)
                    }
                }
                Text(
                    text = pregunta.enunciado,
                    style = estiloTextoEstudiante(),
                    fontWeight = FontWeight.Bold
                )
                if (respuesta != null) {
                    FilaRespuestaEstudiante(
                        etiqueta = "Tu respuesta",
                        respuesta = textoAlternativa(respuesta),
                        acierto = acierto
                    )
                }
                if (!acierto && pregunta.correcta in alternativas.indices) {
                    FilaRespuestaEstudiante(
                        etiqueta = "Respuesta correcta",
                        respuesta = textoAlternativa(pregunta.correcta),
                        acierto = true
                    )
                }
                Text(text = estado.mensajeRetroalimentacion, style = estiloTextoEstudiante())
                if (pregunta.procedimiento.isNotBlank()) {
                    Text(
                        text = "Procedimiento: ${pregunta.procedimiento}",
                        style = estiloTextoEstudiante(),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        val cierre: @Composable () -> Unit = {
            TarjetaNuevoPokemon(
                mensaje = estado.mensajePokemon,
                imagen = estado.imagenPokemon
            )
            TarjetaSeccion(titulo = "Pantallazo $delUnidad") {
                if (estado.pantallazoPregunta == null) {
                    Text(
                        text = "Adjunta un pantallazo $delUnidad que más te costó.",
                        style = estiloTextoEstudiante()
                    )
                    BotonEstudiante(
                        texto = "Adjuntar pantallazo",
                        onClick = { lanzadorGaleria.launch("image/*") }
                    )
                }
                AnimatedVisibility(visible = estado.pantallazoPregunta != null) {
                    Text(
                        text = "¡Ya subiste la imagen!",
                        style = estiloTextoEstudiante(),
                        fontWeight = FontWeight.Bold
                    )
                }
                PantallazoPregunta(uri = estado.pantallazoPregunta)
            }
            TarjetaSeccion(titulo = "Resumen del intento") {
                AnimatedVisibility(visible = estado.resumenGuardado) {
                    Text(
                        text = "¡Ya guardaste el resumen!",
                        style = estiloTextoEstudiante(),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (!estado.resumenGuardado) {
                    BotonEstudiante(
                        texto = "Guardar resumen del intento",
                        onClick = { lanzadorArchivo.launch("resumen_${actividad.codigo}.txt") }
                    )
                }
                estado.errorResumen?.let { mensaje ->
                    MensajeError(texto = mensaje)
                }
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
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = medidas.margen, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BarraAvance(
                        actual = estado.indiceRetroalimentacion + 1,
                        total = estado.preguntas.size,
                        etiqueta = "Retroalimentación",
                        color = colorCabecera(actividad.modulo)
                    )
                    estado.errorEnvio?.let { mensaje ->
                        MensajeError(texto = mensaje)
                    }
                    if (estado.esUltimaRetroalimentacion && medidas.expandida) {
                        Row(horizontalArrangement = Arrangement.spacedBy(medidas.separacion)) {
                            Column(modifier = Modifier.weight(1f)) { tarjetaPregunta() }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) { cierre() }
                        }
                    } else {
                        tarjetaPregunta()
                        if (estado.esUltimaRetroalimentacion) {
                            cierre()
                        }
                    }
                }
                BotonEstudiante(
                    texto = if (estado.esUltimaRetroalimentacion) "Volver a mis actividades" else "Siguiente",
                    onClick = if (estado.esUltimaRetroalimentacion) onVolver else viewModel::onSiguienteRetroalimentacion,
                    modifier = Modifier.padding(horizontal = medidas.margen, vertical = 12.dp)
                )
            }
        }
    }
}