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

import java.util.UUID
import com.example.mpaz_real_real.repository.PokemonRepository
import com.example.mpaz_real_real.data.local.dao.ActividadDao
import com.example.mpaz_real_real.data.local.dao.ResultadoDao
import com.example.mpaz_real_real.data.local.dao.AsignacionDao
import com.example.mpaz_real_real.model.Actividad
import com.example.mpaz_real_real.model.Asignacion
import com.example.mpaz_real_real.model.Estudiante
import com.example.mpaz_real_real.model.ActividadAsignada
import com.example.mpaz_real_real.model.RespuestaEntregada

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
    fun cargarEstudiante(usuario: String) {
        if (_estado.value.usuarioEstudiante != usuario) {
            _estado.update {
                it.copy(
                    usuarioEstudiante = usuario,
                    nombreEstudiante = "",
                    misActividades = emptyList(),
                    codigoTemporal = "",
                    errorCodigo = null,
                    actividadConfirmada = null
                )
            }
        }
        viewModelScope.launch {
            val estudiante = asignacionDao.buscarEstudianteDeUsuario(usuario)
            val nombre = if (estudiante != null) estudiante.nombre else usuario
            val asignaciones = if (estudiante != null) asignacionDao.buscarAsignacionesDeEstudiante(estudiante.codigo) else emptyList()
            val ahora = System.currentTimeMillis()
            val lista = mutableListOf<ActividadAsignada>()
            asignaciones.forEach { asignacion ->
                val actividad = actividadDao.buscar(asignacion.actividadCodigo)
                val vigente = asignacion.estado != "finalizada" && asignacion.fechaLimite >= ahora
                if (vigente && actividad != null && actividad.estado == "disponible") {
                    lista.add(ActividadAsignada(asignacion, actividad, resultadoDao.contarIntentos(asignacion.codigoTemporal)))
                }
            }
            _estado.update { it.copy(nombreEstudiante = nombre, misActividades = lista) }
        }
    }

    fun onElegirAsignacion(codigo: String, usuario: String) {
        _estado.update { it.copy(codigoTemporal = codigo, errorCodigo = null) }
        onValidarCodigo(usuario)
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
            val usados = if (asignacion != null) resultadoDao.contarIntentos(asignacion.codigoTemporal) else 0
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

    fun cargarActividad(codigoTemporal: String) {
        _estado.value = ActividadUiState()
        viewModelScope.launch {
            val asignacion = asignacionDao.buscarAsignacion(codigoTemporal)
            val actividad = if (asignacion != null) actividadDao.buscar(asignacion.actividadCodigo) else null
            if (asignacion != null && actividad != null) {
                val preguntas = actividadDao.obtenerPreguntas(actividad.codigo)
                val usados = resultadoDao.contarIntentos(codigoTemporal)
                _estado.value = ActividadUiState(
                    actividad = actividad,
                    asignacion = asignacion,
                    preguntas = preguntas,
                    respuestas = preguntas.map { null },
                    intentosUsados = usados
                )
            }
        }
    }

    fun onComenzar() {
        val asignacion = _estado.value.asignacion ?: return
        val enDesarrollo = asignacion.copy(
            estado = "en desarrollo",
            inicio = asignacion.inicio ?: System.currentTimeMillis(),
            intentoAbierto = true
        )
        _estado.update { it.copy(asignacion = enDesarrollo) }
        viewModelScope.launch { asignacionDao.actualizarAsignacion(enDesarrollo) }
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


    fun onEnviar(): Boolean {
        val actual = _estado.value
        if (!actual.mostrarConfirmacion) return false
        val actividad = actual.actividad ?: return false
        val asignacion = actual.asignacion ?: return false
        val usados = actual.intentosUsados + 1
        val terminada = usados >= (actividad.intentosPermitidos ?: 0)
        val actualizada = asignacion.copy(
            estado = if (terminada) "finalizada" else "en desarrollo",
            intentoAbierto = false
        )
        viewModelScope.launch {
            try {
                resultadoDao.insertar(
                    ResultadoEntity(
                        id = UUID.randomUUID().toString(),
                        codigoActividad = actividad.codigo,
                        codigoTemporal = asignacion.codigoTemporal,
                        respuestas = actual.respuestas.toString(),
                        aciertos = actual.aciertos,
                        errores = actual.errores,
                        noRespondidas = actual.sinResponder,
                        totalPreguntas = actual.respuestas.size,
                        fecha = System.currentTimeMillis()
                    )
                )
                asignacionDao.borrarRespuestasDe(asignacion.codigoTemporal)
                actual.respuestas.forEachIndexed { indice, respuesta ->
                    asignacionDao.insertarRespuesta(
                        RespuestaEntregada(
                            id = UUID.randomUUID().toString(),
                            codigoTemporal = asignacion.codigoTemporal,
                            numeroPregunta = indice + 1,
                            alternativaElegida = respuesta ?: -1,
                            cantidadIntentos = usados
                        )
                    )
                }
                asignacionDao.actualizarAsignacion(actualizada)
            } catch (e: Exception) {
                println("Error al guardar el intento: ${e.localizedMessage}")
                _estado.update { it.copy(errorEnvio = "No pudimos guardar tu intento. Avísale a tu profesora.") }
            }
        }
        _estado.update{
            it.copy(
                asignacion = actualizada,
                mostrarConfirmacion = false,
                intentosUsados = usados,
                indiceRetroalimentacion = 0,
                mensajeRetroalimentacion = armarMensaje(it,0)
            )
        }
        if (!_estado.value.quedanIntentos) {
            buscarPokemon()
        }
        return true
    }

    fun buscarPokemon() {
        viewModelScope.launch {
            try {
                val pokemon = pokemonRepository.obtenerPokemon((1..151).random())
                _estado.update { it.copy(mensajePokemon = "Tu Pokémon de hoy: ${pokemon.name.uppercase()}", imagenPokemon = pokemon.sprites?.front_default) }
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
        val asignacion = _estado.value.asignacion
        val abierta = if (asignacion != null) asignacion.copy(intentoAbierto = true) else null
        if (abierta != null) {
            viewModelScope.launch { asignacionDao.actualizarAsignacion(abierta) }
        }
        _estado.update {
            it.copy(
                asignacion = abierta,
                indicePregunta = 0,
                respuestas = it.respuestas.map { null },
                errorRespuesta = null,
                indiceRetroalimentacion = 0,
                pantallazoPregunta = null,
                resumenGuardado = false,
                errorResumen = null,
                errorEnvio = null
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
                _estado.update { it.copy(resumenGuardado = true, errorResumen = null) }
            } catch (e: Exception) {
                println("Error al guardar el resumen: ${e.localizedMessage}")
                _estado.update { it.copy(errorResumen = "No se pudo guardar el resumen. Inténtalo de nuevo.") }
            }
        }
    }

    private fun textoResumen(): String {
        val actual = _estado.value
        val actividad = actual.actividad ?: return ""
        return "MPAZ NEB - resumen del intento (datos ficticios)\n" +
                "Actividad: ${actividad.nombre} (${actividad.modulo}, ${actividad.curso})\n" +
                "Aciertos: ${actual.aciertos} de ${actual.respuestas.size}\n" +
                "Intentos usados: ${actual.intentosUsados} de ${actividad.intentosPermitidos}\n"
    }

    private fun armarMensaje(estado: ActividadUiState, indice: Int): String {
        val pregunta = estado.preguntas[indice]
        val inicio = if (estado.esCorrecta(indice)) "¡Muy bien!" else "¡Casi! Revisemos juntos."
        return "$inicio ${pregunta.retroalimentacion}"
    }
}