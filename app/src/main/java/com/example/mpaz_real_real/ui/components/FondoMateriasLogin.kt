package com.example.mpaz_real_real.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.mpaz_real_real.ui.theme.AzulCabecera
import com.example.mpaz_real_real.ui.theme.CampoLogin
import com.example.mpaz_real_real.ui.theme.RojoCabecera
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.graphics.Canvas as LienzoGrafico

// Qué se dibuja en cada figura.
private enum class TipoFigura { TEXTO, CIRCULO, TRIANGULO, CUADRADO }

// Una figura decorativa. Todas las medidas son proporciones de la pantalla, así el
// dibujo se adapta solo a celulares, tablets y pantallas giradas.
private class Figura(
    val tipo: TipoFigura,
    val x: Float,        // distancia a la esquina, como fracción del ANCHO visible
    val y: Float,        // distancia a la esquina, como fracción del ALTO visible
    val tamano: Float,   // fracción de la medida más pequeña de la pantalla
    val giro: Float,     // grados que se inclina la figura
    val texto: String = ""
)

// Una figura ya dibujada (con su sombra, su borde blanco y su relleno) dentro de una
// imagen cuadrada, junto con el tamaño que tenía la figura original.
private class FiguraDibujada(val imagen: ImageBitmap, val lado: Float)

// Figuras de Matemática (se dibujan en azul).
private val figurasMatematica = listOf(
    Figura(TipoFigura.TEXTO, 0.07f, 0.035f, 0.12f, -12f, "+"),
    Figura(TipoFigura.TEXTO, 0.26f, 0.050f, 0.13f, 10f, "7"),
    Figura(TipoFigura.TEXTO, 0.43f, 0.030f, 0.11f, -6f, "÷"),
    Figura(TipoFigura.TRIANGULO, 0.12f, 0.120f, 0.12f, 8f),
    Figura(TipoFigura.CIRCULO, 0.40f, 0.115f, 0.10f, 0f),
    Figura(TipoFigura.TEXTO, 0.30f, 0.190f, 0.12f, -8f, "×"),
    Figura(TipoFigura.CUADRADO, 0.06f, 0.205f, 0.09f, 14f),
    Figura(TipoFigura.TEXTO, 0.19f, 0.245f, 0.11f, 6f, "π")
)

// Figuras de Lenguaje (se dibujan en rojo).
private val figurasLenguaje = listOf(
    Figura(TipoFigura.TEXTO, 0.07f, 0.040f, 0.13f, 10f, "A"),
    Figura(TipoFigura.TEXTO, 0.25f, 0.030f, 0.12f, -10f, "b"),
    Figura(TipoFigura.TEXTO, 0.38f, 0.100f, 0.12f, 8f, "ñ"),
    Figura(TipoFigura.TEXTO, 0.10f, 0.130f, 0.11f, -12f, "¿?"),
    Figura(TipoFigura.TEXTO, 0.28f, 0.170f, 0.12f, 12f, "C"),
    Figura(TipoFigura.TEXTO, 0.05f, 0.215f, 0.11f, -6f, "¡!"),
    Figura(TipoFigura.TEXTO, 0.20f, 0.240f, 0.12f, 8f, "a"),
    Figura(TipoFigura.TEXTO, 0.42f, 0.200f, 0.11f, -8f, "é")
)

/**
 * Fondo del login: gris claro con una esquina de color en cada punta de la pantalla.
 * Azul = Matemática (arriba-izquierda y abajo-derecha).
 * Rojo = Lenguaje (arriba-derecha y abajo-izquierda).
 * Cada esquina es un triángulo cuyo color se difumina hacia el gris, y sobre él flotan
 * figuras que se balancean muy despacio.
 */
@Composable
fun FondoMateriasLogin(modifier: Modifier = Modifier) {
    // Cada texto distinto (letra + tamaño) se mide una sola vez y se guarda en esta memoria.
    val medidor = rememberTextMeasurer(cacheSize = 64)

    // Barras del sistema (estado arriba, navegación abajo o al costado). Las manchas de
    // color llegan hasta el borde de la pantalla, pero las figuras se quedan dentro del
    // área visible para que ninguna barra las tape.
    val barras = WindowInsets.systemBars.asPaddingValues()
    val direccion = LocalLayoutDirection.current
    val barraIzquierda = barras.calculateLeftPadding(direccion)
    val barraDerecha = barras.calculateRightPadding(direccion)
    val barraArriba = barras.calculateTopPadding()
    val barraAbajo = barras.calculateBottomPadding()

    // Reloj de la animación: un número que sube de 0 a 1 cada 8 segundos y vuelve a empezar,
    // sin parar. Cada figura lo usa para balancearse. Si el usuario desactiva las
    // animaciones del sistema, Android detiene este reloj.
    val transicion = rememberInfiniteTransition(label = "balanceoFiguras")
    val fase = transicion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 8000, easing = LinearEasing)),
        label = "fase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CampoLogin)
            // drawWithCache separa el dibujo en dos partes:
            //  1) el bloque de afuera se ejecuta UNA vez (y otra vez solo si cambia el tamaño
            //     de la pantalla, por ejemplo al girarla): aquí se dibujan las figuras en
            //     imágenes, que es lo caro.
            //  2) onDrawBehind se ejecuta en CADA cuadro de la animación: solo mueve y gira
            //     esas imágenes ya hechas, que es muy barato.
            .drawWithCache {
                val areaVisible = Rect(
                    left = barraIzquierda.toPx(),
                    top = barraArriba.toPx(),
                    right = size.width - barraDerecha.toPx(),
                    bottom = size.height - barraAbajo.toPx()
                )

                // En horizontal el alto es poco: las figuras se hacen un 25% más pequeñas para
                // que no se pisen, se juntan un 30% más hacia su esquina para no quedar tras la
                // tarjeta y se separan un 50% más hacia abajo, donde hay lugar libre a los
                // lados de la tarjeta.
                val horizontal = areaVisible.width > areaVisible.height
                val escala = if (horizontal) 0.75f else 1f
                val escalaX = if (horizontal) 0.7f else 1f
                val escalaY = if (horizontal) 1.5f else 1f

                val dibujadasMatematica = figurasMatematica.map {
                    dibujarEnImagen(it, AzulCabecera, size.minDimension * it.tamano * escala, medidor, this, layoutDirection)
                }
                val dibujadasLenguaje = figurasLenguaje.map {
                    dibujarEnImagen(it, RojoCabecera, size.minDimension * it.tamano * escala, medidor, this, layoutDirection)
                }

                onDrawBehind {
                    // El valor se lee aquí, dentro del dibujo: así cada cuadro solo REDIBUJA
                    // el fondo y no vuelve a armar toda la pantalla.
                    val faseActual = fase.value

                    dibujarEsquina(figurasMatematica, dibujadasMatematica, AzulCabecera, derecha = false, abajo = false, area = areaVisible, escalaX = escalaX, escalaY = escalaY, fase = faseActual)
                    dibujarEsquina(figurasLenguaje, dibujadasLenguaje, RojoCabecera, derecha = true, abajo = false, area = areaVisible, escalaX = escalaX, escalaY = escalaY, fase = faseActual)
                    dibujarEsquina(figurasLenguaje, dibujadasLenguaje, RojoCabecera, derecha = false, abajo = true, area = areaVisible, escalaX = escalaX, escalaY = escalaY, fase = faseActual)
                    dibujarEsquina(figurasMatematica, dibujadasMatematica, AzulCabecera, derecha = true, abajo = true, area = areaVisible, escalaX = escalaX, escalaY = escalaY, fase = faseActual)
                }
            }
    )
}

// Dibuja UNA esquina: primero la mancha de color difuminada y encima sus figuras.
// Para las otras tres esquinas se reutiliza la misma lista "espejada" con derecha / abajo.
private fun DrawScope.dibujarEsquina(
    figuras: List<Figura>,
    dibujadas: List<FiguraDibujada>,
    colorBase: Color,
    derecha: Boolean,
    abajo: Boolean,
    area: Rect,
    escalaX: Float,
    escalaY: Float,
    fase: Float
) {
    val esquina = Offset(
        x = if (derecha) size.width else 0f,
        y = if (abajo) size.height else 0f
    )

    // 1) Mancha triangular difuminada. Es un triángulo con el ángulo recto en la esquina
    //    de la pantalla: un cateto va por el borde de arriba (o abajo) y mide el 60% del
    //    ancho, y el otro va por el borde lateral y mide el 40% del alto.
    //    El degradado sube en diagonal desde la esquina hacia la hipotenusa: empieza con
    //    el color fuerte y se vuelve transparente justo al llegar a ella, así se funde
    //    con el gris. Los pasos de color son los mismos que tenía la mancha circular.
    val catetoX = size.width * 0.60f
    val catetoY = size.height * 0.40f
    val sentidoX = if (derecha) -1f else 1f
    val sentidoY = if (abajo) -1f else 1f

    // Punto donde el degradado termina: sobre la perpendicular a la hipotenusa, de modo
    // que todos los puntos de la hipotenusa quedan exactamente en el 100% del degradado.
    val k = 1f / (1f / (catetoX * catetoX) + 1f / (catetoY * catetoY))
    val finDegradado = Offset(
        x = esquina.x + sentidoX * k / catetoX,
        y = esquina.y + sentidoY * k / catetoY
    )

    drawRect(
        brush = Brush.linearGradient(
            0.00f to colorBase.copy(alpha = 0.90f),
            0.35f to colorBase.copy(alpha = 0.65f),
            0.70f to colorBase.copy(alpha = 0.28f),
            1.00f to Color.Transparent,
            start = esquina,
            end = finDegradado
        ),
        topLeft = Offset(
            x = if (derecha) size.width - catetoX else 0f,
            y = if (abajo) size.height - catetoY else 0f
        ),
        size = Size(catetoX, catetoY)
    )

    // 2) Las figuras, ya dibujadas en imágenes, puestas en su lugar y balanceándose.
    figuras.forEachIndexed { indice, figura ->
        val imagen = dibujadas[indice].imagen
        val lado = dibujadas[indice].lado

        // Distancia desde el borde visible hasta el centro de la figura. El mínimo
        // (0.6 veces su tamaño) evita que quede cortada por el borde de la pantalla.
        val margen = lado * 0.6f
        val distanciaX = maxOf(figura.x * escalaX * area.width, margen)
        val distanciaY = maxOf(figura.y * escalaY * area.height, margen)

        // Balanceo: cada figura arranca en un punto distinto del ciclo (desfase), si no se
        // moverían todas igual y se vería rígido. Gira hasta 4° y se desplaza hasta 6 dp.
        val desfase = (figura.x * 17f + figura.y * 29f) % 1f +
                (if (derecha) 0.25f else 0f) + (if (abajo) 0.5f else 0f)
        val angulo = 2f * PI.toFloat() * (fase + desfase)
        val deriva = 6.dp.toPx()

        val centro = Offset(
            x = (if (derecha) area.right - distanciaX else area.left + distanciaX) + deriva * cos(angulo),
            y = (if (abajo) area.bottom - distanciaY else area.top + distanciaY) + deriva * sin(angulo)
        )

        rotate(degrees = figura.giro + 4f * sin(angulo), pivot = centro) {
            drawImage(
                image = imagen,
                topLeft = Offset(centro.x - imagen.width / 2f, centro.y - imagen.height / 2f)
            )
        }
    }
}

// Dibuja una figura con efecto 3D dentro de una imagen cuadrada y la devuelve.
// Se llama una vez por figura (no en cada cuadro de la animación).
private fun dibujarEnImagen(
    figura: Figura,
    colorBase: Color,
    lado: Float,
    medidor: TextMeasurer,
    densidad: Density,
    direccion: LayoutDirection
): FiguraDibujada {
    // La imagen es más grande que la figura para que quepan la sombra y el borde.
    val ladoImagen = (lado * 1.8f).toInt().coerceAtLeast(1)
    val imagen = ImageBitmap(ladoImagen, ladoImagen)
    val tamano = Size(ladoImagen.toFloat(), ladoImagen.toFloat())

    // CanvasDrawScope permite usar las mismas funciones de dibujo de siempre, pero
    // apuntando a la imagen en vez de a la pantalla.
    CanvasDrawScope().draw(densidad, direccion, LienzoGrafico(imagen), tamano) {
        dibujarFiguraConRelieve(figura, colorBase, lado, Offset(tamano.width / 2f, tamano.height / 2f), medidor)
    }
    return FiguraDibujada(imagen, lado)
}

// Dibuja la figura con efecto 3D. El color es el de la esquina pero más oscuro: se
// calcula mezclando con negro, así no se agregan colores nuevos a la paleta.
private fun DrawScope.dibujarFiguraConRelieve(
    figura: Figura,
    colorBase: Color,
    lado: Float,
    centro: Offset,
    medidor: TextMeasurer
) {
    val tonoClaro = lerp(colorBase, Color.Black, 0.20f)   // parte de arriba de la figura
    val tonoOscuro = lerp(colorBase, Color.Black, 0.45f)  // parte de abajo de la figura

    val borde = lado * 0.025f                                    // borde blanco finísimo
    val desplazamientoSombra = Offset(lado * 0.04f, lado * 0.06f)  // la sombra cae abajo-derecha
    val colorSombra = Color.Black.copy(alpha = 0.25f)

    if (figura.tipo == TipoFigura.TEXTO) {
        val resultado = medidor.measure(
            text = figura.texto,
            style = TextStyle(fontSize = lado.toSp(), fontWeight = FontWeight.Bold)
        )
        val origen = Offset(
            x = centro.x - resultado.size.width / 2f,
            y = centro.y - resultado.size.height / 2f
        )
        // El mismo texto se dibuja tres veces, una encima de otra:
        // sombra -> borde blanco (solo contorno) -> relleno con degradado.
        // Ojo: hay que indicar drawStyle = Fill en la sombra y el relleno. Compose
        // recuerda el estilo del dibujo anterior, y si no, tras el contorno blanco
        // el relleno también saldría como contorno (texto "hueco").
        drawText(
            resultado,
            color = colorSombra,
            topLeft = origen + desplazamientoSombra,
            drawStyle = Fill
        )
        drawText(
            resultado,
            color = Color.White,
            topLeft = origen,
            drawStyle = Stroke(width = borde * 2f, join = StrokeJoin.Round)
        )
        drawText(
            resultado,
            brush = Brush.verticalGradient(listOf(tonoClaro, tonoOscuro)),
            topLeft = origen,
            drawStyle = Fill
        )
    } else {
        val grosor = lado * 0.12f
        val estiloLinea = Stroke(width = grosor, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val estiloBorde = Stroke(width = grosor + borde * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val relleno = Brush.verticalGradient(
            colors = listOf(tonoClaro, tonoOscuro),
            startY = centro.y - lado / 2f,
            endY = centro.y + lado / 2f
        )
        // Misma idea: sombra -> borde blanco más ancho -> línea con degradado.
        trazarForma(figura.tipo, centro + desplazamientoSombra, lado, SolidColor(colorSombra), estiloBorde)
        trazarForma(figura.tipo, centro, lado, SolidColor(Color.White), estiloBorde)
        trazarForma(figura.tipo, centro, lado, relleno, estiloLinea)
    }
}

// Traza el contorno de un círculo, cuadrado o triángulo con el pincel y el grosor dados.
// Se llama tres veces por figura (sombra, borde y relleno) para armar el efecto 3D.
private fun DrawScope.trazarForma(
    tipo: TipoFigura,
    centro: Offset,
    lado: Float,
    pincel: Brush,
    estilo: Stroke
) {
    when (tipo) {
        TipoFigura.CIRCULO -> drawCircle(
            brush = pincel,
            radius = lado / 2f,
            center = centro,
            style = estilo
        )

        TipoFigura.CUADRADO -> drawRoundRect(
            brush = pincel,
            topLeft = Offset(centro.x - lado / 2f, centro.y - lado / 2f),
            size = Size(lado, lado),
            cornerRadius = CornerRadius(lado * 0.12f),
            style = estilo
        )

        TipoFigura.TRIANGULO -> {
            val triangulo = Path().apply {
                moveTo(centro.x, centro.y - lado / 2f)
                lineTo(centro.x + lado / 2f, centro.y + lado / 2f)
                lineTo(centro.x - lado / 2f, centro.y + lado / 2f)
                close()
            }
            drawPath(path = triangulo, brush = pincel, style = estilo)
        }

        TipoFigura.TEXTO -> Unit // los textos se dibujan aparte, con drawText
    }
}
