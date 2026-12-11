package com.example.mpaz_real_real.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.CampoFormulario
import com.example.mpaz_real_real.ui.components.DialogoConfirmar
import com.example.mpaz_real_real.ui.components.DialogoError
import com.example.mpaz_real_real.ui.components.EncabezadoAsistente
import com.example.mpaz_real_real.ui.components.FilaAlternativa
import com.example.mpaz_real_real.ui.components.MensajeError
import com.example.mpaz_real_real.ui.components.TarjetaAvisoBorrador
import com.example.mpaz_real_real.ui.components.TarjetaFiltro
import com.example.mpaz_real_real.ui.components.TarjetaPreguntaDocente
import com.example.mpaz_real_real.ui.components.TarjetaSeccion
import com.example.mpaz_real_real.ui.theme.RojoAviso
import com.example.mpaz_real_real.ui.theme.RosaFondo
import com.example.mpaz_real_real.ui.utils.datosFaltantesDelFormulario
import com.example.mpaz_real_real.ui.utils.estadoFinalDelFormulario
import com.example.mpaz_real_real.ui.utils.estadoSinElegir
import com.example.mpaz_real_real.ui.utils.firmaDelFormulario
import com.example.mpaz_real_real.ui.utils.siguienteIdentificador
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.CatalogoViewModel
import com.example.mpaz_real_real.viewmodel.LoginViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import com.example.mpaz_real_real.ui.theme.VerdeEstado

@Composable
fun FormularioActividadScreen(
    navController: NavController,
    viewModel: CatalogoViewModel,
    loginViewModel: LoginViewModel
) {
    val estado by viewModel.state.collectAsState()
    val estadoLogin by loginViewModel.state.collectAsState()
    val mensajeError = estado.mensajeError
    val formulario = estado.formulario
    val errorPregunta = formulario.errores.nuevaPregunta

    val medidas = obtenerMedidasAsistente()

    val faltantes = datosFaltantesDelFormulario(formulario)

    val scrollState = rememberScrollState()
    var intentosFallidos by remember { mutableStateOf(0) }
    var preguntaPorQuitar by rememberSaveable { mutableStateOf(-1) }

    var confirmarDescartar by rememberSaveable { mutableStateOf(false) }
    val firmaInicial = rememberSaveable { firmaDelFormulario(formulario) }
    val hayCambios = firmaDelFormulario(formulario) != firmaInicial
    val salir = {
        if (hayCambios) {
            confirmarDescartar = true
        } else {
            navController.popBackStack()
        }
    }

    BackHandler { salir() }

    val codigosExistentes = estado.actividades.map { it.codigo }
    LaunchedEffect(formulario.esNuevo, formulario.modulo, codigosExistentes.size) {
        if (formulario.esNuevo) {
            val nuevo = siguienteIdentificador(formulario.modulo, codigosExistentes)
            if (nuevo != viewModel.state.value.formulario.codigo) {
                viewModel.onFormCodigoChange(nuevo)
            }
        }
    }

    val sinModulo = formulario.esNuevo && formulario.modulo.isBlank()
    val errorModulo = if (sinModulo && formulario.errores.codigo != null) {
        "Elige un módulo."
    } else {
        formulario.errores.modulo
    }
    val errorIdentificador = if (sinModulo) null else formulario.errores.codigo

    val errores = formulario.errores
    val camposConError = mutableListOf<String>()
    if (errores.codigo != null) camposConError.add(if (sinModulo) "el módulo" else "el identificador")
    if (errores.modulo != null) camposConError.add("el módulo")
    if (errores.cantidadPreguntas != null) camposConError.add("la cantidad de preguntas")
    if (errores.intentosPermitidos != null) camposConError.add("los intentos permitidos")

    LaunchedEffect(intentosFallidos) {
        if (intentosFallidos > 0) {
            val erroresActuales = viewModel.state.value.formulario.errores
            if (erroresActuales.codigo != null || erroresActuales.modulo != null) {
                scrollState.animateScrollTo(0)
            }
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            EncabezadoAsistente(
                titulo = if (formulario.esNuevo) "Creando actividad" else "Editando actividad",
                etiqueta = "ADMINISTRACIÓN PEDAGÓGICA"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = medidas.margen, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaSeccion("Datos generales") {
                    EnFila(
                        expandida = medidas.expandida,
                        primero = { modificador ->
                            if (formulario.esNuevo) {
                                TarjetaFiltro(
                                    "Módulo", formulario.modulo,
                                    estado.opcionesModulo.filter { it != "Todos" },
                                    viewModel::onFormModuloChange, modificador,
                                    valorNeutro = "", textoVacio = "Seleccionar",
                                    error = errorModulo
                                )
                            } else {
                                CampoFormulario(
                                    etiqueta = "Módulo",
                                    valor = formulario.modulo,
                                    onValorChange = {},
                                    modifier = modificador,
                                    error = formulario.errores.modulo,
                                    soloLectura = true
                                )
                            }
                        },
                        segundo = { modificador ->
                            CampoFormulario(
                                etiqueta = if (formulario.esNuevo) "Identificador (automático)" else "Identificador",
                                valor = formulario.codigo.ifBlank { "Elige un módulo" },
                                onValorChange = {},
                                modifier = modificador,
                                error = errorIdentificador,
                                soloLectura = true
                            )
                        }
                    )
                    EnFila(
                        expandida = medidas.expandida,
                        primero = { modificador ->
                            CampoFormulario(
                                etiqueta = "Nombre",
                                valor = formulario.nombre,
                                onValorChange = viewModel::onFormNombreChange,
                                modifier = modificador
                            )
                        },
                        segundo = { modificador ->
                            TarjetaFiltro(
                                "Curso", formulario.curso,
                                estado.opcionesCurso.filter { it != "Todos" },
                                viewModel::onFormCursoChange, modificador,
                                valorNeutro = "", textoVacio = "Seleccionar"
                            )
                        }
                    )
                    EnFila(
                        expandida = medidas.expandida,
                        primero = { modificador ->
                            TarjetaFiltro(
                                "Contenido", formulario.contenido,
                                estado.opcionesContenido.filter { it != "Todos" },
                                viewModel::onFormContenidoChange, modificador,
                                valorNeutro = "", textoVacio = "Seleccionar"
                            )
                        },
                        segundo = { modificador ->
                            TarjetaFiltro(
                                "Dificultad", formulario.dificultad,
                                estado.opcionesDificultad.filter { it != "Todos" },
                                viewModel::onFormDificultadChange, modificador,
                                valorNeutro = "", textoVacio = "Seleccionar"
                            )
                        }
                    )
                }

                TarjetaSeccion("Pedagógico") {
                    CampoFormulario(
                        etiqueta = "Objetivo pedagógico",
                        valor = formulario.objetivo,
                        onValorChange = viewModel::onFormObjetivoChange,
                        lineasMinimas = 3
                    )
                    CampoFormulario(
                        etiqueta = "Instrucciones",
                        valor = formulario.instrucciones,
                        onValorChange = viewModel::onFormInstruccionesChange,
                        lineasMinimas = 3
                    )
                }

                TarjetaSeccion("Configuración") {
                    EnFila(
                        expandida = medidas.expandida,
                        primero = { modificador ->
                            CampoFormulario(
                                etiqueta = "Cantidad de preguntas",
                                valor = formulario.cantidadPreguntas,
                                onValorChange = viewModel::onFormCantidadPreguntasChange,
                                modifier = modificador,
                                error = formulario.errores.cantidadPreguntas,
                                numerico = true
                            )
                        },
                        segundo = { modificador ->
                            CampoFormulario(
                                etiqueta = "Intentos permitidos",
                                valor = formulario.intentosPermitidos,
                                onValorChange = viewModel::onFormIntentosPermitidosChange,
                                modifier = modificador,
                                error = formulario.errores.intentosPermitidos,
                                numerico = true
                            )
                        }
                    )
                    TarjetaFiltro(
                        "Estado", formulario.estado, estado.opcionesEstado,
                        viewModel::onFormEstadoChange, Modifier.fillMaxWidth(),
                        valorNeutro = "", textoVacio = "Seleccionar"
                    )
                }

                Text(
                    text = "Preguntas (${formulario.preguntas.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (formulario.preguntas.isEmpty()) {
                    Text("Todavía no agregaste preguntas.", style = MaterialTheme.typography.bodyMedium)
                }
                for (i in 0..formulario.preguntas.size - 1) {
                    TarjetaPreguntaDocente(
                        titulo = "Pregunta ${i + 1}",
                        pregunta = formulario.preguntas[i],
                        onQuitar = { preguntaPorQuitar = i }
                    )
                }

                TarjetaSeccion("Nueva pregunta") {
                    CampoFormulario(
                        etiqueta = "Pregunta",
                        valor = formulario.nuevaPregunta,
                        onValorChange = viewModel::onNuevaPreguntaChange,
                        lineasMinimas = 2
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Alternativas", style = MaterialTheme.typography.bodyMedium)
                        Text("Correcta", style = MaterialTheme.typography.bodyMedium)
                    }
                    FilaAlternativa("A", formulario.nuevaAlternativaA, viewModel::onNuevaAlternativaAChange, formulario.nuevaCorrecta == 0) {
                        viewModel.onNuevaCorrectaChange(0)
                    }
                    FilaAlternativa("B", formulario.nuevaAlternativaB, viewModel::onNuevaAlternativaBChange, formulario.nuevaCorrecta == 1) {
                        viewModel.onNuevaCorrectaChange(1)
                    }
                    FilaAlternativa("C", formulario.nuevaAlternativaC, viewModel::onNuevaAlternativaCChange, formulario.nuevaCorrecta == 2) {
                        viewModel.onNuevaCorrectaChange(2)
                    }
                    if (errorPregunta != null) {
                        MensajeError(errorPregunta)
                    }
                    BotonCatalogo("+ Agregar pregunta", viewModel::onAgregarPregunta, Modifier.fillMaxWidth())
                }

                TarjetaAvisoBorrador(
                    faltantes = faltantes,
                    estadoFinal = estadoFinalDelFormulario(formulario),
                    estadoSinElegir = estadoSinElegir(formulario)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = medidas.margen, vertical = 12.dp)
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (camposConError.isNotEmpty()) {
                    MensajeError(
                        "No se pudo guardar. Revisa los campos marcados en rojo: " +
                                camposConError.joinToString(", ") + "."
                    )
                }
                val totalFaltan = faltantes.size + (if (estadoSinElegir(formulario)) 1 else 0)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (totalFaltan == 0) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (totalFaltan == 0) VerdeEstado else RojoAviso
                    )
                    Text(
                        text = if (totalFaltan == 0) {
                            "Datos completos"
                        } else if (totalFaltan == 1) {
                            "Falta 1 dato"
                        } else {
                            "Faltan $totalFaltan datos"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BotonCatalogo(
                        texto = "Cancelar",
                        onClick = { salir() },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                    BotonCatalogo(
                        texto = if (formulario.esNuevo) "Crear" else "Guardar",
                        onClick = {
                            if (viewModel.onGuardarFormulario(estadoLogin.usuarioSesion)) {
                                navController.popBackStack()
                            } else {
                                intentosFallidos++
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
            }
        }
    }

    if (mensajeError != null) {
        DialogoError("Algo salió mal", mensajeError, viewModel::onCerrarMensaje)
    }

    if (confirmarDescartar) {
        DialogoConfirmar(
            titulo = "¿Descartar los cambios?",
            mensaje = "Lo que escribiste en este formulario no se va a guardar.",
            textoConfirmar = "Descartar",
            textoCancelar = "Continuar",
            onConfirmar = {
                confirmarDescartar = false
                navController.popBackStack()
            },
            onCancelar = { confirmarDescartar = false },
            etiqueta = "Descartar",
            colorEtiqueta = RojoAviso,
            fondo = RosaFondo
        )
    }

    if (preguntaPorQuitar >= 0) {
        DialogoConfirmar(
            titulo = "¿Quitar la pregunta?",
            mensaje = "Se quitará la Pregunta ${preguntaPorQuitar + 1} de este formulario. " +
                    "El cambio se guarda cuando pulses " + (if (formulario.esNuevo) "Crear." else "Guardar."),
            textoConfirmar = "Quitar",
            textoCancelar = "Cancelar",
            onConfirmar = {
                viewModel.onQuitarPregunta(preguntaPorQuitar)
                preguntaPorQuitar = -1
            },
            onCancelar = { preguntaPorQuitar = -1 },
            etiqueta = "Quitar",
            colorEtiqueta = RojoAviso,
            fondo = RosaFondo
        )
    }
}

@Composable
private fun EnFila(
    expandida: Boolean,
    primero: @Composable (Modifier) -> Unit,
    segundo: @Composable (Modifier) -> Unit
) {
    if (expandida) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            primero(Modifier.weight(1f))
            segundo(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            primero(Modifier.fillMaxWidth())
            segundo(Modifier.fillMaxWidth())
        }
    }
}