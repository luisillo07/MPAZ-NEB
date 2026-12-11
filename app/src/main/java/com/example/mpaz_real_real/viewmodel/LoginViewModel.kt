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
            val usuarioEncontrado = try {
                val respuesta = usuarioRepository.ingresar(estadoActual.usuario, estadoActual.contrasenia)
                val usuarioApi = UsuarioEntity(
                    usuario = respuesta.usuario,
                    contrasenia = estadoActual.contrasenia,
                    tipoUsuario = respuesta.tipoUsuario
                )
                usuarioDao.insertar(usuarioApi)
                usuarioApi
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    null
                } else {
                    println("El servidor respondió con error ${e.code()}, se revisa Room")
                    usuarioDao.buscar(
                        usuario = estadoActual.usuario,
                        contrasenia = estadoActual.contrasenia
                    )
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
                            contrasenia = "Usuario o contraseña incorrectos",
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
                _state.update { LoginUiState(usuarioSesion = usuarioEncontrado.usuario, administrador = it.administrador) }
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

    fun cerrarMensajeAdministrador() {
        _state.update {
            it.copy(administrador = it.administrador.copy(mensajeExito = null, mensajeError = null))
        }
    }
}