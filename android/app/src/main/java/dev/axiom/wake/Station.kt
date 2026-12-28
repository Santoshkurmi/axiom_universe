package dev.axiom.wake

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp

/** One short departure after a successful turn. Static artwork costs no idle game loop. */
@Composable
internal fun Station(lit: Boolean, depart: Boolean) {
    val travel = remember(depart) { Animatable(if (depart) 0f else 1f) }
    LaunchedEffect(travel) {
        if (depart) travel.animateTo(1f, tween(1200))
    }
    Canvas(Modifier.fillMaxWidth().height(38.dp)) {
        val w = size.width
        val h = size.height
        val sky = Color(0xFF27566A)
        val lamp = if (lit) Lamp else Mist.copy(alpha = .55f)
        fun rect(c: Color, x: Float, y: Float, width: Float, height: Float) =
            drawRect(c, Offset(x, y), Size(width, height))
        clipRect {
            drawRect(Brush.verticalGradient(listOf(Ink.copy(alpha = 0f), sky)))
            val count = (w / (h * .38f)).toInt() + 1
            repeat(count) { i ->
                val x = i * h * .38f
                val top = h * (.24f + (i * 13 % 8) * .053f)
                rect(Water, x, top, .36f * h, h)
                repeat(3) { window ->
                    if ((i + window) % 3 == 0) {
                        rect(lamp, x + (.06f + .09f * window) * h, top + h * .06f, h * .045f, h * .06f)
                    }
                }
            }
            // Clock tower and pitched roof on the old concourse.
            val x = w * .22f
            rect(Ink, x - .22f * h, .24f * h, .44f * h, h)
            drawPath(Path().apply {
                moveTo(x - .33f * h, .25f * h)
                lineTo(x, .015f * h)
                lineTo(x + .33f * h, .25f * h)
                close()
            }, Ink)
            val face = Offset(x, .45f * h)
            drawCircle(lamp, h * .14f, face)
            drawLine(Ink, face, face - Offset(0f, .104f * h), .03f * h)
            drawLine(Ink, face, face + Offset(.074f * h, 0f), .03f * h)
            rect(Ink, 0f, .77f * h, w, .23f * h)
            rect(lamp, 0f, .79f * h, w, .024f * h)
            if (lit) {
                val engine = w * (.21f + .75f * travel.value)
                repeat(3) { i ->
                    val left = engine - (i + 1) * 1.1f * h
                    rect(Copper, left, .46f * h, 1.06f * h, .28f * h)
                    rect(Ink, left, .50f * h, 1.06f * h, .18f * h)
                    repeat(5) { j ->
                        rect(Lamp, left + (.04f + .20f * j) * h, .52f * h, .15f * h, .14f * h)
                    }
                }
            }
            repeat(6) { i ->
                val base = Offset(w * (.05f + i * .18f), .72f * h)
                drawLine(Ink, base, base - Offset(0f, .33f * h), .03f * h)
                drawCircle(lamp, .048f * h, base - Offset(0f, .33f * h))
            }
        }
    }
}
