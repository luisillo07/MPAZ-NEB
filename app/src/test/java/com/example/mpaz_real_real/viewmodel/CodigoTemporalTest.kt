package com.example.mpaz_real_real.viewmodel

import android.app.Application
import com.example.mpaz_real_real.data.local.actividadesIniciales
import com.example.mpaz_real_real.data.local.dao.ActividadDao
import com.example.mpaz_real_real.data.local.dao.AsignacionDao
import com.example.mpaz_real_real.data.local.dao.ResultadoDao
import com.example.mpaz_real_real.model.Asignacion
import com.example.mpaz_real_real.model.Estudiante
import com.example.mpaz_real_real.repository.PokemonRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class MocksCodigo {
    val resultadoDao = mockk<ResultadoDao>(relaxed = true)
    val actividadDao = mockk<ActividadDao>(relaxed = true)
    val asignacionDao = mockk<AsignacionDao>(relaxed = true)
    val pokemonRepository = mockk<PokemonRepository>()

    init {
        every { resultadoDao.obtenerResultados() } returns flowOf(emptyList())
        every { actividadDao.observarDisponibles() } returns flowOf(emptyList())
        coEvery { asignacionDao.buscarEstudianteDeUsuario("estudiante1") } returns Estudiante("EST-001", "Estudiante ficticio 1", "estudiante1")
        coEvery { asignacionDao.buscarAsignacion("123456") } returns asignacionDePrueba()
        coEvery { actividadDao.buscar("LEC-001") } returns actividadesIniciales.first { it.codigo == "LEC-001" }
        coEvery { resultadoDao.contarIntentos("123456") } returns 0
        coEvery { asignacionDao.buscarAsignacionesDeEstudiante("EST-001") } returns listOf(
            asignacionDePrueba(),
            asignacionDePrueba(estado = "finalizada").copy(codigoTemporal = "654321")
        )
        coEvery { actividadDao.buscar("LEC-002") } returns actividadesIniciales.first { it.codigo == "LEC-002" }
    }
}

fun asignacionDePrueba(estudiante: String = "EST-001", estado: String = "pendiente", limite: Long = System.currentTimeMillis() + 3_600_000) =
    Asignacion("123456", estudiante, "LEC-001", "asistente1", "", estado, limite, 45, null, false, "")

fun codigoViewModelDePrueba(m: MocksCodigo): ActividadViewModel =
    object : ActividadViewModel(mockk<Application>(relaxed = true)) {
        override val resultadoDao get() = m.resultadoDao
        override val actividadDao get() = m.actividadDao
        override val asignacionDao get() = m.asignacionDao
        override val pokemonRepository get() = m.pokemonRepository
    }

@OptIn(ExperimentalCoroutinesApi::class)
class CodigoTemporalTest : StringSpec({
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "al entrar a Mis actividades se carga el nombre y se limpia el código" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.onCodigoChange("12")
        viewModel.cargarEstudiante("estudiante1")
        viewModel.estado.value.nombreEstudiante shouldBe "Estudiante ficticio 1"
        viewModel.estado.value.codigoTemporal shouldBe ""
    }
    "si es el mismo estudiante, como al girar la pantalla, el código se mantiene" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.cargarEstudiante("estudiante1")
        viewModel.onCodigoChange("100")
        viewModel.cargarEstudiante("estudiante1")
        viewModel.estado.value.codigoTemporal shouldBe "100"
        viewModel.estado.value.nombreEstudiante shouldBe "Estudiante ficticio 1"
    }
    "si el mismo estudiante vuelve a entrar, la lista se vuelve a leer de Room" {
        val m = MocksCodigo()
        val viewModel = codigoViewModelDePrueba(m)
        coEvery { m.asignacionDao.buscarAsignacionesDeEstudiante("EST-001") } returns emptyList()
        viewModel.cargarEstudiante("estudiante1")
        viewModel.estado.value.misActividades.size shouldBe 0
        coEvery { m.asignacionDao.buscarAsignacionesDeEstudiante("EST-001") } returns listOf(asignacionDePrueba())
        viewModel.cargarEstudiante("estudiante1")
        viewModel.estado.value.misActividades.size shouldBe 1
    }
    "si entra otro estudiante, el código se limpia" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.cargarEstudiante("estudiante1")
        viewModel.onCodigoChange("100")
        viewModel.cargarEstudiante("estudiante2")
        viewModel.estado.value.codigoTemporal shouldBe ""
        viewModel.estado.value.usuarioEstudiante shouldBe "estudiante2"
    }
    "la lista muestra solo las asignaciones vigentes del estudiante" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.cargarEstudiante("estudiante1")
        val lista = viewModel.estado.value.misActividades
        lista.size shouldBe 1
        lista[0].asignacion.codigoTemporal shouldBe "123456"
        lista[0].actividad.codigo shouldBe "LEC-001"
        viewModel.estado.value.porHacer shouldBe 1
    }
    "una asignación vencida no aparece en la lista" {
        val m = MocksCodigo()
        coEvery { m.asignacionDao.buscarAsignacionesDeEstudiante("EST-001") } returns listOf(asignacionDePrueba(limite = 1L))
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.cargarEstudiante("estudiante1")
        viewModel.estado.value.misActividades.size shouldBe 0
        viewModel.estado.value.porHacer shouldBe 0
    }
    "Comenzar en una tarjeta pasa por la misma validación del código" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.cargarEstudiante("estudiante1")
        viewModel.onElegirAsignacion("123456", "estudiante1")
        viewModel.estado.value.codigoTemporal shouldBe "123456"
        viewModel.estado.value.errorCodigo shouldBe null
        viewModel.estado.value.actividadConfirmada?.codigo shouldBe "LEC-001"
    }
    "Comenzar en una asignación finalizada muestra el mensaje" {
        val m = MocksCodigo()
        coEvery { m.asignacionDao.buscarAsignacion("654321") } returns asignacionDePrueba(estado = "finalizada").copy(codigoTemporal = "654321")
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onElegirAsignacion("654321", "estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Esa actividad ya fue terminada."
        viewModel.estado.value.actividadConfirmada shouldBe null
    }
    "solo acepta hasta 6 números" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.onCodigoChange("12a")
        viewModel.estado.value.codigoTemporal shouldBe ""
        viewModel.onCodigoChange("1234567")
        viewModel.estado.value.codigoTemporal shouldBe ""
        viewModel.onCodigoChange("123")
        viewModel.estado.value.codigoTemporal shouldBe "123"
    }
    "sin código pide escribirlo" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Escribe tu código."
    }
    "un código corto avisa que son 6 números y al escribir se borra el error" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.onCodigoChange("12")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "El código tiene 6 números."
        viewModel.onCodigoChange("123")
        viewModel.estado.value.errorCodigo shouldBe null
    }
    "un código que no existe" {
        val m = MocksCodigo()
        coEvery { m.asignacionDao.buscarAsignacion("999999") } returns null
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onCodigoChange("999999")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Ese código no existe."
    }
    "un código de otro estudiante" {
        val m = MocksCodigo()
        coEvery { m.asignacionDao.buscarAsignacion("123456") } returns asignacionDePrueba(estudiante = "EST-003")
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Ese código no es tuyo."
    }
    "una asignación finalizada" {
        val m = MocksCodigo()
        coEvery { m.asignacionDao.buscarAsignacion("123456") } returns asignacionDePrueba(estado = "finalizada")
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Esa actividad ya fue terminada."
    }
    "una asignación vencida" {
        val m = MocksCodigo()
        coEvery { m.asignacionDao.buscarAsignacion("123456") } returns asignacionDePrueba(limite = 0)
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "El plazo de esa actividad terminó."
    }
    "una actividad que no está disponible" {
        val m = MocksCodigo()
        coEvery { m.actividadDao.buscar("LEC-001") } returns actividadesIniciales.first { it.codigo == "LEC-001" }.copy(estado = "borrador")
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Esa actividad no está disponible."
    }
    "sin intentos" {
        val m = MocksCodigo()
        coEvery { m.resultadoDao.contarIntentos("123456") } returns 2
        val viewModel = codigoViewModelDePrueba(m)
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe "Ya usaste todos los intentos de esa actividad."
    }
    "un código correcto deja la actividad confirmada y cancelar la quita" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.estado.value.errorCodigo shouldBe null
        viewModel.estado.value.actividadConfirmada?.codigo shouldBe "LEC-001"
        viewModel.onCancelarCodigo()
        viewModel.estado.value.actividadConfirmada shouldBe null
    }
    "al cargar la actividad se limpia el código" {
        val viewModel = codigoViewModelDePrueba(MocksCodigo())
        viewModel.onCodigoChange("123456")
        viewModel.onValidarCodigo("estudiante1")
        viewModel.cargarActividad("123456")
        viewModel.estado.value.codigoTemporal shouldBe ""
        viewModel.estado.value.actividadConfirmada shouldBe null
    }
})