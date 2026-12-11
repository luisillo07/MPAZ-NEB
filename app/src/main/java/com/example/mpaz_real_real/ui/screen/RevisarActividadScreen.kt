package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.model.Pregunta
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.DialogoAlerta
import com.example.mpaz_real_real.ui.components.DialogoDesactivar
import com.example.mpaz_real_real.ui.components.DialogoEnviando
import com.example.mpaz_real_real.ui.components.DialogoError
import com.example.mpaz_real_real.ui.components.EncabezadoAsistente
import com.example.mpaz_real_real.ui.components.TablaActividad
import com.example.mpaz_real_real.ui.components.TablaActividadPlegable
import com.example.mpaz_real_real.ui.components.TarjetaPreguntaDocente
import com.example.mpaz_real_real.ui.components.TarjetaTextoLectura
import com.example.mpaz_real_real.ui.components.TarjetaVacia
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.CatalogoViewModel

@Composable
fun RevisarActividadScreen(
    navController: NavController,
    viewModel: CatalogoViewModel
) {
    val estado by viewModel.state.collectAsState()
    val actividad = estado.actividadRevisada
    val preguntas = estado.preguntasRevisadas

    val medidas = obtenerMedidasAsistente()

    var confirmarDesactivar by rememberSaveable { mutableStateOf(false) }

    if (actividad != null) {
        val esMatematica = actividad.modulo == "Matemática"

        val cambiarEstado = {
            if (actividad.estado == "disponible") {
                confirmarDesactivar = true
            } else {
                viewModel.onCambiarEstado(actividad.codigo)
            }
        }

        val datos: @Composable () -> Unit = {
            TituloDeSeccion("Datos de la actividad")
            if (medidas.expandida) {
                TablaActividad(actividad, onCambiarEstado = cambiarEstado)
            } else {
                TablaActividadPlegable(actividad, onCambiarEstado = cambiarEstado)
            }
            if (!esMatematica) {
                TituloDeSeccion("Texto de la lectura")
                TarjetaTextoLectura(actividad)
            }
        }
        val listaDePreguntas: @Composable () -> Unit = {
            TituloDeSeccion(
                (if (esMatematica) "Ejercicios" else "Preguntas") + " (${preguntas.size})"
            )
            PreguntasRevisadas(actividad, preguntas, esMatematica)
        }

        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EncabezadoAsistente(
                    titulo = actividad.nombre,
                    etiqueta = "ADMINISTRACIÓN PEDAGÓGICA",
                    derecha = { BotonCatalogo("Volver", { navController.popBackStack() }) }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = medidas.margen, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (medidas.expandida) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(medidas.separacion)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) { datos() }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) { listaDePreguntas() }
                        }
                    } else {
                        datos()
                        listaDePreguntas()
                    }
                }

                BotonCatalogo(
                    texto = "Editar actividad",
                    onClick = {
                        viewModel.onEditarClick(actividad)
                        navController.navigate(Screen.Formulario.route) {
                            popUpTo(Screen.Revisar.route) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = medidas.margen, vertical = 12.dp)
                        .height(48.dp)
                )
            }
        }

        if (confirmarDesactivar) {
            DialogoDesactivar(
                nombre = actividad.nombre,
                onConfirmar = {
                    confirmarDesactivar = false
                    viewModel.onCambiarEstado(actividad.codigo)
                },
                onCancelar = { confirmarDesactivar = false }
            )
        }
        val mensajeError = estado.mensajeError
        if (mensajeError != null) {
            DialogoError("No se pudo activar", mensajeError, viewModel::onCerrarMensaje)
        }
        val mensajeAlerta = estado.mensajeAlerta
        if (mensajeAlerta != null && !estado.enviando) {
            DialogoAlerta("No llegó al servidor", mensajeAlerta, viewModel::onCerrarAlerta)
        }
        if (estado.enviando) {
            DialogoEnviando("Enviando al servidor…")
        }
    }
}

@Composable
private fun PreguntasRevisadas(
    actividad: Actividad,
    preguntas: List<Pregunta>,
    esMatematica: Boolean
) {
    if (preguntas.isEmpty()) {
        TarjetaVacia(
            titulo = "Sin preguntas",
            mensaje = "Esta actividad aún no tiene preguntas."
        )
    } else {
        for (i in 0..preguntas.size - 1) {
            TarjetaPreguntaDocente(
                titulo = if (esMatematica) "Ejercicio ${i + 1}" else "Pregunta ${i + 1}",
                pregunta = preguntas[i]
            )
        }
    }
}

@Composable
private fun TituloDeSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}