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
import com.example.mpaz_real_real.model.alternativas
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.AlternativaEstudiante
import com.example.mpaz_real_real.ui.components.BarraAvance
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.BotonEstudiante
import com.example.mpaz_real_real.ui.components.DialogoConfirmar
import com.example.mpaz_real_real.ui.components.DialogoSalirActividad
import com.example.mpaz_real_real.ui.components.EncabezadoEstudiante
import com.example.mpaz_real_real.ui.components.MensajeError
import com.example.mpaz_real_real.ui.components.TarjetaEstudiante
import com.example.mpaz_real_real.ui.components.estiloTextoEstudiante
import com.example.mpaz_real_real.ui.utils.colorBoton
import com.example.mpaz_real_real.ui.utils.colorCabecera
import com.example.mpaz_real_real.ui.utils.colorFondo
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.ActividadViewModel

@Composable
fun PreguntaScreen(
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
        val pregunta = estado.preguntas[estado.indicePregunta]
        val esMatematica = actividad.modulo == "Matemática"
        val onSiguiente: () -> Unit = {
            if (viewModel.validarRespuesta()) {
                viewModel.onSiguiente()
            }
        }
        val onEnviar: () -> Unit = {
            if (viewModel.onEnviar()) {
                val destino = if (viewModel.estado.value.quedanIntentos) {
                    Screen.QuedanIntentos.route
                } else {
                    Screen.Retroalimentacion.route
                }
                navController.navigate(destino) {
                    popUpTo(Screen.Pregunta.route) { inclusive = true }
                }
            }
        }

        val tarjetaTexto: @Composable () -> Unit = {
            if (actividad.contenidoTexto.isNotBlank()) {
                TarjetaEstudiante(fondo = colorFondo(actividad.modulo)) {
                    Text(
                        text = actividad.tituloTexto,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(text = actividad.contenidoTexto, style = estiloTextoEstudiante())
                }
            }
        }
        val enunciadoYAlternativas: @Composable () -> Unit = {
            TarjetaEstudiante(fondo = Color.White) {
                Text(
                    text = pregunta.enunciado,
                    style = estiloTextoEstudiante(),
                    fontWeight = FontWeight.Bold
                )
            }
            pregunta.alternativas().forEachIndexed { posicion, texto ->
                AlternativaEstudiante(
                    letra = listOf("A", "B", "C", "D")[posicion],
                    texto = texto,
                    seleccionada = estado.respuestas[estado.indicePregunta] == posicion,
                    colorMarcada = colorBoton(actividad.modulo),
                    onClick = { viewModel.onAlternativaSeleccionada(posicion) }
                )
            }
        }
        val mensajeError: @Composable () -> Unit = {
            estado.errorRespuesta?.let { mensaje ->
                MensajeError(texto = mensaje)
            }
        }
        val boton: @Composable () -> Unit = {
            BotonEstudiante(
                texto = if (estado.esUltimaPregunta) "Enviar" else "Siguiente",
                onClick = onSiguiente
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
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = medidas.margen, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BarraAvance(
                        actual = estado.indicePregunta + 1,
                        total = estado.preguntas.size,
                        etiqueta = if (esMatematica) "Ejercicio" else "Pregunta",
                        color = colorCabecera(actividad.modulo)
                    )
                    if (medidas.expandida && actividad.contenidoTexto.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(medidas.separacion)) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) { tarjetaTexto() }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) { enunciadoYAlternativas() }
                        }
                    } else {
                        tarjetaTexto()
                        enunciadoYAlternativas()
                    }
                    if (medidas.alturaCompacta) {
                        mensajeError()
                        boton()
                    }
                }
                if (!medidas.alturaCompacta) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = medidas.margen, vertical = 12.dp)
                    ) {
                        mensajeError()
                        boton()
                    }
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
        if (estado.mostrarConfirmacion) {
            DialogoConfirmar(
                titulo = "¿Enviar tus respuestas?",
                mensaje = "${estado.respondidas} de ${estado.preguntas.size} respondidas.\n" +
                        "${estado.preguntas.size - estado.respondidas} sin responder.",
                textoConfirmar = "Enviar",
                textoCancelar = "Cambiar",
                onConfirmar = onEnviar,
                onCancelar = viewModel::onCambiarRespuestas,
                fondo = colorFondo(actividad.modulo)
            )
        }
    }
}