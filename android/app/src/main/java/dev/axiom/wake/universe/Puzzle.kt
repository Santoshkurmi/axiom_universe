package dev.axiom.wake.universe

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

internal class Play(
    val view: Challenge,
    val busy: Boolean,
    val animate: Boolean,
    val reduced: Boolean,
    val back: () -> Unit,
    val switch: (World) -> Unit,
    val send: (Command) -> Unit,
) {
    val editing get() = !busy && view.phase == Phase.Planning
    val accent get() = view.world.accent
    fun choose(pick: Pick) { if (editing && view.pick != pick) send(Command.Plan(pick)) }
}

@Composable
internal fun Choice(
    label: String, active: Boolean, enabled: Boolean, accent: Color, modifier: Modifier = Modifier,
    action: () -> Unit,
) {
    Surface(
        onClick = action, enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp).semantics { selected = active },
        color = if (active) accent else Panel, contentColor = if (active) Midnight else Cream,
        shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, if (active) accent else Outline),
    ) {
        Box(Modifier.padding(horizontal = 6.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
            Text(label, textAlign = TextAlign.Center, fontSize = 15.sp, lineHeight = 19.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
internal fun ActionButton(text: String, enabled: Boolean, accent: Color, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Midnight,
            disabledContainerColor = Color(0xFF273049), disabledContentColor = Fog)) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun Caption(text: String, color: Color = Fog) {
    Text(text, Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        color = color, style = MaterialTheme.typography.bodyMedium)
}

@Composable
internal fun Puzzle(
    play: Play,
    goal: String,
    help: String,
    hint: String,
    confirm: String,
    prompt: String,
    result: String,
    visual: @Composable (beat: Float?, modifier: Modifier) -> Unit,
    controls: @Composable () -> Unit,
) {
    val game = play.view
    val world = game.world
    val editing = game.phase == Phase.Planning
    val end = game.scene.frames
    val accent = play.accent
    var showHelp by rememberSaveable(world) { mutableStateOf(false) }
    var history by rememberSaveable(world) { mutableStateOf(false) }
    var hintVisible by rememberSaveable(game.stage, game.phase) { mutableStateOf(false) }
    val autoPlay = play.animate && !play.reduced && !editing
    var playing by remember(game) { mutableStateOf(autoPlay) }
    var beat by remember(game) { mutableFloatStateOf(if (autoPlay) 0f else end.toFloat()) }
    LaunchedEffect(game, playing, play.reduced) {
        if (playing) {
            if (!play.reduced) {
                animate(0f, end.toFloat(), animationSpec = tween((end * 420).coerceIn(1500, 4600),
                    easing = LinearEasing)) { value, _ -> beat = value }
            }
            beat = end.toFloat()
            playing = false
        }
    }
    BackHandler(enabled = !history && !showHelp) {
        if (game.reviewing) play.send(Command.Open) else play.back()
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
            Color(0xFF19203C), Midnight, Midnight))).safeDrawingPadding().padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        val wide = maxWidth >= 690.dp && maxWidth > maxHeight
        val width = if (wide) minOf(maxWidth * .48f, 510.dp) else minOf(maxWidth, 520.dp)
        val tall = maxHeight > 420.dp && LocalDensity.current.fontScale < 1.7f
        val maxSide = if (wide) maxHeight - 24.dp else (maxHeight - 460.dp).coerceAtLeast(220.dp)
        val field = Modifier.width(if (world == World.Orbit) minOf(width,maxSide.coerceAtLeast(155.dp)) else width)
            .clip(RoundedCornerShape(22.dp))
        val scene: @Composable () -> Unit = { visual(if (editing) null else beat, field) }
        Row(Modifier.widthIn(max = 1160.dp), horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (wide) {
                Column(Modifier.width(width).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally) { scene() }
            }
            val scroll = key(world, game.stage, game.phase, game.reviewing) { rememberScrollState() }
            val commit: @Composable () -> Unit = {
                ActionButton(if (game.ready) confirm else prompt, play.editing && game.ready, accent) {
                    play.send(Command.Submit)
                }
            }
            Column(Modifier.weight(1f).padding(bottom = 8.dp)) {
                Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(scroll).padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = play.back, enabled = !play.busy) { Text("← Worlds", color = Cream) }
                        TextButton(onClick = { history = true }, enabled = !play.busy) { Text("Replays", color = accent) }
                        TextButton(onClick = { showHelp = true }) { Text("Help", color = accent) }
                    }
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("${world.title.uppercase()}   /   ${if (game.reviewing) "REPLAY" else "PUZZLE"} ${game.stage}",
                            color = accent, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.1.sp)
                        Text(world.game, fontFamily = FontFamily.Serif, color = Cream,
                            fontSize = 29.sp, lineHeight = 32.sp, modifier = Modifier.semantics { heading() })
                        Text(goal, color = Cream, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (!wide) scene()
                    if (editing) {
                        controls()
                        if (hintVisible) {
                            Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                                Box(Modifier.padding(12.dp)) { Caption(hint, Gold) }
                            }
                        }
                        if (!tall) commit()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            TextButton(enabled = play.editing, onClick = { play.send(Command.Clear) }) { Text("Clear plan",color=Fog) }
                            TextButton(onClick = { hintVisible = !hintVisible }) {
                                Text(if (hintVisible) "Hide hint" else "Hint", color = accent)
                            }
                        }
                    } else if (playing) {
                        Caption("Playing your choice · Step ${beat.toInt()} of $end")
                        ActionButton("Skip to result", true, accent) { playing = false; beat = end.toFloat() }
                    } else {
                        val success = game.phase == Phase.Won
                        val next = destinations[(destinations.indexOf(world) + 1) % destinations.size]
                        Text(when {
                            game.reviewing -> "Saved solution"
                            success -> "Puzzle ${game.stage} complete"
                            else -> "Almost there"
                        }, color = if (success) Sea else Coral, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Caption(result)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically) {
                            TextButton(enabled = beat > 0, onClick = { beat = (beat - 1).coerceAtLeast(0f) }) { Text("Previous") }
                            Text("Step ${beat.roundToInt()} / $end", color = Cream, style = MaterialTheme.typography.labelMedium)
                            TextButton(enabled = beat < end, onClick = { beat = (beat + 1).coerceAtMost(end.toFloat()) }) { Text("Next") }
                        }
                        ActionButton(when {
                            game.reviewing -> "Back to my puzzle"
                            success -> "Next puzzle"
                            else -> "Try again"
                        }, !play.busy, accent) {
                            play.send(when { game.reviewing -> Command.Open; success -> Command.Next; else -> Command.Retry })
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                if (play.reduced) beat = 0f else { beat = 0f; playing = true }
                            }) { Text(if (play.reduced) "First step" else "Replay",color = Fog) }
                            TextButton(onClick = { play.switch(next) }, enabled = !play.busy) { Text("Try ${next.title} →", color = accent) }
                        }
                    }
                }
                // Keep the action reachable when a longer timetable needs scrolling.
                if (editing && tall) commit()
            }
        }
    }
    if (showHelp) AlertDialog(
        onDismissRequest = { showHelp = false },
        title = { Text(world.game) },
        text = { Text(help, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton(onClick = { showHelp = false }) { Text("Back to puzzle") } },
    )
    if (history) AlertDialog(
        onDismissRequest = { history = false },
        title = { Text("Saved solutions") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Your last six cleared puzzles stay on this device when you move on. Replays never change a plan.")
                if (game.archive.isEmpty()) Text("Finish a puzzle and choose Next puzzle to add one.")
                game.archive.forEach { n ->
                    TextButton(onClick = { history = false; play.send(Command.Review(n)) }) {
                        Text("Review puzzle $n")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { history = false }) { Text("Close") } },
    )
}
