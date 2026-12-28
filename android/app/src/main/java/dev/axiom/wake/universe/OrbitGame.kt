package dev.axiom.wake.universe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.axiom.wake.R
import kotlin.math.*

internal fun Scene.Orbit.point(port: Float, radius: Float = .37f): Offset {
    val theta = 2.0 * PI * port / ports
    return Offset(sin(theta).toFloat() * radius, -cos(theta).toFloat() * radius)
}

internal fun Scene.Orbit.position(beat: Float): Float {
    val t = beat.coerceIn(0f, path.lastIndex.toFloat())
    val i = t.toInt()
    val at = path[i]
    val after = path.getOrElse(i + 1) { at }
    // Travel the short arc across zero, including reverse and double-speed beats.
    val gap = (after - at + ports + ports / 2) % ports - ports / 2
    return at + gap * (t - i)
}

internal fun Scene.Orbit.arrivalNote(choice: Pick.Launch): String {
    val rail = choice.rail?.let(rails::get) ?: return "Choose a gold port. The blue capsule starts at ${path.first()}."
    val tick = requireNotNull(arrival)
    return "Beat $tick   ·   Catcher at ${rail.port}   ·   Capsule at ${path[tick]}"
}

internal fun Scene.Orbit.firstFlight(choice: Pick.Launch): String = when {
    choice.rail == null -> "Try Port 4. The capsule moves one port each beat."
    choice.rail == 0 && choice.delay == 0 -> "Your catcher arrives a beat early. Tap +1 to wait one beat."
    choice.rail == 0 && choice.delay == 1 -> "Both reach port 4 on beat 3. Launch to catch the capsule."
    else -> arrivalNote(choice) + ". Try another delay or port."
}

internal fun Scene.Orbit.travelNotes(): String = buildList {
    add(if (path[1] == (path.first() + 1) % ports) "Clockwise" else "Counterclockwise")
    reverseAfter?.let { add("Reverses after beat $it") }
    boostAt?.let { add("Two ports on beat $it") }
}.joinToString("   •   ")

@Composable
internal fun OrbitGame(play: Play) {
    val game = play.view
    val choice = game.pick as Pick.Launch
    val scene = game.scene as Scene.Orbit
    val target = game.hint as Pick.Launch
    val rail = choice.rail?.let(scene.rails::get)
    val answer = scene.rails[requireNotNull(target.rail)]
    val arrived = scene.path[scene.arrival ?: 0]
    val reason = if (game.phase == Phase.Won)
        "Caught at port $arrived on beat ${scene.arrival}. The crew is back aboard."
    else "The capsule was at $arrived when your catcher reached ${rail?.port}. Change the wait or pick another rail."
    Puzzle(
        play, goal = "Meet the blue capsule at the same port on the same beat.",
        help = "A beat is one step in time. The numbered ring shows the ports. The capsule follows the blue path. Gold ports have launch rails.\n\nChoose a rail and a delay. Add the wait to the travel time to get the arrival beat. The hollow marker shows where the capsule will be then.\n\n${scene.travelNotes()}. You can change your plan freely until launch.",
        hint = "Try port ${answer.port} and ${if (target.delay == 0) "launch now" else "wait ${target.delay}"}. The catcher travels for ${answer.travel} more beats.",
        confirm = "Launch catcher", prompt = "Select a launch port", result = reason,
        visual = { beat, modifier ->
            OrbitDial(scene, choice, beat, play.editing, modifier) { play.choose(choice.copy(rail = it)) }
            if (beat != null) {
                val tick = beat.roundToInt()
                val status = if (tick < choice.delay) "Waiting" else if (tick == scene.arrival) "Arrived" else "In flight"
                Caption("Beat $tick   ·   Capsule at ${scene.path[tick]}   ·   $status")
            }
        },
        controls = {
            Caption(scene.travelNotes(), Sea)
            val last = scene.maxWait + scene.rails.maxOf { it.travel }
            Caption("Capsule path   " + scene.path.take(last + 1).joinToString(" → "))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                scene.rails.forEachIndexed { i, r ->
                    val duration = if (r.travel == 1) "1 beat" else "${r.travel} beats"
                    Choice("Port ${r.port}\n$duration", choice.rail == i, play.editing,
                        play.accent, Modifier.weight(1f)) { play.choose(choice.copy(rail = i)) }
                }
            }
            Text("Wait before launch", Modifier.fillMaxWidth(), color = Cream, style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (t in 0..scene.maxWait) {
                    Choice(if (t == 0) "Now" else "+$t", choice.delay == t, play.editing,
                        play.accent, Modifier.weight(1f)) { play.choose(choice.copy(delay = t)) }
                }
            }
            Caption(if (game.stage == 1) scene.firstFlight(choice) else scene.arrivalNote(choice), Cream)
        },
    )
}

private val BlueLight = Color(0xFF79DDFF)

@Composable
private fun OrbitDial(
    scene: Scene.Orbit, choice: Pick.Launch, beat: Float?, enabled: Boolean,
    modifier: Modifier, select: (Int) -> Unit,
) {
    val text = rememberTextMeasurer()
    val choose by rememberUpdatedState(select)
    val description = "Orbital dial. ${scene.travelNotes()}. " + if (beat == null) scene.arrivalNote(choice)
        else "Capsule at port ${scene.path[beat.roundToInt()]}."
    Box(modifier.aspectRatio(1f)) {
        Image(painterResource(R.drawable.sky_orbit), null, Modifier.matchParentSize())
        Canvas(Modifier.matchParentSize().semantics { contentDescription = description }
            .pointerInput(scene.rails, enabled) {
                if (enabled) detectTapGestures { where ->
                    val local = (where - Offset(size.width / 2f, size.height / 2f)) / size.width.toFloat()
                    val nearest = scene.rails.indices.minBy { (local - scene.point(scene.rails[it].port.toFloat())).getDistance() }
                    val hit = (local - scene.point(scene.rails[nearest].port.toFloat())).getDistance()
                    if (hit <= max(.078f, 24.dp.toPx() / size.width)) choose(nearest)
                }
            }) {
            val u = size.width
            val portRadius = u * .055f
            val rail = choice.rail?.let(scene.rails::get)
            val t = beat ?: 0f
            val end = scene.arrival
            val success = end != null && t >= end && scene.path[end] == rail?.port
            drawCircle(Brush.radialGradient(listOf(Color(0x443090C9),Color.Transparent), center, u*.45f))
            drawCircle(Color(0xAAABC8DB), u*.37f, style = Stroke(1.2.dp.toPx()))
            drawCircle(BlueLight.copy(alpha=.28f), u*.285f, style=Stroke(1.dp.toPx()))
            if (rail != null) {
                val axis = scene.point(rail.port.toFloat(), 1f)
                val number = center + axis * (u*.37f)
                val fraction = ((t-choice.delay)/rail.travel).coerceIn(0f,1f)
                val runner = center + axis * (u*(.102f+.20f*fraction))
                drawLine(Gold.copy(alpha=.9f),center,number,2.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(u*.024f,u*.018f)))
                drawLine(Gold,center,runner,2.dp.toPx())
                drawCircle(Brush.radialGradient(listOf(Gold,Color.Transparent),runner,.053f*u),.053f*u,runner)
                drawCircle(Cream,u*.015f,runner)
                if (beat == null) {
                    val ghost = center+scene.point(scene.path[requireNotNull(end)].toFloat(),.285f)*u
                    drawCircle(BlueLight,.032f*u,ghost,style=Stroke(2.dp.toPx()))
                }
            }
            val cap = center + scene.point(scene.position(t),.285f)*u
            val pathEnd = if (beat == null) end ?: 1 else t.toInt()
            for (i in 1..pathEnd) {
                val a = center + scene.point(scene.path[i-1].toFloat(),.285f)*u
                val b = center + scene.point(scene.path[i].toFloat(),.285f)*u
                drawLine(BlueLight.copy(alpha=.7f),a,b,1.7.dp.toPx(), if (beat==null) StrokeCap.Butt else StrokeCap.Round,
                    if (beat==null) PathEffect.dashPathEffect(floatArrayOf(u*.015f,u*.012f)) else null)
                val axis = (b-a)/(b-a).getDistance()
                val side = Offset(-axis.y,axis.x)*(.016f*u)
                val head = a+(b-a)*.65f
                drawLine(BlueLight,head,head-axis*(u*.03f)+side,1.5.dp.toPx())
                drawLine(BlueLight,head,head-axis*(u*.03f)-side,1.5.dp.toPx())
            }
            planet(u)
            for (id in 0 until scene.ports) {
                val p = center+scene.point(id.toFloat())*u
                val active = rail?.port == id
                val candidate = scene.rails.any { it.port == id }
                val color = when {
                    active && success -> Sea
                    active -> Gold
                    candidate -> Color(0xFF402C2A)
                    else -> Midnight
                }
                if (active) drawCircle(color.copy(alpha=.22f),portRadius*1.35f,p)
                drawCircle(color,portRadius,p)
                drawCircle(if (candidate) Gold else Color(0xFF7991B3),portRadius,p,
                    style = Stroke(if (candidate) 2.dp.toPx() else 1.dp.toPx()))
                centerLabel(text,"$id",p,if (active) Midnight else if (candidate) Gold else Cream, u*.044f)
            }
            // Capsule remains separate from the numbered port so its label stays readable.
            rotate(scene.position(t)*360f/scene.ports,cap) {
                drawCircle(BlueLight.copy(alpha=.18f),.053f*u,cap)
                drawRoundRect(BlueLight,cap-Offset(.038f,.019f)*u,Size(.076f,.038f)*u,
                    androidx.compose.ui.geometry.CornerRadius(u*.016f))
                drawCircle(Midnight,u*.011f,cap+Offset(.012f*u,0f))
                drawLine(Cream,cap+Offset(-.018f,-.014f)*u,cap+Offset(-.018f,.014f)*u,u*.007f)
            }
        }
    }
}

internal fun DrawScope.centerLabel(measurer: TextMeasurer, value: String, point: Offset, color: Color, pixels: Float) {
    val label = measurer.measure(value, TextStyle(fontSize = pixels.toSp(), fontWeight = FontWeight.Bold))
    drawText(label, color = color, topLeft = point - Offset(label.size.width / 2f,label.size.height / 2f))
}

private fun DrawScope.planet(u: Float) {
    val radius=u*.085f
    rotate(-23f) {
        val bounds=Size(radius*3f,radius*.84f)
        drawOval(Gold.copy(alpha=.7f),center-Offset(bounds.width/2,bounds.height/2),bounds,style=Stroke(u*.012f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD58D),Color(0xFFDD7043),Color(0xFF59233B)),
            center - Offset(.035f,.04f)*u, radius*1.45f),radius)
        for (y in listOf(-.3f,.23f,.45f)) {
            val half = radius*sqrt(1-y*y)
            drawLine(Midnight.copy(alpha=.22f),center+Offset(-half,y*radius),center+Offset(half,y*radius),radius*.10f)
        }
        drawArc(Gold,0f,180f,false,center-Offset(bounds.width/2,bounds.height/2),bounds,style=Stroke(u*.012f))
    }
}
