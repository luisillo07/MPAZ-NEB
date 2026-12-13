package com.example.mpaz_real_real.viewmodel

import android.app.Application
import com.example.mpaz_real_real.data.local.dao.UsuarioDao
import com.example.mpaz_real_real.data.local.entity.UsuarioEntity
import com.example.mpaz_real_real.data.model.UsuarioResponse
import com.example.mpaz_real_real.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private fun viewModelMiPerfil(
    apiPrueba: UsuarioRepository = mockk(relaxed = true),
    usuarioDaoPrueba: UsuarioDao = mockk(relaxed = true)
): LoginViewModel =
    object : LoginViewModel(mockk<Application>(relaxed = true)) {
        override val usuarioDao get() = usuarioDaoPrueba
        override val usuarioRepository get() = apiPrueba
    }

private fun respuestaConError(codigo: Int) =
    HttpException(Response.error<Any>(codigo, ResponseBody.create(null, "{}")))

@OptIn(ExperimentalCoroutinesApi::class)
class MiPerfilTest : StringSpec({
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun llenarPerfil(viewModel: LoginViewModel, alias: String, actual: String, nueva: String = "", repetir: String = "") {
        viewModel.perfilAliasChanged(alias)
        viewModel.perfilActualChanged(actual)
        viewModel.perfilNuevaChanged(nueva)
        viewModel.perfilRepetirChanged(repetir)
    }

    "al ingresar se guardan el tipo y el alias de la sesión, y se conservan tras vaciar el formulario" {
        val reloj = StandardTestDispatcher()
        Dispatchers.setMain(reloj)
        runTest(reloj) {
            val api = mockk<UsuarioRepository>()
            coEvery { api.ingresar("docente", "1234") } returns UsuarioResponse("docente", "docente", "Profe Ana")
            val viewModel = viewModelMiPerfil(apiPrueba = api)
            viewModel.usuarioChanged("docente")
            viewModel.contraseniaChanged("1234")
            viewModel.ingresar()
            advanceUntilIdle()

            viewModel.state.value.usuarioSesion shouldBe "docente"
            viewModel.state.value.tipoSesion shouldBe "docente"
            viewModel.state.value.aliasSesion shouldBe "Profe Ana"

            viewModel.abrirPerfil()
            viewModel.state.value.perfil.alias shouldBe "Profe Ana"
        }
    }

    "el alias y la contraseña actual son obligatorios; la nueva es opcional, pero debe coincidir" {
        val viewModel = viewModelMiPerfil()
        viewModel.validarPerfil() shouldBe false
        viewModel.state.value.perfil.errorAlias shouldBe "Ingresa cómo quieres que te llamen"
        viewModel.state.value.perfil.errorActual shouldBe "Ingresa tu contraseña actual"

        llenarPerfil(viewModel, "Anita", "1234")
        viewModel.validarPerfil() shouldBe true

        viewModel.perfilNuevaChanged("abc")
        viewModel.validarPerfil() shouldBe false
        viewModel.state.value.perfil.errorNueva shouldBe "Debe tener al menos 4 caracteres"
        viewModel.state.value.perfil.errorRepetir shouldBe "Las contraseñas no coinciden"

        viewModel.perfilNuevaChanged("abcd")
        viewModel.perfilRepetirChanged("abcd")
        viewModel.validarPerfil() shouldBe true
    }

    "el alias necesita 4 letras y hasta 50 caracteres; la contraseña nueva, hasta 30" {
        val viewModel = viewModelMiPerfil()
        viewModel.perfilActualChanged("1234")

        viewModel.perfilAliasChanged(".")
        viewModel.validarPerfil() shouldBe false
        viewModel.state.value.perfil.errorAlias shouldBe "Debe tener al menos 4 letras"

        viewModel.perfilAliasChanged("A.b.c 12")
        viewModel.validarPerfil() shouldBe false

        viewModel.perfilAliasChanged("Tía Ñuñoa")
        viewModel.validarPerfil() shouldBe true

        viewModel.perfilAliasChanged("a".repeat(51))
        viewModel.validarPerfil() shouldBe false
        viewModel.state.value.perfil.errorAlias shouldBe "Puede tener hasta 50 caracteres"

        llenarPerfil(viewModel, "Anita", "1234", "x".repeat(31), "x".repeat(31))
        viewModel.validarPerfil() shouldBe false
        viewModel.state.value.perfil.errorNueva shouldBe "Puede tener hasta 30 caracteres"
    }

    "con contraseña nueva se guarda en la API y en Room; sin contraseña nueva, Room no se toca" {
        val api = mockk<UsuarioRepository>()
        val usuarioDao = mockk<UsuarioDao>(relaxed = true)
        coEvery { api.actualizarPerfil(any(), "1234", "Anita", "Sol.33") } returns UsuarioResponse("", "docente", "Anita")
        coEvery { api.actualizarPerfil(any(), "Sol.33", "Profe Anita", null) } returns UsuarioResponse("", "docente", "Profe Anita")
        val viewModel = viewModelMiPerfil(api, usuarioDao)

        llenarPerfil(viewModel, "Anita", "1234", "Sol.33", "Sol.33")
        viewModel.guardarPerfil()
        coVerify { usuarioDao.insertar(UsuarioEntity(usuario = "", contrasenia = "Sol.33", tipoUsuario = "docente")) }
        viewModel.state.value.perfil.guardado shouldBe true
        viewModel.state.value.perfil.contraseniaActual shouldBe ""
        viewModel.state.value.aliasSesion shouldBe "Anita"

        viewModel.cerrarAvisoPerfil()
        viewModel.state.value.perfil.guardado shouldBe false

        llenarPerfil(viewModel, "Profe Anita", "Sol.33")
        viewModel.guardarPerfil()
        coVerify(exactly = 1) { usuarioDao.insertar(match { it.usuario == "" }) }
        viewModel.state.value.aliasSesion shouldBe "Profe Anita"
    }

    "si la contraseña actual es incorrecta (409), el error sale en ese campo; otros errores van al aviso" {
        val api = mockk<UsuarioRepository>()
        val viewModel = viewModelMiPerfil(apiPrueba = api)
        llenarPerfil(viewModel, "Anita", "mala")

        coEvery { api.actualizarPerfil(any(), any(), any(), any()) } throws respuestaConError(409)
        viewModel.guardarPerfil()
        viewModel.state.value.perfil.errorActual shouldBe "La contraseña actual no es correcta"

        coEvery { api.actualizarPerfil(any(), any(), any(), any()) } throws respuestaConError(500)
        viewModel.guardarPerfil()
        viewModel.state.value.perfil.errorServidor shouldBe "El servidor tuvo un problema (error 500). Inténtalo de nuevo."

        coEvery { api.actualizarPerfil(any(), any(), any(), any()) } throws IOException("Sin conexión")
        viewModel.guardarPerfil()
        viewModel.state.value.perfil.errorServidor shouldBe "No hay conexión con el servidor. Inténtalo de nuevo."
        viewModel.state.value.perfil.guardado shouldBe false
    }

    "si la API guarda pero Room falla, avisa que la contraseña no quedó en este equipo" {
        val api = mockk<UsuarioRepository>()
        val usuarioDao = mockk<UsuarioDao>()
        coEvery { api.actualizarPerfil(any(), "1234", "Anita", "Sol.33") } returns UsuarioResponse("", "docente", "Anita")
        coEvery { usuarioDao.insertar(any()) } throws IllegalStateException("Disco lleno")
        val viewModel = viewModelMiPerfil(api, usuarioDao)

        llenarPerfil(viewModel, "Anita", "1234", "Sol.33", "Sol.33")
        viewModel.guardarPerfil()
        viewModel.state.value.perfil.guardado shouldBe true
        viewModel.state.value.perfil.errorServidor shouldBe "Se guardó en el servidor, pero no en este equipo. Sin conexión, entra con tu contraseña anterior."

        viewModel.perfilAliasChanged("Anita B")
        viewModel.state.value.perfil.errorServidor shouldBe null
    }

    "un guardado correcto borra el aviso de un intento anterior sin conexión" {
        val api = mockk<UsuarioRepository>()
        val viewModel = viewModelMiPerfil(apiPrueba = api)
        llenarPerfil(viewModel, "Anita", "1234")

        coEvery { api.actualizarPerfil(any(), any(), any(), any()) } throws IOException("Sin conexión")
        viewModel.guardarPerfil()
        viewModel.state.value.perfil.errorServidor shouldBe "No hay conexión con el servidor. Inténtalo de nuevo."

        coEvery { api.actualizarPerfil(any(), any(), any(), any()) } returns UsuarioResponse("", "docente", "Anita")
        viewModel.guardarPerfil()
        viewModel.state.value.perfil.guardado shouldBe true
        viewModel.state.value.perfil.errorServidor shouldBe null
    }
})