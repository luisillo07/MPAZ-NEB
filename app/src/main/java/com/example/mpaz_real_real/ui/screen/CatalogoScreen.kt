package com.example.mpaz_real_real.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.components.BotonCatalogo
import com.example.mpaz_real_real.ui.components.CampoBusqueda
import com.example.mpaz_real_real.ui.components.DialogoAlerta
import com.example.mpaz_real_real.ui.components.DialogoConfirmar
import com.example.mpaz_real_real.ui.components.DialogoDesactivar
import com.example.mpaz_real_real.ui.components.DialogoEnviando
import com.example.mpaz_real_real.ui.components.DialogoError
import com.example.mpaz_real_real.ui.components.DialogoListo
import com.example.mpaz_real_real.ui.components.EncabezadoAsistente
import com.example.mpaz_real_real.ui.components.EtiquetaFiltroActivo
import com.example.mpaz_real_real.ui.components.TarjetaActividadDocente
import com.example.mpaz_real_real.ui.components.TarjetaFiltro
import com.example.mpaz_real_real.ui.components.TarjetaResumenEstado
import com.example.mpaz_real_real.ui.components.TarjetaVacia
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.RojoAviso
import com.example.mpaz_real_real.ui.theme.RosaFondo
import com.example.mpaz_real_real.ui.theme.VerdeFondo
import com.example.mpaz_real_real.ui.utils.colorFondoEstado
import com.example.mpaz_real_real.ui.utils.colorNumeroResumen
import com.example.mpaz_real_real.ui.utils.obtenerMedidasAsistente
import com.example.mpaz_real_real.viewmodel.CatalogoViewModel
import kotlinx.coroutines.delay
import com.example.mpaz_real_real.ui.components.BotonPerfil

private val ANCHO_FILTRO = 150.dp

@Composable
fun CatalogoScreen(
    navController: NavController,
    viewModel: CatalogoViewModel
) {
    val estado by viewModel.state.collectAsState()
    val mensajeError = estado.mensajeError
    val mensajeExito = estado.mensajeExito
    val mensajeAlerta = estado.mensajeAlerta
    val entradaActual by navController.currentBackStackEntryAsState()

    val medidas = obtenerMedidasAsistente()

    var confirmarSalida by rememberSaveable { mutableStateOf(false) }
    var filtroEstado by rememberSaveable { mutableStateOf("") }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var codigoPorDesactivar by rememberSaveable { mutableStateOf("") }
    var filtrosVisibles by rememberSaveable { mutableStateOf(false) }

    BackHandler { confirmarSalida = true }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.cargarServidor()
            delay(5000)
        }
    }

    val disponibles = estado.actividades.count { it.estado == "disponible" }
    val desactivadas = estado.actividades.count { it.estado == "desactivada" }
    val borradores = estado.actividades.count { it.estado == "borrador" }

    val textoBusqueda = busqueda.trim()
    val visibles = estado.actividadesVisibles.filter { actividad ->
        (filtroEstado.isEmpty() || actividad.estado == filtroEstado) &&
                (textoBusqueda.isEmpty() ||
                        actividad.nombre.contains(textoBusqueda, ignoreCase = true) ||
                        actividad.codigo.contains(textoBusqueda, ignoreCase = true))
    }

    val hayFiltros = filtroEstado.isNotEmpty() || textoBusqueda.isNotEmpty() ||
            estado.moduloAplicado != "Todos" || estado.cursoAplicado != "Todos" ||
            estado.contenidoAplicado != "Todos" || estado.dificultadAplicado != "Todos"

    val quitarFiltros = {
        filtroEstado = ""
        busqueda = ""
        viewModel.reiniciarFiltros()
    }

    val cambiarModulo = { valor: String ->
        viewModel.onModuloChange(valor)
        viewModel.onFiltrarClick()
    }
    val cambiarCurso = { valor: String ->
        viewModel.onCursoChange(valor)
        viewModel.onFiltrarClick()
    }
    val cambiarContenido = { valor: String ->
        viewModel.onContenidoChange(valor)
        viewModel.onFiltrarClick()
    }
    val cambiarDificultad = { valor: String ->
        viewModel.onDificultadChange(valor)
        viewModel.onFiltrarClick()
    }

    val cambiarEstado = { actividad: Actividad ->
        if (actividad.estado == "disponible") {
            codigoPorDesactivar = actividad.codigo
        } else {
            viewModel.onCambiarEstado(actividad.codigo)
        }
    }

    val onAgregar = {
        viewModel.onAgregarClick()
        navController.navigate(Screen.Formulario.route)
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            EncabezadoAsistente(
                titulo = "Catálogo",
                etiqueta = "ADMINISTRACIÓN PEDAGÓGICA",
                derecha = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BotonPerfil(onClick = { navController.navigate(Screen.MiPerfil.route) })
                        BotonCatalogo("Cerrar sesión", { confirmarSalida = true })
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = medidas.margen),
                        horizontalArrangement = Arrangement.spacedBy(medidas.separacion)
                    ) {
                        TarjetaResumenEstado(
                            titulo = "DISPONIBLES",
                            cantidad = disponibles,
                            color = colorNumeroResumen("finalizada"),
                            modifier = Modifier.weight(1f),
                            fondo = colorFondoEstado("finalizada"),
                            seleccionada = filtroEstado == "disponible",
                            onClick = {
                                filtroEstado = if (filtroEstado == "disponible") "" else "disponible"
                            },
                            compacta = true
                        )
                        TarjetaResumenEstado(
                            titulo = "DESACTIVADAS",
                            cantidad = desactivadas,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            seleccionada = filtroEstado == "desactivada",
                            onClick = {
                                filtroEstado = if (filtroEstado == "desactivada") "" else "desactivada"
                            },
                            compacta = true
                        )
                        TarjetaResumenEstado(
                            titulo = "BORRADORES",
                            cantidad = borradores,
                            color = colorNumeroResumen("en desarrollo"),
                            modifier = Modifier.weight(1f),
                            fondo = colorFondoEstado("en desarrollo"),
                            seleccionada = filtroEstado == "borrador",
                            onClick = {
                                filtroEstado = if (filtroEstado == "borrador") "" else "borrador"
                            },
                            compacta = true
                        )
                    }
                }

                item {
                    val filtroGrande = medidas.expandida && !medidas.alturaCompacta
                    val filtrosPuestos = listOf(
                        estado.moduloAplicado, estado.cursoAplicado,
                        estado.contenidoAplicado, estado.dificultadAplicado
                    ).count { it != "Todos" }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = medidas.margen),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CampoBusqueda(
                                valor = busqueda,
                                onValorChange = { busqueda = it },
                                modifier = Modifier.weight(1f)
                            )
                            BotonCatalogo(
                                texto = "Filtros" +
                                        (if (filtrosPuestos > 0) " · $filtrosPuestos" else "") +
                                        (if (filtrosVisibles) " ▴" else " ▾"),
                                onClick = { filtrosVisibles = !filtrosVisibles },
                                modifier = Modifier.height(56.dp)
                            )
                        }

                        AnimatedVisibility(visible = filtrosVisibles) {
                            if (medidas.expandida) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = medidas.margen),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TarjetaFiltro("Módulo", estado.modulo, estado.opcionesModulo, cambiarModulo, Modifier.weight(1f), grande = filtroGrande)
                                    TarjetaFiltro("Curso", estado.curso, estado.opcionesCurso, cambiarCurso, Modifier.weight(1f), grande = filtroGrande)
                                    TarjetaFiltro("Contenido", estado.contenido, estado.opcionesContenido, cambiarContenido, Modifier.weight(1f), grande = filtroGrande)
                                    TarjetaFiltro("Dificultad", estado.dificultad, estado.opcionesDificultad, cambiarDificultad, Modifier.weight(1f), grande = filtroGrande)
                                }
                            } else {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = medidas.margen),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    item {
                                        TarjetaFiltro("Módulo", estado.modulo, estado.opcionesModulo, cambiarModulo, Modifier.width(ANCHO_FILTRO), grande = filtroGrande)
                                    }
                                    item {
                                        TarjetaFiltro("Curso", estado.curso, estado.opcionesCurso, cambiarCurso, Modifier.width(ANCHO_FILTRO), grande = filtroGrande)
                                    }
                                    item {
                                        TarjetaFiltro("Contenido", estado.contenido, estado.opcionesContenido, cambiarContenido, Modifier.width(ANCHO_FILTRO), grande = filtroGrande)
                                    }
                                    item {
                                        TarjetaFiltro("Dificultad", estado.dificultad, estado.opcionesDificultad, cambiarDificultad, Modifier.width(ANCHO_FILTRO), grande = filtroGrande)
                                    }
                                }
                            }
                        }
                    }
                }

                if (estado.pendientes.isNotEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = medidas.margen)) {
                            TarjetaVacia(
                                titulo = "Actividades sin enviar: ${estado.pendientes.size}",
                                mensaje = estado.errorServidor.ifBlank { "No se pudieron enviar al servidor." },
                                textoBoton = "Reintentar",
                                onBoton = viewModel::onReintentar
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = medidas.margen),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Todas las actividades",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        EstadoServidor(
                            conectado = estado.servidorConectado,
                            enServidor = estado.actividadesServidor.size,
                            enLaApp = estado.actividades.size,
                            onActualizar = viewModel::cargarServidor
                        )
                    }
                }

                if (filtroEstado.isNotEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = medidas.margen)) {
                            EtiquetaFiltroActivo(
                                texto = nombreEstado(filtroEstado),
                                onQuitar = { filtroEstado = "" }
                            )
                        }
                    }
                }

                if (visibles.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = medidas.margen)) {
                            if (hayFiltros) {
                                TarjetaVacia(
                                    titulo = "No hay actividades",
                                    mensaje = "Ninguna actividad cumple con los filtros o la búsqueda.",
                                    textoBoton = "Quitar filtros",
                                    onBoton = quitarFiltros
                                )
                            } else {
                                TarjetaVacia(
                                    titulo = "No hay actividades",
                                    mensaje = "Cuando agregues una actividad aparecerá aquí."
                                )
                            }
                        }
                    }
                } else if (medidas.expandida) {
                    val filas = (visibles.size + 1) / 2
                    items(filas) { fila ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = medidas.margen),
                            horizontalArrangement = Arrangement.spacedBy(medidas.separacion)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                TarjetaDelCatalogo(visibles[fila * 2], navController, viewModel, cambiarEstado)
                            }
                            if (fila * 2 + 1 < visibles.size) {
                                Box(modifier = Modifier.weight(1f)) {
                                    TarjetaDelCatalogo(visibles[fila * 2 + 1], navController, viewModel, cambiarEstado)
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(visibles) { actividad ->
                        Box(modifier = Modifier.padding(horizontal = medidas.margen)) {
                            TarjetaDelCatalogo(actividad, navController, viewModel, cambiarEstado)
                        }
                    }
                }

                if (medidas.alturaCompacta) {
                    item {
                        BotonCatalogo(
                            texto = "+ Agregar actividad",
                            onClick = onAgregar,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = medidas.margen)
                                .height(48.dp)
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(4.dp)) }
            }

            if (!medidas.alturaCompacta) {
                BotonCatalogo(
                    texto = "+ Agregar actividad",
                    onClick = onAgregar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = medidas.margen, vertical = 12.dp)
                        .height(48.dp)
                )
            }
        }
    }

    if (mensajeError != null) {
        DialogoError("Algo salió mal", mensajeError, viewModel::onCerrarMensaje)
    }

    val actividadPorEliminar = estado.actividadPorEliminar
    if (actividadPorEliminar != null) {
        DialogoConfirmar(
            titulo = "¿Eliminar la actividad?",
            mensaje = "Se eliminarán «${actividadPorEliminar.nombre}» y sus preguntas. No se puede deshacer.",
            textoConfirmar = "Eliminar",
            textoCancelar = "Cancelar",
            onConfirmar = viewModel::onConfirmarEliminar,
            onCancelar = viewModel::onCancelarEliminar,
            etiqueta = "Atención",
            colorEtiqueta = RojoAviso,
            fondo = RosaFondo
        )
    }

    if (mensajeExito != null && !estado.enviando) {
        DialogoListo("Todo salió bien", mensajeExito, viewModel::onCerrarMensajeExito)
    }
    if (mensajeAlerta != null && !estado.enviando) {
        DialogoAlerta("No llegó al servidor", mensajeAlerta, viewModel::onCerrarAlerta)
    }
    if (estado.enviando) {
        DialogoEnviando("Enviando al servidor…")
    }

    val actividadPorDesactivar = estado.actividades.firstOrNull { it.codigo == codigoPorDesactivar }
    if (actividadPorDesactivar != null) {
        DialogoDesactivar(
            nombre = actividadPorDesactivar.nombre,
            onConfirmar = {
                codigoPorDesactivar = ""
                viewModel.onCambiarEstado(actividadPorDesactivar.codigo)
            },
            onCancelar = { codigoPorDesactivar = "" }
        )
    }

    if (confirmarSalida) {
        DialogoConfirmar(
            titulo = "¿Salir de la sesión?",
            mensaje = "Volverás a la pantalla de inicio de sesión.",
            textoConfirmar = "Salir",
            textoCancelar = "Cancelar",
            onConfirmar = {
                confirmarSalida = false
                if (entradaActual?.destination?.route == Screen.Catalogo.route) {
                    viewModel.reiniciarFiltros()
                    navController.popBackStack()
                }
            },
            onCancelar = { confirmarSalida = false }
        )
    }
}

@Composable
private fun TarjetaDelCatalogo(
    actividad: Actividad,
    navController: NavController,
    viewModel: CatalogoViewModel,
    cambiarEstado: (Actividad) -> Unit
) {
    TarjetaActividadDocente(
        actividad = actividad,
        onRevisar = {
            viewModel.onRevisarClick(actividad)
            navController.navigate(Screen.Revisar.route)
        },
        onEditar = {
            viewModel.onEditarClick(actividad)
            navController.navigate(Screen.Formulario.route)
        },
        onCambiarEstado = { cambiarEstado(actividad) },
        onEliminar = { viewModel.onEliminarClick(actividad) }
    )
}

@Composable
private fun EstadoServidor(
    conectado: Boolean,
    enServidor: Int,
    enLaApp: Int,
    onActualizar: () -> Unit
) {
    val completo = enServidor == enLaApp
    val texto = if (!conectado) {
        "● Sin conexión ↻"
    } else if (completo) {
        "● En línea ↻"
    } else {
        "● Servidor: $enServidor de $enLaApp ↻"
    }
    val fondo = if (!conectado) {
        RosaFondo
    } else if (completo) {
        VerdeFondo
    } else {
        Beige
    }

    Surface(
        color = fondo,
        shape = CircleShape,
        modifier = Modifier
            .border(width = 1.dp, color = Color.Black, shape = CircleShape)
            .clickable { onActualizar() }
    ) {
        Text(
            text = texto,
            color = Color.Black,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

private fun nombreEstado(estado: String): String = when (estado) {
    "disponible" -> "Disponible"
    "desactivada" -> "Desactivada"
    else -> "Borrador"
}