package com.example.mpaz_real_real.viewmodel

import android.app.Application
import com.example.mpaz_real_real.data.local.dao.UsuarioDao
import com.example.mpaz_real_real.data.local.entity.UsuarioEntity
import com.example.mpaz_real_real.model.LoginUiState
import com.example.mpaz_real_real.repository.usuariosDePrueba
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import com.example.mpaz_real_real.data.model.UsuarioResponse
import com.example.mpaz_real_real.repository.SolicitudRepository
import com.example.mpaz_real_real.repository.UsuarioRepository
import java.io.IOException
import com.example.mpaz_real_real.data.model.SolicitudResponse
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

private fun respuestaConError(codigo: Int) =
    HttpException(Response.error<Any>(codigo, ResponseBody.create(null, "{}")))

fun apiSinConexion(): UsuarioRepository = mockk<UsuarioRepository>().also {
    coEvery { it.ingresar(any(), any()) } throws IOException("Sin conexión")
}

fun loginViewModelDePrueba(
    usuarioDaoPrueba: UsuarioDao,
    usuarioRepositoryPrueba: UsuarioRepository = apiSinConexion(),
    solicitudRepositoryPrueba: SolicitudRepository = mockk(relaxed = true)
): LoginViewModel =
    object : LoginViewModel(mockk<Application>(relaxed = true)) {
        override val usuarioDao get() = usuarioDaoPrueba
        override val usuarioRepository get() = usuarioRepositoryPrueba
        override val solicitudRepository get() = solicitudRepositoryPrueba
    }

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest : StringSpec({
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }
    val docente = UsuarioEntity(usuario = "docente", contrasenia = "1234", tipoUsuario = "docente")
    fun ingresar(viewModel: LoginViewModel, usuario: String, contrasenia: String) {
        viewModel.usuarioChanged(usuario)
        viewModel.contraseniaChanged(contrasenia)
        viewModel.ingresar()
    }

    "al abrir, debe guardar en Room los usuarios de prueba" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        loginViewModelDePrueba(usuarioDao)
        coVerify { usuarioDao.insertar(usuariosDePrueba.first()) }
        coVerify(exactly = usuariosDePrueba.size) { usuarioDao.insertar(any()) }
    }

    "con los campos vacíos, validar() debe mostrar los errores y no buscar en Room" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        val viewModel = loginViewModelDePrueba(usuarioDao)
        viewModel.ingresar()
        viewModel.state.value.errores.usuario shouldBe "Ingresa tu usuario"
        viewModel.state.value.errores.contrasenia shouldBe "Ingresa tu contraseña"
        coVerify(exactly = 0) { usuarioDao.buscar(any(), any()) }
    }

    "al escribir, el error del campo debe desaparecer" {
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true))
        viewModel.validar() shouldBe false
        viewModel.usuarioChanged("docente")
        viewModel.state.value.errores.usuario shouldBe null
        viewModel.contraseniaChanged("1234")
        viewModel.state.value.errores.contrasenia shouldBe null
        viewModel.validar() shouldBe true
    }

    "con usuario o contraseña incorrectos, no se entra y aparece el aviso" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { usuarioDao.buscar("docente", "9999") } returns null
        val viewModel = loginViewModelDePrueba(usuarioDao)
        ingresar(viewModel, "docente", "9999")
        viewModel.state.value.errores.contrasenia shouldBe "Usuario o contraseña incorrectos"
        viewModel.state.value.errores.usuarioIncorrecto shouldBe true
        viewModel.state.value.ingresoCorrecto shouldBe false
        viewModel.usuarioChanged("docente")
        viewModel.state.value.errores.usuarioIncorrecto shouldBe false
    }

    "el docente con datos correctos debe entrar y quedar como quien inició sesión" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { usuarioDao.buscar("docente", "1234") } returns docente
        val viewModel = loginViewModelDePrueba(usuarioDao)
        ingresar(viewModel, "docente", "1234")
        viewModel.state.value.ingresoCorrecto shouldBe true
        viewModel.state.value.tipoUsuario shouldBe "docente"
        viewModel.state.value.usuarioSesion shouldBe "docente"
    }

    "1,5 segundos después de entrar, el formulario queda vacío pero recuerda quién inició sesión" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { usuarioDao.buscar("docente", "1234") } returns docente
        val viewModel = loginViewModelDePrueba(usuarioDao)
        ingresar(viewModel, "docente", "1234")

        runTest {
            viewModel.state.value.usuario shouldBe "docente"

            advanceUntilIdle()
            viewModel.state.value shouldBe LoginUiState(usuarioSesion = "docente", tipoSesion = "docente")
        }
    }

    "ingresoProcesado() debe apagar el aviso de ingreso correcto" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { usuarioDao.buscar("docente", "1234") } returns docente
        val viewModel = loginViewModelDePrueba(usuarioDao)
        ingresar(viewModel, "docente", "1234")
        viewModel.ingresoProcesado()
        viewModel.state.value.ingresoCorrecto shouldBe false
    }

    "si la API acepta la cuenta, se entra con el tipo que dice la API y se guarda en Room" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        val api = mockk<UsuarioRepository>()
        coEvery { api.ingresar("administrador", "1234") } returns UsuarioResponse("administrador", "administrador")
        val viewModel = loginViewModelDePrueba(usuarioDao, api)
        ingresar(viewModel, "administrador", "1234")
        viewModel.state.value.ingresoCorrecto shouldBe true
        viewModel.state.value.tipoUsuario shouldBe "administrador"
        coVerify { usuarioDao.insertar(UsuarioEntity("administrador", "1234", "administrador")) }
        coVerify(exactly = 0) { usuarioDao.buscar(any(), any()) }
    }

    "si la API responde que no coincide, no se entra aunque Room tenga la contraseña antigua" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { usuarioDao.buscar("docente", "1234") } returns docente
        val api = mockk<UsuarioRepository>()
        coEvery { api.ingresar("docente", "1234") } throws respuestaConError(404)
        val viewModel = loginViewModelDePrueba(usuarioDao, api)
        ingresar(viewModel, "docente", "1234")
        viewModel.state.value.ingresoCorrecto shouldBe false
        viewModel.state.value.errores.contrasenia shouldBe "Usuario o contraseña incorrectos"
        coVerify(exactly = 0) { usuarioDao.buscar(any(), any()) }
    }

    "«¿Olvidaste tu contraseña?» abre el formulario con el usuario ya escrito y se puede cerrar" {
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true))
        viewModel.usuarioChanged("estudiante3")
        viewModel.abrirRecuperar()
        viewModel.state.value.recuperar?.usuario shouldBe "estudiante3"
        viewModel.cerrarRecuperar()
        viewModel.state.value.recuperar shouldBe null
    }

    "el formulario vacío muestra un error en cada campo y no envía nada" {
        val solicitudes = mockk<SolicitudRepository>(relaxed = true)
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = solicitudes)
        viewModel.abrirRecuperar()
        viewModel.enviarSolicitud()
        val recuperar = viewModel.state.value.recuperar!!
        recuperar.errorUsuario shouldBe "Ingresa tu usuario"
        recuperar.errorNueva shouldBe "Ingresa la nueva contraseña"
        recuperar.errorRepetir shouldBe "Repite la nueva contraseña"
        coVerify(exactly = 0) { solicitudes.crearSolicitud(any(), any()) }
    }

    "una contraseña corta o que no coincide muestra su error, y al escribir se borra" {
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true))
        viewModel.abrirRecuperar()
        viewModel.recuperarUsuarioChanged("estudiante3")
        viewModel.recuperarNuevaChanged("abc")
        viewModel.recuperarRepetirChanged("abcd")
        viewModel.validarRecuperar() shouldBe false
        viewModel.state.value.recuperar?.errorNueva shouldBe "Debe tener al menos 4 caracteres"
        viewModel.state.value.recuperar?.errorRepetir shouldBe "Las contraseñas no coinciden"
        viewModel.recuperarNuevaChanged("abcd")
        viewModel.state.value.recuperar?.errorNueva shouldBe null
        viewModel.validarRecuperar() shouldBe true
    }

    "con datos correctos, la solicitud se envía a la API y aparece el aviso" {
        val solicitudes = mockk<SolicitudRepository>(relaxed = true)
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = solicitudes)
        viewModel.abrirRecuperar()
        viewModel.recuperarUsuarioChanged("estudiante3")
        viewModel.recuperarNuevaChanged("Sol.33")
        viewModel.recuperarRepetirChanged("Sol.33")
        viewModel.enviarSolicitud()
        coVerify { solicitudes.crearSolicitud("estudiante3", "Sol.33") }
        viewModel.state.value.recuperar shouldBe null
        viewModel.state.value.solicitudEnviada shouldBe true
        viewModel.cerrarAvisoSolicitud()
        viewModel.state.value.solicitudEnviada shouldBe false
    }

    "si el usuario no existe en la API, el error aparece bajo Usuario" {
        val solicitudes = mockk<SolicitudRepository>()
        coEvery { solicitudes.crearSolicitud(any(), any()) } throws respuestaConError(404)
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = solicitudes)
        viewModel.abrirRecuperar()
        viewModel.recuperarUsuarioChanged("nadie")
        viewModel.recuperarNuevaChanged("abcd")
        viewModel.recuperarRepetirChanged("abcd")
        viewModel.enviarSolicitud()
        viewModel.state.value.recuperar?.errorUsuario shouldBe "Ese usuario no existe"
        viewModel.state.value.solicitudEnviada shouldBe false
    }

    "sin conexión, el formulario queda abierto con el aviso del servidor" {
        val solicitudes = mockk<SolicitudRepository>()
        coEvery { solicitudes.crearSolicitud(any(), any()) } throws IOException("Sin conexión")
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = solicitudes)
        viewModel.abrirRecuperar()
        viewModel.recuperarUsuarioChanged("estudiante3")
        viewModel.recuperarNuevaChanged("abcd")
        viewModel.recuperarRepetirChanged("abcd")
        viewModel.enviarSolicitud()
        viewModel.state.value.recuperar?.errorServidor shouldBe "No hay conexión con el servidor. Inténtalo de nuevo."
        viewModel.recuperarRepetirChanged("abcd")
        viewModel.state.value.recuperar?.errorServidor shouldBe null
    }

    val solicitudDocente = SolicitudResponse(1, "docente", "1234", "Docente.2026", "pendiente", "2026-12-10T20:00:00")
    val solicitudEstudiante = SolicitudResponse(2, "estudiante3", "1234.3", "Sol.33", "pendiente", "2026-12-10T20:05:00")

    "administrador: al cargar, muestra las solicitudes pendientes que entrega la API" {
        val repositorio = mockk<SolicitudRepository>()
        coEvery { repositorio.obtenerSolicitudes() } returns listOf(solicitudDocente, solicitudEstudiante)
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = repositorio)
        viewModel.cargarSolicitudes()
        viewModel.state.value.administrador.solicitudes shouldBe listOf(solicitudDocente, solicitudEstudiante)
        viewModel.state.value.administrador.cargando shouldBe false
    }

    "administrador: sin conexión, avisa con un mensaje y deja de cargar" {
        val repositorio = mockk<SolicitudRepository>()
        coEvery { repositorio.obtenerSolicitudes() } throws IOException("Sin conexión")
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = repositorio)
        viewModel.cargarSolicitudes()
        viewModel.state.value.administrador.mensajeError shouldBe "No hay conexión con el servidor. Revisa que la API esté encendida."
        viewModel.state.value.administrador.cargando shouldBe false
    }

    "administrador: aceptar llama a la API con el id, avisa y vuelve a pedir la lista" {
        val repositorio = mockk<SolicitudRepository>(relaxed = true)
        coEvery { repositorio.obtenerSolicitudes() } returns listOf(solicitudEstudiante)
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = repositorio)
        viewModel.aceptarSolicitud(solicitudDocente)
        coVerify { repositorio.aceptarSolicitud(1) }
        viewModel.state.value.administrador.mensajeExito shouldBe "La contraseña de docente fue cambiada."
        viewModel.state.value.administrador.solicitudes shouldBe listOf(solicitudEstudiante)
    }

    "administrador: rechazar llama a la API con el id y avisa que la contraseña no cambia" {
        val repositorio = mockk<SolicitudRepository>(relaxed = true)
        coEvery { repositorio.obtenerSolicitudes() } returns emptyList()
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = repositorio)
        viewModel.rechazarSolicitud(solicitudEstudiante)
        coVerify { repositorio.rechazarSolicitud(2) }
        viewModel.state.value.administrador.mensajeExito shouldBe "Se rechazó la solicitud de estudiante3. Su contraseña no cambia."
        viewModel.state.value.administrador.solicitudes shouldBe emptyList()
    }

    "administrador: si la solicitud ya fue revisada (409), avisa el error" {
        val repositorio = mockk<SolicitudRepository>(relaxed = true)
        coEvery { repositorio.aceptarSolicitud(1) } throws respuestaConError(409)
        coEvery { repositorio.rechazarSolicitud(1) } throws respuestaConError(409)
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = repositorio)
        viewModel.aceptarSolicitud(solicitudDocente)
        viewModel.state.value.administrador.mensajeError shouldBe "Esta solicitud ya había sido revisada."
        viewModel.cerrarMensajeAdministrador()
        viewModel.rechazarSolicitud(solicitudDocente)
        viewModel.state.value.administrador.mensajeError shouldBe "Esta solicitud ya había sido revisada."
    }

    "administrador: sin conexión al aceptar o rechazar, avisa y cerrarMensaje() limpia los avisos" {
        val repositorio = mockk<SolicitudRepository>(relaxed = true)
        coEvery { repositorio.aceptarSolicitud(any()) } throws IOException("Sin conexión")
        coEvery { repositorio.rechazarSolicitud(any()) } throws IOException("Sin conexión")
        val viewModel = loginViewModelDePrueba(mockk(relaxed = true), solicitudRepositoryPrueba = repositorio)
        viewModel.aceptarSolicitud(solicitudDocente)
        viewModel.state.value.administrador.mensajeError shouldBe "No se pudo aceptar. Revisa la conexión e inténtalo de nuevo."
        viewModel.rechazarSolicitud(solicitudDocente)
        viewModel.state.value.administrador.mensajeError shouldBe "No se pudo rechazar. Revisa la conexión e inténtalo de nuevo."
        viewModel.cerrarMensajeAdministrador()
        viewModel.state.value.administrador.mensajeError shouldBe null
        viewModel.state.value.administrador.mensajeExito shouldBe null
    }

    "al terminar el ingreso se vacía el formulario, pero no la lista del administrador" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        val api = mockk<UsuarioRepository>()
        coEvery { api.ingresar("administrador", "1234") } returns UsuarioResponse("administrador", "administrador")
        val repositorio = mockk<SolicitudRepository>()
        coEvery { repositorio.obtenerSolicitudes() } returns listOf(solicitudDocente)
        val viewModel = loginViewModelDePrueba(usuarioDao, api, repositorio)
        ingresar(viewModel, "administrador", "1234")

        runTest {
            viewModel.cargarSolicitudes()
            advanceUntilIdle()
            viewModel.state.value.usuario shouldBe ""
            viewModel.state.value.administrador.solicitudes shouldBe listOf(solicitudDocente)
        }
    }
})
