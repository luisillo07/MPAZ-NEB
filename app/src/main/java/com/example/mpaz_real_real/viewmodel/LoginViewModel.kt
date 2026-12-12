package com.example.mpaz_real_real.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.mpaz_real_real.data.local.AppDatabase
import com.example.mpaz_real_real.model.LoginErrores
import com.example.mpaz_real_real.model.LoginUiState
import com.example.mpaz_real_real.repository.usuariosDePrueba
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.mpaz_real_real.data.local.dao.UsuarioDao
import com.example.mpaz_real_real.data.local.entity.UsuarioEntity
import com.example.mpaz_real_real.model.RecuperarUiState
import com.example.mpaz_real_real.repository.UsuarioRepository
import com.example.mpaz_real_real.repository.SolicitudRepository
import retrofit2.HttpException
import com.example.mpaz_real_real.data.model.SolicitudResponse
import com.example.mpaz_real_real.model.RegistroUiState
import com.example.mpaz_real_real.data.local.dao.AsignacionDao
import com.example.mpaz_real_real.data.model.SolicitudCuentaResponse
import com.example.mpaz_real_real.model.Estudiante
import com.example.mpaz_real_real.model.PerfilUiState

open class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database by lazy {
        Room.databaseBuilder(
            context = application,
            klass = AppDatabase::class.java,
            name = "mpazneb_database"
        ).fallbackToDestructiveMigration(true).build()
    }

    protected open val usuarioDao: UsuarioDao by lazy { database.usuarioDao }

    protected open val usuarioRepository: UsuarioRepository by lazy { UsuarioRepository() }

    protected open val solicitudRepository: SolicitudRepository by lazy { SolicitudRepository() }

    protected open val asignacionDao: AsignacionDao by lazy { database.asignacionDao }

    private val _state = MutableStateFlow(LoginUiState())

    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            usuariosDePrueba.forEach { usuarioDao.insertar(it) }
        }
    }

    fun usuarioChanged(usuario: String) {
        _state.update {
            it.copy(
                usuario = usuario,
                errores = it.errores.copy(usuario = null, usuarioIncorrecto = false)
            )
        }
    }

    fun contraseniaChanged(contrasenia: String) {
        _state.update {
            it.copy(
                contrasenia = contrasenia,
                errores = it.errores.copy(contrasenia = null, usuarioIncorrecto = false)
            )
        }
    }

    fun validar(): Boolean {
        val estadoActual = _state.value

        val errores = LoginErrores(
            usuario = if (estadoActual.usuario.isBlank()) {
                "Ingresa tu usuario"
            } else {
                null
            },

            contrasenia = if (estadoActual.contrasenia.isBlank()) {
                "Ingresa tu contraseña"
            } else {
                null
            }
        )

        _state.update {
            it.copy(errores = errores)
        }

        return errores.usuario == null &&
                errores.contrasenia == null
    }

    fun ingresar() {
        if (!validar()) return

        val estadoActual = _state.value

        viewModelScope.launch {
            var mensajeError = "Usuario o contraseña incorrectos"
            var aliasApi = ""
            val usuarioEncontrado = try {
                val respuesta = usuarioRepository.ingresar(estadoActual.usuario, estadoActual.contrasenia)
                val usuarioApi = UsuarioEntity(
                    usuario = respuesta.usuario,
                    contrasenia = estadoActual.contrasenia,
                    tipoUsuario = respuesta.tipoUsuario
                )
                usuarioDao.insertar(usuarioApi)
                aliasApi = respuesta.alias ?: ""
                usuarioApi
            } catch (e: HttpException) {
                when (e.code()) {
                    404 -> null
                    409 -> {
                        mensajeError = "Tu cuenta espera la aprobación del administrador"
                        null
                    }
                    else -> {
                        println("El servidor respondió con error ${e.code()}, se revisa Room")
                        usuarioDao.buscar(
                            usuario = estadoActual.usuario,
                            contrasenia = estadoActual.contrasenia
                        )
                    }
                }
            } catch (e: Exception) {
                println("Sin conexión con la API, se revisa Room: ${e.localizedMessage}")
                usuarioDao.buscar(
                    usuario = estadoActual.usuario,
                    contrasenia = estadoActual.contrasenia
                )
            }

            if (usuarioEncontrado == null) {
                _state.update {
                    it.copy(
                        errores = it.errores.copy(
                            contrasenia = mensajeError,
                            usuarioIncorrecto = true
                        ),
                        ingresoCorrecto = false
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        tipoUsuario = usuarioEncontrado.tipoUsuario,
                        usuarioSesion = usuarioEncontrado.usuario,
                        ingresoCorrecto = true
                    )
                }

                delay(1500)
                _state.update {
                    LoginUiState(
                        usuarioSesion = usuarioEncontrado.usuario,
                        tipoSesion = usuarioEncontrado.tipoUsuario,
                        aliasSesion = aliasApi,
                        administrador = it.administrador
                    )
                }
            }
        }
    }

    fun ingresoProcesado() {
        _state.update { it.copy(ingresoCorrecto = false) }
    }

    fun abrirRecuperar() {
        _state.update { it.copy(recuperar = RecuperarUiState(usuario = it.usuario)) }
    }

    fun cerrarRecuperar() {
        _state.update { it.copy(recuperar = null) }
    }

    fun recuperarUsuarioChanged(usuario: String) {
        _state.update {
            it.copy(recuperar = it.recuperar?.copy(usuario = usuario, errorUsuario = null, errorServidor = null))
        }
    }

    fun recuperarNuevaChanged(nueva: String) {
        _state.update {
            it.copy(recuperar = it.recuperar?.copy(nuevaContrasenia = nueva, errorNueva = null, errorServidor = null))
        }
    }

    fun recuperarRepetirChanged(repetir: String) {
        _state.update {
            it.copy(recuperar = it.recuperar?.copy(repetirContrasenia = repetir, errorRepetir = null, errorServidor = null))
        }
    }

    fun validarRecuperar(): Boolean {
        val recuperar = _state.value.recuperar ?: return false

        val errorUsuario = if (recuperar.usuario.isBlank()) "Ingresa tu usuario" else null

        val errorNueva = when {
            recuperar.nuevaContrasenia.isBlank() -> "Ingresa la nueva contraseña"
            recuperar.nuevaContrasenia.length < 4 -> "Debe tener al menos 4 caracteres"
            recuperar.nuevaContrasenia.length > 30 -> "Puede tener hasta 30 caracteres"
            else -> null
        }

        val errorRepetir = when {
            recuperar.repetirContrasenia.isBlank() -> "Repite la nueva contraseña"
            recuperar.repetirContrasenia != recuperar.nuevaContrasenia -> "Las contraseñas no coinciden"
            else -> null
        }

        _state.update {
            it.copy(
                recuperar = recuperar.copy(
                    errorUsuario = errorUsuario,
                    errorNueva = errorNueva,
                    errorRepetir = errorRepetir
                )
            )
        }

        return errorUsuario == null && errorNueva == null && errorRepetir == null
    }

    fun enviarSolicitud() {
        if (!validarRecuperar()) return

        val recuperar = _state.value.recuperar ?: return

        viewModelScope.launch {
            try {
                solicitudRepository.crearSolicitud(recuperar.usuario, recuperar.nuevaContrasenia)
                _state.update { it.copy(recuperar = null, solicitudEnviada = true) }
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    _state.update {
                        it.copy(recuperar = it.recuperar?.copy(errorUsuario = "Ese usuario no existe"))
                    }
                } else {
                    _state.update {
                        it.copy(
                            recuperar = it.recuperar?.copy(
                                errorServidor = "El servidor tuvo un problema (error ${e.code()}). Inténtalo de nuevo."
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                println("Error al enviar la solicitud: ${e.localizedMessage}")
                _state.update {
                    it.copy(
                        recuperar = it.recuperar?.copy(
                            errorServidor = "No hay conexión con el servidor. Inténtalo de nuevo."
                        )
                    )
                }
            }
        }
    }

    fun cerrarAvisoSolicitud() {
        _state.update { it.copy(solicitudEnviada = false) }
    }

    fun abrirRegistro() {
        _state.update { it.copy(registro = RegistroUiState()) }
    }

    fun cerrarRegistro() {
        _state.update { it.copy(registro = null) }
    }

    fun registroUsuarioChanged(usuario: String) {
        _state.update {
            it.copy(registro = it.registro?.copy(usuario = usuario, errorUsuario = null, errorServidor = null))
        }
    }

    fun registroAliasChanged(alias: String) {
        _state.update {
            it.copy(registro = it.registro?.copy(alias = alias, errorAlias = null, errorServidor = null))
        }
    }

    fun registroContraseniaChanged(contrasenia: String) {
        _state.update {
            it.copy(registro = it.registro?.copy(contrasenia = contrasenia, errorContrasenia = null, errorServidor = null))
        }
    }

    fun registroRepetirChanged(repetir: String) {
        _state.update {
            it.copy(registro = it.registro?.copy(repetirContrasenia = repetir, errorRepetir = null, errorServidor = null))
        }
    }

    fun registroNombreChanged(nombre: String) {
        _state.update {
            it.copy(registro = it.registro?.copy(nombre = nombre, errorNombre = null, errorCurso = null, errorServidor = null))
        }
    }

    fun registroCursoChanged(curso: String) {
        _state.update {
            it.copy(registro = it.registro?.copy(curso = curso, errorNombre = null, errorCurso = null, errorServidor = null))
        }
    }

    fun validarRegistro(): Boolean {
        val registro = _state.value.registro ?: return false

        val errorUsuario = when {
            registro.usuario.isBlank() -> "Ingresa un usuario"
            registro.usuario.contains(" ") -> "El usuario no puede tener espacios"
            registro.usuario.length < 4 -> "Debe tener al menos 4 caracteres"
            registro.usuario.length > 50 -> "Puede tener hasta 50 caracteres"
            else -> null
        }

        val errorAlias = when {
            registro.alias.isBlank() -> "Ingresa cómo quieres que te llamen"
            registro.alias.count { it.isLetter() } < 4 -> "Debe tener al menos 4 letras"
            registro.alias.trim().length > 50 -> "Puede tener hasta 50 caracteres"
            else -> null
        }

        val errorContrasenia = when {
            registro.contrasenia.isBlank() -> "Ingresa una contraseña"
            registro.contrasenia.length < 4 -> "Debe tener al menos 4 caracteres"
            registro.contrasenia.length > 30 -> "Puede tener hasta 30 caracteres"
            else -> null
        }

        val errorRepetir = when {
            registro.repetirContrasenia.isBlank() -> "Repite la contraseña"
            registro.repetirContrasenia != registro.contrasenia -> "Las contraseñas no coinciden"
            else -> null
        }

        val errorNombre = when {
            registro.nombre.isBlank() && registro.curso.isNotBlank() -> "Escribe tu nombre o elige «Sin curso»"
            registro.nombre.trim().length > 150 -> "Puede tener hasta 150 caracteres"
            else -> null
        }

        val errorCurso = if (registro.curso.isBlank() && registro.nombre.isNotBlank()) "Elige tu curso o borra el nombre" else null

        _state.update {
            it.copy(
                registro = registro.copy(
                    errorUsuario = errorUsuario,
                    errorAlias = errorAlias,
                    errorContrasenia = errorContrasenia,
                    errorRepetir = errorRepetir,
                    errorNombre = errorNombre,
                    errorCurso = errorCurso
                )
            )
        }

        return errorUsuario == null && errorAlias == null && errorContrasenia == null && errorRepetir == null &&
                errorNombre == null && errorCurso == null
    }

    fun enviarRegistro() {
        if (!validarRegistro()) return

        val registro = _state.value.registro ?: return

        viewModelScope.launch {
            try {
                val nombre = if (registro.nombre.isBlank()) null else registro.nombre.trim()
                val curso = if (registro.curso.isBlank()) null else registro.curso
                solicitudRepository.crearCuenta(registro.usuario, registro.contrasenia, registro.alias.trim(), nombre, curso)
                _state.update { it.copy(registro = null, cuentaSolicitada = true) }
            } catch (e: HttpException) {
                if (e.code() == 409) {
                    _state.update {
                        it.copy(registro = it.registro?.copy(errorUsuario = "Ese usuario ya existe"))
                    }
                } else {
                    _state.update {
                        it.copy(
                            registro = it.registro?.copy(
                                errorServidor = "El servidor tuvo un problema (error ${e.code()}). Inténtalo de nuevo."
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                println("Error al pedir la cuenta: ${e.localizedMessage}")
                _state.update {
                    it.copy(
                        registro = it.registro?.copy(
                            errorServidor = "No hay conexión con el servidor. Inténtalo de nuevo."
                        )
                    )
                }
            }
        }
    }

    fun cerrarAvisoCuenta() {
        _state.update { it.copy(cuentaSolicitada = false) }
    }

    fun cargarSolicitudes() {
        _state.update { it.copy(administrador = it.administrador.copy(cargando = true)) }
        viewModelScope.launch {
            try {
                val solicitudes = solicitudRepository.obtenerSolicitudes()
                _state.update {
                    it.copy(administrador = it.administrador.copy(solicitudes = solicitudes, cargando = false))
                }
            } catch (e: Exception) {
                println("Error al obtener las solicitudes: ${e.localizedMessage}")
                _state.update {
                    it.copy(
                        administrador = it.administrador.copy(
                            cargando = false,
                            mensajeError = "No hay conexión con el servidor. Revisa que la API esté encendida."
                        )
                    )
                }
            }
        }
    }

    fun aceptarSolicitud(solicitud: SolicitudResponse) {
        viewModelScope.launch {
            try {
                solicitudRepository.aceptarSolicitud(solicitud.id)
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeExito = "La contraseña de ${solicitud.usuario} fue cambiada."))
                }
            } catch (e: HttpException) {
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "Esta solicitud ya había sido revisada."))
                }
            } catch (e: Exception) {
                println("Error al aceptar: ${e.localizedMessage}")
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "No se pudo aceptar. Revisa la conexión e inténtalo de nuevo."))
                }
            }
            cargarSolicitudes()
        }
    }

    fun rechazarSolicitud(solicitud: SolicitudResponse) {
        viewModelScope.launch {
            try {
                solicitudRepository.rechazarSolicitud(solicitud.id)
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeExito = "Se rechazó la solicitud de ${solicitud.usuario}. Su contraseña no cambia."))
                }
            } catch (e: HttpException) {
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "Esta solicitud ya había sido revisada."))
                }
            } catch (e: Exception) {
                println("Error al rechazar: ${e.localizedMessage}")
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "No se pudo rechazar. Revisa la conexión e inténtalo de nuevo."))
                }
            }
            cargarSolicitudes()
        }
    }

    fun cargarCuentas() {
        viewModelScope.launch {
            try {
                val cuentas = solicitudRepository.obtenerCuentas()
                _state.update { it.copy(administrador = it.administrador.copy(cuentas = cuentas)) }
            } catch (e: Exception) {
                println("Error al obtener las cuentas: ${e.localizedMessage}")
                _state.update {
                    it.copy(
                        administrador = it.administrador.copy(
                            mensajeError = "No hay conexión con el servidor. Revisa que la API esté encendida."
                        )
                    )
                }
            }
        }
    }

    fun elegirRol(cuenta: SolicitudCuentaResponse, rol: String) {
        _state.update {
            val roles = it.administrador.rolesElegidos + (cuenta.id to rol)
            it.copy(administrador = it.administrador.copy(rolesElegidos = roles, cuentaSinRol = null))
        }
    }

    fun validarRol(cuenta: SolicitudCuentaResponse): Boolean {
        val tieneRol = _state.value.administrador.rolesElegidos.containsKey(cuenta.id)
        if (!tieneRol) {
            _state.update { it.copy(administrador = it.administrador.copy(cuentaSinRol = cuenta.id)) }
        }
        return tieneRol
    }

    fun aceptarCuenta(cuenta: SolicitudCuentaResponse) {
        val rol = _state.value.administrador.rolesElegidos[cuenta.id] ?: return
        viewModelScope.launch {
            try {
                val respuesta = solicitudRepository.aceptarCuenta(cuenta.id, rol.lowercase())
                val codigo = respuesta.codigoEstudiante
                var fichaGuardada = true
                if (codigo != null) {
                    try {
                        asignacionDao.insertarEstudiante(
                            Estudiante(codigo = codigo, nombre = respuesta.nombre ?: respuesta.usuario, usuario = respuesta.usuario, curso = respuesta.curso ?: "")
                        )
                    } catch (e: Exception) {
                        println("La ficha $codigo no se pudo guardar en Room: ${e.localizedMessage}")
                        fichaGuardada = false
                    }
                }
                val texto = "Se creó la cuenta de ${cuenta.usuario} como ${rol.lowercase()}."
                _state.update {
                    it.copy(
                        administrador = it.administrador.copy(
                            mensajeExito = if (fichaGuardada) texto else "$texto Pero su ficha no quedó guardada en este equipo."
                        )
                    )
                }
            } catch (e: HttpException) {
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "No se pudo crear la cuenta (error ${e.code()}). Puede que ya haya sido revisada."))
                }
            } catch (e: Exception) {
                println("Error al aceptar la cuenta: ${e.localizedMessage}")
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "No se pudo aceptar. Revisa la conexión e inténtalo de nuevo."))
                }
            }
            cargarCuentas()
        }
    }

    fun rechazarCuenta(cuenta: SolicitudCuentaResponse) {
        viewModelScope.launch {
            try {
                solicitudRepository.rechazarCuenta(cuenta.id)
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeExito = "Se rechazó la cuenta de ${cuenta.usuario} y se borró su solicitud."))
                }
            } catch (e: HttpException) {
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "Esta solicitud ya había sido revisada."))
                }
            } catch (e: Exception) {
                println("Error al rechazar la cuenta: ${e.localizedMessage}")
                _state.update {
                    it.copy(administrador = it.administrador.copy(mensajeError = "No se pudo rechazar. Revisa la conexión e inténtalo de nuevo."))
                }
            }
            cargarCuentas()
        }
    }

    fun cerrarMensajeAdministrador() {
        _state.update {
            it.copy(administrador = it.administrador.copy(mensajeExito = null, mensajeError = null))
        }
    }

    fun abrirPerfil() {
        _state.update { it.copy(perfil = PerfilUiState(alias = it.aliasSesion)) }
    }

    fun perfilAliasChanged(alias: String) {
        _state.update {
            it.copy(perfil = it.perfil.copy(alias = alias, errorAlias = null, errorServidor = null))
        }
    }

    fun perfilActualChanged(contrasenia: String) {
        _state.update {
            it.copy(perfil = it.perfil.copy(contraseniaActual = contrasenia, errorActual = null, errorServidor = null))
        }
    }

    fun perfilNuevaChanged(contrasenia: String) {
        _state.update {
            it.copy(perfil = it.perfil.copy(nuevaContrasenia = contrasenia, errorNueva = null, errorRepetir = null, errorServidor = null))
        }
    }

    fun perfilRepetirChanged(contrasenia: String) {
        _state.update {
            it.copy(perfil = it.perfil.copy(repetirContrasenia = contrasenia, errorRepetir = null, errorServidor = null))
        }
    }

    fun validarPerfil(): Boolean {
        val perfil = _state.value.perfil
        val errorAlias = when {
            perfil.alias.isBlank() -> "Ingresa cómo quieres que te llamen"
            perfil.alias.count { it.isLetter() } < 4 -> "Debe tener al menos 4 letras"
            perfil.alias.trim().length > 50 -> "Puede tener hasta 50 caracteres"
            else -> null
        }
        val errorActual = if (perfil.contraseniaActual.isBlank()) "Ingresa tu contraseña actual" else null
        val errorNueva = when {
            perfil.nuevaContrasenia.isBlank() -> null
            perfil.nuevaContrasenia.length < 4 -> "Debe tener al menos 4 caracteres"
            perfil.nuevaContrasenia.length > 30 -> "Puede tener hasta 30 caracteres"
            else -> null
        }
        val errorRepetir = if (perfil.nuevaContrasenia.isNotBlank() && perfil.repetirContrasenia != perfil.nuevaContrasenia) {
            "Las contraseñas no coinciden"
        } else {
            null
        }

        _state.update {
            it.copy(
                perfil = it.perfil.copy(
                    errorAlias = errorAlias,
                    errorActual = errorActual,
                    errorNueva = errorNueva,
                    errorRepetir = errorRepetir
                )
            )
        }

        return errorAlias == null && errorActual == null && errorNueva == null && errorRepetir == null
    }

    fun guardarPerfil() {
        if (!validarPerfil()) return

        val estadoActual = _state.value
        val perfil = estadoActual.perfil
        val nueva = if (perfil.nuevaContrasenia.isBlank()) null else perfil.nuevaContrasenia

        viewModelScope.launch {
            try {
                val respuesta = usuarioRepository.actualizarPerfil(
                    usuario = estadoActual.usuarioSesion,
                    contraseniaActual = perfil.contraseniaActual,
                    alias = perfil.alias.trim(),
                    contraseniaNueva = nueva
                )
                var guardadaEnEquipo = true
                if (nueva != null) {
                    try {
                        usuarioDao.insertar(
                            UsuarioEntity(usuario = respuesta.usuario, contrasenia = nueva, tipoUsuario = respuesta.tipoUsuario)
                        )
                    } catch (e: Exception) {
                        println("La contraseña nueva no se pudo guardar en Room: ${e.localizedMessage}")
                        guardadaEnEquipo = false
                    }
                }
                val aviso = if (guardadaEnEquipo) {
                    null
                } else {
                    "Se guardó en el servidor, pero no en este equipo. Sin conexión, entra con tu contraseña anterior."
                }
                _state.update {
                    it.copy(
                        aliasSesion = respuesta.alias ?: perfil.alias.trim(),
                        perfil = it.perfil.copy(
                            contraseniaActual = "",
                            nuevaContrasenia = "",
                            repetirContrasenia = "",
                            errorServidor = aviso,
                            guardado = true
                        )
                    )
                }
            } catch (e: HttpException) {
                _state.update {
                    when (e.code()) {
                        409 -> it.copy(perfil = it.perfil.copy(errorActual = "La contraseña actual no es correcta"))
                        404 -> it.copy(perfil = it.perfil.copy(errorServidor = "Tu cuenta no está en el servidor"))
                        else -> it.copy(
                            perfil = it.perfil.copy(errorServidor = "El servidor tuvo un problema (error ${e.code()}). Inténtalo de nuevo.")
                        )
                    }
                }
            } catch (e: Exception) {
                println("Error al guardar el perfil: ${e.localizedMessage}")
                _state.update {
                    it.copy(perfil = it.perfil.copy(errorServidor = "No hay conexión con el servidor. Inténtalo de nuevo."))
                }
            }
        }
    }

    fun cerrarAvisoPerfil() {
        _state.update { it.copy(perfil = it.perfil.copy(guardado = false)) }
    }
}