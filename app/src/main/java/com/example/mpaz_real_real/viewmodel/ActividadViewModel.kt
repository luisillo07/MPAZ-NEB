package com.example.mpaz_real_real.viewmodel

import com.example.mpaz_real_real.model.ActividadUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.room.Room
import com.example.mpaz_real_real.data.local.AppDatabase
import androidx.lifecycle.viewModelScope
import com.example.mpaz_real_real.data.local.entity.ResultadoEntity
import kotlinx.coroutines.launch
import android.net.Uri

import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

import java.util.UUID
import com.example.mpaz_real_real.repository.PokemonRepository
import com.example.mpaz_real_real.data.local.dao.ActividadDao
import com.example.mpaz_real_real.data.local.dao.ResultadoDao
import com.example.mpaz_real_real.data.local.dao.AsignacionDao
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.model.Asignacion
import com.example.mpaz_real_real.model.Estudiante

open class ActividadViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database by lazy {
        Room.databaseBuilder(
            context = application,
            klass = AppDatabase::class.java,
            name = "mpazneb_database"
        ).fallbackToDestructiveMigration(true).build()
    }
    protected open val resultadoDao: ResultadoDao by lazy { database.resultadoDao }
    protected open val actividadDao: ActividadDao by lazy { database.actividadDao }
    protected open val asignacionDao: AsignacionDao by lazy { database.asignacionDao }
    private val contentResolver = application.contentResolver
    protected open val pokemonRepository = PokemonRepository()
    private val _estado = MutableStateFlow(ActividadUiState())
    val estado: StateFlow<ActividadUiState> = _estado.asStateFlow()
    val resultados = resultadoDao.obtenerResultados().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    val actividades = actividadDao.observarDisponibles().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    fun cargarEstudiante(usuario: String) {
        if (_estado.value.usuarioEstudiante == usuario) return
        _estado.update {
            it.copy(
                usuarioEstudiante = usuario,
                nombreEstudiante = "",
                codigoTemporal = "",
                errorCodigo = null,
                actividadConfirmada = null
            )
        }
        viewModelScope.launch {
            val estudiante = asignacionDao.buscarEstudianteDeUsuario(usuario)
            val nombre = if (estudiante != null) estudiante.nombre else usuario
            _estado.update { it.copy(nombreEstudiante = nombre) }
        }
    }

    fun onCodigoChange(valor: String) {
        if (valor.length <= 6 && valor.all { it.isDigit() }) {
            _estado.update { it.copy(codigoTemporal = valor, errorCodigo = null) }
        }
    }

    fun onValidarCodigo(usuario: String) {
        val codigo = _estado.value.codigoTemporal
        viewModelScope.launch {
            val asignacion = asignacionDao.buscarAsignacion(codigo)
            val estudiante = asignacionDao.buscarEstudianteDeUsuario(usuario)
            val actividad = if (asignacion != null) actividadDao.buscar(asignacion.actividadCodigo) else null
            val usados = if (actividad != null) resultadoDao.contarIntentos(actividad.codigo) else 0
            val error = mensajeCodigo(codigo, asignacion, estudiante, actividad, usados, System.currentTimeMillis())
            _estado.update {
                it.copy(
                    errorCodigo = error,
                    actividadConfirmada = if (error == null) actividad else null
                )
            }
        }
    }

    fun onCancelarCodigo() {
        _estado.update { it.copy(actividadConfirmada = null) }
    }

    private fun mensajeCodigo(
        codigo: String,
        asignacion: Asignacion?,
        estudiante: Estudiante?,
        actividad: Actividad?,
        usados: Int,
        ahora: Long
    ): String? {
        if (codigo.isEmpty()) return "Escribe tu código."
        if (codigo.length < 6) return "El código tiene 6 números."
        if (asignacion == null) return "Ese código no existe."
        if (estudiante == null || estudiante.codigo != asignacion.estudianteCodigo) return "Ese código no es tuyo."
        if (asignacion.estado == "finalizada") return "Esa actividad ya fue terminada."
        if (asignacion.fechaLimite < ahora) return "El plazo de esa actividad terminó."
        if (actividad == null || actividad.estado != "disponible") return "Esa actividad no está disponible."
        if (usados >= (actividad.intentosPermitidos ?: 0)) return "Ya usaste todos los intentos de esa actividad."
        return null
    }

    fun cargarActividad(codigo: String) {
        _estado.value = ActividadUiState()
        viewModelScope.launch {
            val actividad = actividadDao.buscar(codigo)
            val preguntas = actividadDao.obtenerPreguntas(codigo)
            val usados = resultadoDao.contarIntentos(codigo)
            if (actividad != null) {
                _estado.value = ActividadUiState(
                    actividad = actividad,
                    preguntas = preguntas,
                    respuestas = preguntas.map { null },
                    intentosUsados = usados
                )
            }
        }
    }

    fun onAlternativaSeleccionada(posicion: Int) {
        _estado.update {
            val nuevas = it.respuestas.mapIndexed { indice, respuesta ->
                if (indice == it.indicePregunta) posicion else respuesta
            }
            it.copy(respuestas = nuevas, errorRespuesta = null)
        }
    }


    fun validarRespuesta(): Boolean {
        val actual = _estado.value
        val respondio = actual.respuestas[actual.indicePregunta] != null
        if (respondio) return true
        _estado.update {
            it.copy(errorRespuesta = "Debes elegir una alternativa para continuar.")
        }
        return false
    }

    fun onSiguiente() {
        _estado.update {
            if (it.esUltimaPregunta) {
                it.copy(mostrarConfirmacion = true, errorRespuesta = null)
            } else {
                it.copy(indicePregunta = it.indicePregunta + 1, errorRespuesta = null)
            }
        }
    }


    fun onCambiarRespuestas() {
        _estado.update { it.copy(mostrarConfirmacion = false, indicePregunta = 0) }
    }


    fun onEnviar() {
        val actual = _estado.value
        val actividad = actual.actividad?: return
        viewModelScope.launch{
            resultadoDao.insertar(
                ResultadoEntity(
                    id = UUID.randomUUID().toString(),
                    codigoActividad = actividad.codigo,
                    respuestas = actual.respuestas.toString(),
                    aciertos = (0 until actual.respuestas.size).count{esCorrecta(actual,it)},
                    errores = (0 until actual.respuestas.size).count{actual.respuestas[it] != null && !esCorrecta(actual,it)},
                    noRespondidas = actual.respuestas.count{it == null},
                    totalPreguntas = actual.respuestas.size,
                    fecha = System.currentTimeMillis()
                )
            )
        }
        _estado.update{
            it.copy(
                mostrarConfirmacion = false,
                intentosUsados = it.intentosUsados + 1,
                indiceRetroalimentacion = 0,
                mensajeRetroalimentacion = armarMensaje(it,0)
            )
        }
        if (!_estado.value.quedanIntentos) {
            buscarPokemon()
        }
    }

    fun buscarPokemon() {
        viewModelScope.launch {
            try {
                val pokemon = pokemonRepository.obtenerPokemon((1..151).random())
                _estado.update { it.copy(mensajePokemon = "Tu Pokémon de hoy: ${pokemon.name}", imagenPokemon = pokemon.sprites?.front_default) }
            } catch (e: Exception) {
                println("Error al obtener el Pokémon: ${e.localizedMessage}")
                _estado.update { it.copy(mensajePokemon = "No pudimos traer tu Pokémon. Revisa tu conexión a internet.", imagenPokemon = null) }
            }
        }
    }

    fun onSiguienteRetroalimentacion() {
        if (_estado.value.esUltimaRetroalimentacion) return
        _estado.update {
            val siguiente = it.indiceRetroalimentacion + 1
            it.copy(
                indiceRetroalimentacion = siguiente,
                mensajeRetroalimentacion = armarMensaje(it, siguiente)
            )
        }
    }

    fun onReintentar() {
        if (!_estado.value.quedanIntentos) return
        _estado.update {
            it.copy(
                indicePregunta = 0,
                respuestas = it.respuestas.map { null },
                errorRespuesta = null,
                indiceRetroalimentacion = 0,
                pantallazoPregunta = null,
                resumenGuardado = false
            )
        }
    }


    fun onPantallazoSeleccionado(uri: Uri?) {
        if (uri == null) return
        _estado.update { it.copy(pantallazoPregunta = uri) }
    }

    fun guardarResumen(uri: Uri?) {
        if (uri == null) return
        val texto = textoResumen()
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    contentResolver.openFileDescriptor(uri, "w")?.use { descriptor ->
                        FileOutputStream(descriptor.fileDescriptor).use { salida ->
                            salida.write(texto.toByteArray())
                        }
                    }
                }
                _estado.update { it.copy(resumenGuardado = true) }
            } catch (e: Exception) {
            }
        }
    }

    private fun textoResumen(): String {
        val actual = _estado.value
        val actividad = actual.actividad ?: return ""
        val aciertos = (0 until actual.respuestas.size).count { esCorrecta(actual, it) }
        return "MPAZ NEB - resumen del intento (datos ficticios)\n" +
                "Actividad: ${actividad.nombre} (${actividad.modulo}, ${actividad.curso})\n" +
                "Aciertos: $aciertos de ${actual.respuestas.size}\n" +
                "Intentos usados: ${actual.intentosUsados} de ${actividad.intentosPermitidos}\n"
    }


    private fun esCorrecta(estado: ActividadUiState, indice: Int): Boolean {
        return estado.respuestas[indice] == estado.preguntas[indice].correcta
    }

    private fun armarMensaje(estado: ActividadUiState, indice: Int): String {
        val pregunta = estado.preguntas[indice]
        val inicio = if (esCorrecta(estado, indice)) "¡Muy bien!" else "¡Casi! Revisemos juntos."
        return "$inicio ${pregunta.retroalimentacion}"
    }
}