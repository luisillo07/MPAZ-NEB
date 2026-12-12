package com.example.mpaz_real_real.viewmodel

import android.app.Application
import com.example.mpaz_real_real.data.local.dao.UsuarioDao
import com.example.mpaz_real_real.data.model.SolicitudCuentaResponse
import com.example.mpaz_real_real.repository.SolicitudRepository
import com.example.mpaz_real_real.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private fun viewModelCrearCuenta(
    solicitudesPrueba: SolicitudRepository = mockk(relaxed = true),
    usuarioDaoPrueba: UsuarioDao = mockk(relaxed = true),
    apiPrueba: UsuarioRepository = mockk(relaxed = true)
): LoginViewModel =
    object : LoginViewModel(mockk<Application>(relaxed = true)) {
        override val usuarioDao get() = usuarioDaoPrueba
        override val usuarioRepository get() = apiPrueba
        override val solicitudRepository get() = solicitudesPrueba
    }

private fun respuestaConError(codigo: Int) =
    HttpException(Response.error<Any>(codigo, ResponseBody.create(null, "{}")))

@OptIn(ExperimentalCoroutinesApi::class)
class CrearCuentaTest : StringSpec({
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun llenarFormulario(viewModel: LoginViewModel, usuario: String, alias: String, contrasenia: String, repetir: String) {
        viewModel.abrirRegistro()
        viewModel.registroUsuarioChanged(usuario)
        viewModel.registroAliasChanged(alias)
        viewModel.registroContraseniaChanged(contrasenia)
        viewModel.registroRepetirChanged(repetir)
    }

    "con el formulario vacío, cada campo obligatorio muestra su error" {
        val viewModel = viewModelCrearCuenta()
        llenarFormulario(viewModel, "", "", "", "")
        viewModel.enviarRegistro()

        val registro = viewModel.state.value.registro!!
        registro.errorUsuario shouldBe "Ingresa un usuario"
        registro.errorAlias shouldBe "Ingresa cómo quieres que te llamen"
        registro.errorContrasenia shouldBe "Ingresa una contraseña"
        registro.errorRepetir shouldBe "Repite la contraseña"
    }

    "un usuario con espacios o corto, y contraseñas cortas o distintas, muestran su error" {
        val viewModel = viewModelCrearCuenta()
        llenarFormulario(viewModel, "ana p", "Ana", "abc", "abd")
        viewModel.enviarRegistro()

        val registro = viewModel.state.value.registro!!
        registro.errorUsuario shouldBe "El usuario no puede tener espacios"
        registro.errorContrasenia shouldBe "Debe tener al menos 4 caracteres"
        registro.errorRepetir shouldBe "Las contraseñas no coinciden"

        llenarFormulario(viewModel, "ana", "Ana", "abcd", "abcd")
        viewModel.enviarRegistro()
        viewModel.state.value.registro!!.errorUsuario shouldBe "Debe tener al menos 4 caracteres"
    }

    "un alias sin letras y textos más largos que los que acepta la API muestran su error" {
        val viewModel = viewModelCrearCuenta()
        llenarFormulario(viewModel, "u".repeat(51), "...", "x".repeat(31), "x".repeat(31))
        viewModel.enviarRegistro()

        val registro = viewModel.state.value.registro!!
        registro.errorUsuario shouldBe "Puede tener hasta 50 caracteres"
        registro.errorAlias shouldBe "Debe tener al menos 4 letras"
        registro.errorContrasenia shouldBe "Puede tener hasta 30 caracteres"
    }

    "con datos correctos, la solicitud se envía a la API y aparece el aviso" {
        val solicitudes = mockk<SolicitudRepository>()
        coEvery { solicitudes.crearCuenta("profe.ana", "Sol.33", "Profe Ana", null, null) } returns
                SolicitudCuentaResponse(1, "profe.ana", "Profe Ana", null, null, null, null, "pendiente", "")
        val viewModel = viewModelCrearCuenta(solicitudesPrueba = solicitudes)
        llenarFormulario(viewModel, "profe.ana", " Profe Ana ", "Sol.33", "Sol.33")
        viewModel.enviarRegistro()

        viewModel.state.value.registro shouldBe null
        viewModel.state.value.cuentaSolicitada shouldBe true

        viewModel.cerrarAvisoCuenta()
        viewModel.state.value.cuentaSolicitada shouldBe false
    }

    "un usuario repetido (409) se marca en Usuario; error 500 y sin conexión van al aviso del servidor" {
        val solicitudes = mockk<SolicitudRepository>()
        val viewModel = viewModelCrearCuenta(solicitudesPrueba = solicitudes)
        llenarFormulario(viewModel, "docente", "Docente", "1234", "1234")

        coEvery { solicitudes.crearCuenta(any(), any(), any(), any(), any()) } throws respuestaConError(409)
        viewModel.enviarRegistro()
        viewModel.state.value.registro!!.errorUsuario shouldBe "Ese usuario ya existe"

        coEvery { solicitudes.crearCuenta(any(), any(), any(), any(), any()) } throws respuestaConError(500)
        viewModel.enviarRegistro()
        viewModel.state.value.registro!!.errorServidor shouldBe "El servidor tuvo un problema (error 500). Inténtalo de nuevo."

        coEvery { solicitudes.crearCuenta(any(), any(), any(), any(), any()) } throws IOException("Sin conexión")
        viewModel.enviarRegistro()
        viewModel.state.value.registro!!.errorServidor shouldBe "No hay conexión con el servidor. Inténtalo de nuevo."

        viewModel.registroAliasChanged("Docentes")
        viewModel.state.value.registro!!.errorServidor shouldBe null

        viewModel.cerrarRegistro()
        viewModel.state.value.registro shouldBe null
    }

    "un nombre sin curso o un curso sin nombre muestran su error; con los dos se envía la ficha" {
        val solicitudes = mockk<SolicitudRepository>()
        coEvery { solicitudes.crearCuenta("ana.perez", "Sol.33", "Anita", "Ana Pérez", "2.º básico") } returns
                SolicitudCuentaResponse(1, "ana.perez", "Anita", "Ana Pérez", "2.º básico", null, null, "pendiente", "")
        val viewModel = viewModelCrearCuenta(solicitudesPrueba = solicitudes)
        llenarFormulario(viewModel, "ana.perez", "Anita", "Sol.33", "Sol.33")

        viewModel.registroNombreChanged("Ana Pérez")
        viewModel.enviarRegistro()
        viewModel.state.value.registro!!.errorCurso shouldBe "Elige tu curso o borra el nombre"

        viewModel.registroNombreChanged("")
        viewModel.registroCursoChanged("2.º básico")
        viewModel.enviarRegistro()
        viewModel.state.value.registro!!.errorNombre shouldBe "Escribe tu nombre o elige «Sin curso»"

        viewModel.registroNombreChanged(" Ana Pérez ")
        viewModel.enviarRegistro()
        viewModel.state.value.cuentaSolicitada shouldBe true
        coVerify { solicitudes.crearCuenta("ana.perez", "Sol.33", "Anita", "Ana Pérez", "2.º básico") }
    }

    "si la cuenta espera la aprobación (409), el login avisa y no busca en Room" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        val api = mockk<UsuarioRepository>()
        coEvery { api.ingresar(any(), any()) } throws respuestaConError(409)
        val viewModel = viewModelCrearCuenta(usuarioDaoPrueba = usuarioDao, apiPrueba = api)
        viewModel.usuarioChanged("profe.ana")
        viewModel.contraseniaChanged("Sol.33")
        viewModel.ingresar()

        viewModel.state.value.errores.contrasenia shouldBe "Tu cuenta espera la aprobación del administrador"
        coVerify(exactly = 0) { usuarioDao.buscar(any(), any()) }
    }

    "si el servidor falla (500) al ingresar, el login revisa Room" {
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { usuarioDao.buscar(any(), any()) } returns null
        val api = mockk<UsuarioRepository>()
        coEvery { api.ingresar(any(), any()) } throws respuestaConError(500)
        val viewModel = viewModelCrearCuenta(usuarioDaoPrueba = usuarioDao, apiPrueba = api)
        viewModel.usuarioChanged("docente")
        viewModel.contraseniaChanged("1234")
        viewModel.ingresar()

        coVerify { usuarioDao.buscar("docente", "1234") }
        viewModel.state.value.errores.contrasenia shouldBe "Usuario o contraseña incorrectos"
    }
})