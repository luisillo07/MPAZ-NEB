package com.example.mpaz_real_real.model

import com.example.mpaz_real_real.data.local.actividadesIniciales
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ActividadUiStateTest : StringSpec({
    val actividad = actividadesIniciales.first { it.codigo == "LEC-001" }
    val preguntas = listOf(Pregunta(correcta = 0), Pregunta(correcta = 1), Pregunta(correcta = 2))

    "con 1 intento usado de 2, todavía quedan intentos" {
        val estado = ActividadUiState(actividad = actividad, intentosUsados = 1)
        estado.quedanIntentos shouldBe true
    }

    "con 2 intentos usados de 2, ya no quedan intentos" {
        val estado = ActividadUiState(actividad = actividad, intentosUsados = 2)
        estado.quedanIntentos shouldBe false
    }

    "sin actividad cargada, no quedan intentos" {
        val estado = ActividadUiState()
        estado.quedanIntentos shouldBe false
    }

    "respondidas debe contar solo las preguntas con alternativa elegida" {
        val estado = ActividadUiState(respuestas = listOf(0, null, 2, null))
        estado.respondidas shouldBe 2
    }

    "en la cuarta de cuatro preguntas, es la última pregunta" {
        val estado = ActividadUiState(respuestas = listOf(0, 1, 2, null), indicePregunta = 3)
        estado.esUltimaPregunta shouldBe true
    }

    "en la tercera de cuatro retroalimentaciones, todavía no es la última" {
        val estado = ActividadUiState(respuestas = listOf(0, 1, 2, 1), indiceRetroalimentacion = 2)
        estado.esUltimaRetroalimentacion shouldBe false
    }

    "aciertos, errores y sin responder salen del estado" {
        val estado = ActividadUiState(actividad = actividad, preguntas = preguntas, respuestas = listOf(0, 0, null))
        estado.resultadosPorPregunta shouldBe listOf(true, false, null)
        estado.aciertos shouldBe 1
        estado.errores shouldBe 1
        estado.sinResponder shouldBe 1
        estado.esCorrecta(0) shouldBe true
        estado.esCorrecta(1) shouldBe false
        estado.esCorrecta(2) shouldBe false
        estado.esCorrecta(9) shouldBe false
    }

    "los intentos restantes nunca bajan de cero" {
        ActividadUiState(actividad = actividad, intentosUsados = 1).intentosRestantes shouldBe 1
        ActividadUiState(actividad = actividad, intentosUsados = 1).quedanIntentos shouldBe true
        ActividadUiState(actividad = actividad, intentosUsados = 2).quedanIntentos shouldBe false
        ActividadUiState(actividad = actividad, intentosUsados = 5).intentosRestantes shouldBe 0
    }

    "por hacer cuenta las asignadas con intentos" {
        val asignacion = Asignacion("1", "EST-001", actividad.codigo, "asistente1", "", "pendiente", 0L, 30, null, false, "")
        val conIntentos = ActividadAsignada(asignacion, actividad, 1)
        val sinIntentos = ActividadAsignada(asignacion, actividad, 2)
        conIntentos.quedanIntentos shouldBe true
        sinIntentos.quedanIntentos shouldBe false
        ActividadUiState(misActividades = listOf(conIntentos, sinIntentos)).porHacer shouldBe 1
    }
})