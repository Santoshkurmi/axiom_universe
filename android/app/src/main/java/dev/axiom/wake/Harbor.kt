package dev.axiom.wake

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.abs
import kotlin.math.sin

internal val Ink = Color(0xFF0B1D2A)
internal val Water = Color(0xFF164457)
internal val Ivory = Color(0xFFF7F3E8)
internal val Copper = Color(0xFFFF9C62)
internal val Mint = Color(0xFF77E9CF)
internal val Mist = Color(0xFFB9CADA)
internal val Lamp = Color(0xFFFFE09B)

internal fun swipe(dx: Float, dy: Float, threshold: Float): Direction? = when {
    abs(dx) > threshold && abs(dx) > abs(dy) * 1.25f ->
        if (dx > 0) Direction.East else Direction.West
    abs(dy) > threshold && abs(dy) > abs(dx) * 1.25f ->
        if (dy > 0) Direction.South else Direction.North
    else -> null
}

@Composable
internal fun Harbor(
    board: Board, turn: Int, animate: Boolean, choice: Direction?,
    onSwipe: (Direction) -> Unit, onInspect: (Int) -> Unit, modifier: Modifier = Modifier,
    lesson: Lesson? = null,
) {
    val frame = board.frames[turn]
    val measurer = rememberTextMeasurer()
    val marked = lesson != null && board.level == 1 && (turn == 0 || (turn == 1 && animate))
    val labelStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold)
    val labels = if (marked) listOfNotNull(
        Triple(frame.skiff, "Boat", Ivory), Triple(frame.sentinel, "Ring", Copper),
        Triple(board.berth, "Square", Ivory), Triple(board.pad, "Circle", Copper),
        board.wall?.let { Triple(it, "Wall", Mist) },
    ).map { (cell, text, color) -> Triple(cell, measurer.measure(text, labelStyle), color) }
    else emptyList()
    val prior = board.frames.getOrNull(turn - 1) ?: frame
    val progress = remember(board.level, frame, turn, animate) {
        Animatable(if (animate && turn > 0) 0f else 1f)
    }
    LaunchedEffect(progress) { if (progress.value < 1f) progress.animateTo(1f, tween(230)) }
    val steer by rememberUpdatedState(onSwipe)
    val inspect by rememberUpdatedState(onInspect)
    Canvas(
        modifier.aspectRatio(1f).semantics { contentDescription = board.describe(frame) }
            .pointerInput(Unit) {
                detectTapGestures { point ->
                    val col = (point.x * 5 / size.width).toInt().coerceIn(0, 4)
                    val row = (point.y * 5 / size.height).toInt().coerceIn(0, 4)
                    inspect(row * 5 + col)
                }
            }.pointerInput(Unit) {
                var drag = Offset.Zero
                detectDragGestures(
                    onDragStart = { drag = Offset.Zero },
                    onDragEnd = { swipe(drag.x, drag.y, 24.dp.toPx())?.let { steer(it) } },
                ) { change, delta -> change.consume(); drag += delta }
            }
    ) {
        val unit = size.width / 5
        fun center(index: Int) = Offset((index % 5 + .5f) * unit, (index / 5 + .5f) * unit)
        val t = progress.value
        // Only annotate when all five names fit. Larger type retains the full key above the board.
        val named = marked && labels.all { (_, label, _) ->
            label.size.width <= unit * .91f && label.size.height <= unit * .31f
        }
        // Selecting or cancelling must never displace a piece. Expand the markers
        // only as the first confirmed move travels to its destination.
        val labelSpace = if (!named) 0f else if (turn == 0) 1f else 1f - t
        val iconSize = unit * (1f - .27f * labelSpace)
        val shift = Offset(0f, -unit * .13f * labelSpace)
        val boat = lerp(center(prior.skiff), center(frame.skiff), t) + shift
        val ring = lerp(center(prior.sentinel), center(frame.sentinel), t) + shift
        drawRect(Brush.verticalGradient(listOf(Color(0xFF20596B), Water, Color(0xFF103446))))
        // Sparse reflected light. No continuous redraw while considering a move.
        repeat(90) { i ->
            val p = Offset((i * 131 % 271) / 271f * size.width, (i * 67 % 181) / 181f * size.height)
            drawLine(Ivory.copy(alpha = .065f), p, p + Offset(unit * (.06f + i % 7 * .024f), 0f), unit * .017f)
        }
        for (i in 0..5) {
            val x = i * unit
            val grid = Mist.copy(alpha = .23f)
            drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            drawLine(grid, Offset(0f, x), Offset(size.width, x), 1.dp.toPx())
        }
        board.wall?.let { pier(center(it) + shift, iconSize) }
        val lit = if (t < 1f) prior else frame
        target(center(board.berth) + shift, iconSize, false, lit.skiff == board.berth)
        target(center(board.pad) + shift, iconSize, true, lit.sentinel == board.pad)
        frame.projection?.let { cell ->
            val p = lerp(center(prior.projection ?: cell), center(cell), t)
            val r = .27f * unit
            val diamond = Path().apply {
                moveTo(p.x, p.y - r)
                lineTo(p.x + r, p.y)
                lineTo(p.x, p.y + r)
                lineTo(p.x - r, p.y)
                close()
            }
            drawPath(diamond, Mist, style = Stroke(unit * .034f))
        }
        if (!lit.pickedUp) board.passenger?.let {
            val p = center(it)
            drawCircle(Ink, .25f * unit, p)
            drawCircle(Lamp, .075f * unit, p - Offset(0f, .09f * unit))
            drawArc(Lamp, 180f, 180f, true, p + Offset(-.14f, .13f) * unit, Size(.28f, .28f) * unit)
        }
        if (t < 1f) {
            drawLine(Ivory.copy(alpha = .6f * (1 - t)), center(prior.skiff), boat, unit * .09f)
            frame.response?.let { d ->
                val axis = Offset(d.dx.toFloat(), d.dy.toFloat())
                val end = if (frame.blocked) ring + axis * (unit * .45f) else ring
                val side = Offset(-axis.y, axis.x) * (unit * .065f)
                for (sign in listOf(-1f, 1f)) {
                    drawLine(Copper.copy(alpha = 1 - t), center(prior.sentinel) + side * sign,
                        end + side * sign, unit * .04f)
                }
            }
        }
        boatMark(boat, iconSize)
        if (lit.pickedUp) drawCircle(Lamp, unit * .055f, boat + Offset(0f, unit * .27f))
        ringMark(ring, iconSize, if (frame.blocked) sin(t * Math.PI).toFloat() else 0f)
        if (named && turn == 0 && choice == null) labels.forEach { (cell, label, color) ->
            val anchor = center(cell) + Offset(0f, unit * .296f)
            drawText(label, color = color,
                topLeft = anchor - Offset(label.size.width / 2f, label.size.height / 2f))
        }
        val hint = lesson?.preview
        if (hint != null && t >= 1f) {
            hint.direction?.let { previewArrow(boat, it, unit, Ivory, false) }
            hint.response?.let { previewArrow(ring, it, unit, Copper, hint.blocked) }
        } else if (hint == null) choice?.let {
            val p = boat + Offset(it.dx.toFloat(), it.dy.toFloat()) * (unit * .37f)
            drawCircle(Mint, unit * .054f, p, style = Stroke(unit * .03f))
        }
    }
}

private fun DrawScope.pier(p: Offset, unit: Float) {
    val corner = p - Offset(.42f, .38f) * unit
    drawRect(Ink, corner, Size(.84f, .84f) * unit)
    drawRect(Color(0xFF506571), corner, Size(.84f, .7f) * unit)
    repeat(4) { i ->
        val start = corner + Offset(.12f + i * .2f, .04f) * unit
        drawLine(Ink, start, start + Offset(0f, .62f) * unit, unit * .07f)
        drawCircle(Mist, unit * .025f, start + Offset(0f, .14f) * unit)
    }
    drawLine(Lamp, corner, corner + Offset(.84f, 0f) * unit, unit * .04f)
}

internal fun DrawScope.target(p: Offset, unit: Float, round: Boolean, powered: Boolean) {
    val color = if (powered) Mint else if (round) Copper else Ivory
    val r = .36f * unit
    val stroke = Stroke(unit * .044f)
    if (powered) drawCircle(Mint.copy(alpha = .16f), unit * .47f, p)
    if (round) {
        drawCircle(color, r, p, style = stroke)
        if (!powered) drawCircle(color, unit * .055f, p)
    } else {
        drawRect(color, p - Offset(r, r), Size(2 * r, 2 * r), style = stroke)
        for (side in listOf(-1f, 1f)) {
            drawCircle(color, unit * .05f, p + Offset(.36f * side, 0f) * unit)
        }
    }
}

internal fun DrawScope.boatMark(boat: Offset, unit: Float) {
    val skiff = Path().apply {
        moveTo(boat.x, boat.y - .29f * unit)
        lineTo(boat.x + .21f * unit, boat.y + .22f * unit)
        lineTo(boat.x, boat.y + .14f * unit)
        lineTo(boat.x - .21f * unit, boat.y + .22f * unit)
        close()
    }
    drawPath(skiff, Ink, style = Stroke(unit * .07f))
    drawPath(skiff, Ivory)
}

internal fun DrawScope.ringMark(ring: Offset, unit: Float, bump: Float = 0f) {
    val r = unit * (.185f + .03f * bump)
    for (angle in listOf(18f, 198f)) {
        for ((color, width) in listOf(Ink to .155f, Copper to .085f)) {
            drawArc(color, angle, 144f, false, ring - Offset(r, r), Size(r * 2, r * 2),
                style = Stroke(width * unit, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.previewArrow(origin: Offset, direction: Direction, unit: Float, color: Color, blocked: Boolean) {
    val d = Offset(direction.dx.toFloat(), direction.dy.toFloat())
    val side = Offset(-d.y, d.x)
    val start = origin + d * (unit * if (blocked) .21f else .32f)
    val tip = origin + d * (unit * if (blocked) .31f else .86f)
    val wing = if (blocked) tip else tip - d * (unit * .15f)
    val span = side * (unit * .105f)
    for ((ink, width) in listOf(Ink to .11f, color to .058f)) {
        drawLine(ink, start, tip, unit * width, StrokeCap.Round)
        drawLine(ink, wing + span, tip, unit * width, StrokeCap.Round)
        drawLine(ink, wing - span, tip, unit * width, StrokeCap.Round)
    }
}
