package com.example.mpaz_real_real.viewmodel

import android.app.Application
import com.example.mpaz_real_real.data.local.dao.AsignacionDao
import com.example.mpaz_real_real.data.local.dao.UsuarioDao
import com.example.mpaz_real_real.data.model.SolicitudCuentaResponse
import com.example.mpaz_real_real.model.AdministradorUiState
import com.example.mpaz_real_real.model.Estudiante
import com.example.mpaz_real_real.repository.SolicitudRepository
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

private fun viewModelCuentasNuevas(
    solicitudesPrueba: SolicitudRepository,
    asignacionDaoPrueba: AsignacionDao = mockk(relaxed = true)
): LoginViewModel =
    object : LoginViewModel(mockk<Application>(relaxed = true)) {
        override val usuarioDao: UsuarioDao get() = mockk(relaxed = true)
        override val solicitudRepository get() = solicitudesPrueba
        override val asignacionDao get() = asignacionDaoPrueba
    }

private fun respuestaConError(codigo: Int) =
    HttpException(Response.error<Any>(codigo, ResponseBody.create(null, "{}")))

@OptIn(ExperimentalCoroutinesApi::class)
class CuentasNuevasTest : StringSpec({
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val ana = SolicitudCuentaResponse(1, "ana.perez", "Anita", "Ana Pérez", "2.º básico", null, null, "pendiente", "")
    val luis = SolicitudCuentaResponse(2, "profe.luis", "Profe Luis", null, null, null, null, "pendiente", "")

    "las cuentas nuevas se cargan desde la API, y sin conexión se mantiene la lista con un aviso" {
        val solicitudes = mockk<SolicitudRepository>()
        coEvery { solicitudes.obtenerCuentas() } returns listOf(ana, luis)
        val viewModel = viewModelCuentasNuevas(solicitudes)
        viewModel.cargarCuentas()
        viewModel.state.value.administrador.cuentas.size shouldBe 2

        coEvery { solicitudes.obtenerCuentas() } throws IOException("Sin conexión")
        viewModel.cargarCuentas()
        viewModel.state.value.administrador.cuentas.size shouldBe 2
        viewModel.state.value.administrador.mensajeError shouldBe "No hay conexión con el servidor. Revisa que la API esté encendida."
    }

    "sin rol elegido no se puede aceptar, y el error queda en esa cuenta" {
        val solicitudes = mockk<SolicitudRepository>()
        val viewModel = viewModelCuentasNuevas(solicitudes)
        viewModel.validarRol(ana) shouldBe false
        viewModel.state.value.administrador.cuentaSinRol shouldBe 1

        viewModel.aceptarCuenta(ana)
        coVerify(exactly = 0) { solicitudes.aceptarCuenta(any(), any()) }

        viewModel.elegirRol(ana, "Docente")
        viewModel.state.value.administrador.cuentaSinRol shouldBe null
        viewModel.state.value.administrador.rolesElegidos shouldBe mapOf(1 to "Docente")
        viewModel.validarRol(ana) shouldBe true

        viewModel.validarRol(luis) shouldBe false
        viewModel.state.value.administrador.cuentaSinRol shouldBe 2

        viewModel.elegirRol(ana, "Estudiante")
        viewModel.state.value.administrador.rolesElegidos shouldBe mapOf(1 to "Estudiante")
    }

    "al aceptar como estudiante, su ficha se guarda en Room y la lista se actualiza" {
        val solicitudes = mockk<SolicitudRepository>()
        val asignacionDao = mockk<AsignacionDao>(relaxed = true)
        coEvery { solicitudes.aceptarCuenta(1, "estudiante") } returns
                ana.copy(tipoUsuario = "estudiante", codigoEstudiante = "EST-007", estado = "aceptada")
        coEvery { solicitudes.obtenerCuentas() } returns listOf(luis)
        val viewModel = viewModelCuentasNuevas(solicitudes, asignacionDao)
        viewModel.elegirRol(ana, "Estudiante")
        viewModel.aceptarCuenta(ana)

        coVerify { asignacionDao.insertarEstudiante(Estudiante(codigo = "EST-007", nombre = "Ana Pérez", usuario = "ana.perez", curso = "2.º básico")) }
        viewModel.state.value.administrador.mensajeExito shouldBe "Se creó la cuenta de ana.perez como estudiante."
        viewModel.state.value.administrador.cuentas shouldBe listOf(luis)
    }

    "al aceptar como docente no se toca Room; si Room falla con un estudiante, el aviso lo dice" {
        val solicitudes = mockk<SolicitudRepository>()
        val asignacionDao = mockk<AsignacionDao>(relaxed = true)
        coEvery { solicitudes.aceptarCuenta(2, "docente") } returns luis.copy(tipoUsuario = "docente", estado = "aceptada")
        coEvery { solicitudes.obtenerCuentas() } returns emptyList()
        val viewModel = viewModelCuentasNuevas(solicitudes, asignacionDao)
        viewModel.elegirRol(luis, "Docente")
        viewModel.aceptarCuenta(luis)
        coVerify(exactly = 0) { asignacionDao.insertarEstudiante(any()) }
        viewModel.state.value.administrador.mensajeExito shouldBe "Se creó la cuenta de profe.luis como docente."

        coEvery { solicitudes.aceptarCuenta(1, "estudiante") } returns ana.copy(codigoEstudiante = "EST-007")
        coEvery { asignacionDao.insertarEstudiante(any()) } throws IllegalStateException("Ya existe")
        viewModel.cerrarMensajeAdministrador()
        viewModel.elegirRol(ana, "Estudiante")
        viewModel.aceptarCuenta(ana)
        viewModel.state.value.administrador.mensajeExito shouldBe "Se creó la cuenta de ana.perez como estudiante. Pero su ficha no quedó guardada en este equipo."
    }

    "los errores al aceptar o rechazar se avisan, y rechazar borra la solicitud" {
        val solicitudes = mockk<SolicitudRepository>()
        coEvery { solicitudes.obtenerCuentas() } returns emptyList()
        val viewModel = viewModelCuentasNuevas(solicitudes)

        coEvery { solicitudes.aceptarCuenta(any(), any()) } throws respuestaConError(409)
        viewModel.elegirRol(ana, "Estudiante")
        viewModel.aceptarCuenta(ana)
        viewModel.state.value.administrador.mensajeError shouldBe "No se pudo crear la cuenta (error 409). Puede que ya haya sido revisada."

        coEvery { solicitudes.rechazarCuenta(any()) } throws IOException("Sin conexión")
        viewModel.rechazarCuenta(ana)
        viewModel.state.value.administrador.mensajeError shouldBe "No se pudo rechazar. Revisa la conexión e inténtalo de nuevo."

        coEvery { solicitudes.rechazarCuenta(1) } throws respuestaConError(404)
        viewModel.rechazarCuenta(ana)
        viewModel.state.value.administrador.mensajeError shouldBe "Esta solicitud ya había sido revisada."

        coEvery { solicitudes.rechazarCuenta(1) } returns Unit
        viewModel.rechazarCuenta(ana)
        coVerify { solicitudes.rechazarCuenta(1) }
        viewModel.state.value.administrador.mensajeExito shouldBe "Se rechazó la cuenta de ana.perez y se borró su solicitud."
    }

    "los roles que se ofrecen y el error de rol salen del estado del administrador" {
        val estado = AdministradorUiState(cuentaSinRol = 2)
        estado.rolesPara(ana) shouldBe listOf("Estudiante", "Docente", "Asistente")
        estado.rolesPara(luis) shouldBe listOf("Docente", "Asistente")
        estado.errorRol(ana) shouldBe null
        estado.errorRol(luis) shouldBe "Elige un rol"
    }
})