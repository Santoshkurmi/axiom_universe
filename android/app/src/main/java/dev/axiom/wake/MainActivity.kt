package dev.axiom.wake

import android.os.Bundle
import dev.axiom.wake.universe.Universe
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("display", Context.MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Mint, onPrimary = Ink, secondary = Copper, onSecondary = Ink,
                background = Ink, onBackground = Ivory, surface = Ink, onSurface = Ivory,
                surfaceContainerHigh = Water, onSurfaceVariant = Mist,
            )) {
                Universe(prefs)
            }
        }
    }
}

private enum class Sheet { Routes, Chart, Reset, Restart, DeleteGuest, Pontoon }

@Composable
internal fun Wake(
    model: WakeModel = viewModel(),
    initialReduced: Boolean = false,
    onMotionPref: (Boolean) -> Unit = {},
    initialGuide: Boolean = true,
    onGuidePref: (Boolean) -> Unit = {},
    onWorlds: ((String?) -> Unit)? = null,
) {
    val state by model.state.collectAsStateWithLifecycle()
    val board = state.board
    var sheet by rememberSaveable { mutableStateOf<Sheet?>(null) }
    var reduced by rememberSaveable { mutableStateOf(initialReduced) }
    var guide by rememberSaveable { mutableStateOf(initialGuide) }
    var requested by rememberSaveable { mutableStateOf(false) }
    val lesson = state.lesson(guide, requested)
    var mirror by rememberSaveable { mutableStateOf(false) }
    val rooms by model.roomState.collectAsStateWithLifecycle()
    rooms?.let {
        RoomScreen(it, reduced, model::readRoom, model::writeRoom, model::closeRooms, model::coverRooms, state.remote?.receipt)
        return
    }
    if (mirror) {
        FriendlySeries(reduced = reduced, close = { mirror = false })
        return
    }
    val home: () -> Unit = {
        if (!state.busy) {
            model.select(null)
            model.inspect(null)
            onWorlds?.invoke(state.game?.book?.selected?.stopName())
        }
    }
    BackHandler(enabled = onWorlds != null && sheet == null) { home() }
    var inspected by remember(board?.level, board?.turn, state.review, state.selection) { mutableStateOf<Int?>(null) }
    BackHandler(enabled = sheet == null && (state.review != null || state.selection != null)) {
        if (state.review != null) model.inspect(null) else model.select(null)
    }
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            Modifier.background(Brush.verticalGradient(listOf(Water.copy(alpha = .42f), Ink)))
                .safeDrawingPadding().padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (board == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error ?: if (state.online) "Connecting to the harbor…" else "Opening the harbor…")
                    if (onWorlds != null) TextButton(onClick = home, enabled = !state.busy) { Text("← Worlds") }
                    if (state.error != null) {
                        if (state.online) {
                            Reconnect(model, state.busy)
                        } else {
                            Button(onClick = model::resume) { Text("Retry") }
                            TextButton(onClick = { sheet = Sheet.Reset }) { Text("Reset local save") }
                        }
                    }
                }
            } else {
                val turn = state.review ?: board.turn
                val wide = maxWidth >= 660.dp && maxHeight >= 300.dp
                val showStation = !wide && maxHeight >= (if (lesson != null) 770.dp else 650.dp) && board.recording == null
                val allowance = (if (lesson != null) 432.dp else 368.dp) + if (onWorlds == null) 0.dp else 32.dp
                val side = if (wide) minOf(maxWidth * .48f, maxHeight - 16.dp, 540.dp)
                    else minOf(maxWidth, (maxHeight - allowance - (if (showStation) 44.dp else 0.dp)).coerceAtLeast(232.dp), 430.dp)
                val map: @Composable () -> Unit = {
                    Harbor(board, turn, !reduced && state.justMoved && state.review == null, state.selection,
                        onSwipe = { model.select(it) }, onInspect = { inspected = if (inspected == it) null else it },
                        modifier = Modifier.width(side), lesson = lesson)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (wide) map()
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val frame = board.frames[turn]
                        Heading(board, turn, state.review != null, state.online, { sheet = Sheet.Routes },
                            { sheet = Sheet.Chart }, if (onWorlds == null) null else home, state.busy)
                        val restored = if (state.online) state.remote?.completed?.contains(board.level) == true
                            else state.game?.book?.best?.containsKey(board.level) == true
                        val lit = frame.outcome == Outcome.Rescued
                        if (showStation) {
                            Station(lit || restored, lit && !reduced && state.justMoved)
                        }
                        state.remote?.receipt?.week?.let {
                            Text("Weekly rescue · $it", color = Lamp, style = MaterialTheme.typography.labelMedium)
                        }
                        Objectives(board, frame)
                        board.notice(turn)?.let { Text(it, color = Lamp, style = MaterialTheme.typography.bodyMedium) }
                        board.recording?.let { orders ->
                            Text("Studio tug   " + orders.joinToString("  ") { it.symbol }, color = Lamp)
                            Text(orders.joinToString(" · ") { it.label }, style = MaterialTheme.typography.labelMedium)
                            if (state.review == null && turn == 0) {
                                OutlinedButton(enabled = !state.busy, onClick = { sheet = Sheet.Pontoon }) {
                                    Text(board.wall?.let { "Move pontoon from ${it.cell()}" } ?: "Place pontoon")
                                }
                            }
                        }
                        if (!wide) map()
                        val inspection = inspected?.let { board.explainCell(it, frame) }
                        if (lesson != null) {
                            Coach(lesson, state.busy, inspection, skip = {
                                guide = false
                                requested = false
                                inspected = null
                                onGuidePref(false)
                            }, restore = model::restoreLesson)
                        } else {
                            val event = state.error ?: when {
                                state.online && state.busy -> "Waiting for the service. Showing the last confirmed turn."
                                inspection != null -> inspection
                                else -> board.event(turn)
                            }
                            Text(event,
                                Modifier.fillMaxWidth().heightIn(min = 42.dp).semantics { liveRegion = LiveRegionMode.Polite },
                                color = if (state.error == null && inspection == null) Mist else Lamp,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                        if (state.error != null) {
                            if (state.online) Reconnect(model, state.busy)
                            else Button(onClick = model::resume, enabled = !state.busy) { Text("Reload save") }
                        } else if (state.review != null) {
                            if (state.preview != null) Text("Saved route • Your current crossing is paused", color = Lamp)
                            Review(board, turn, model, state.busy, state.online || state.preview?.board?.journey != null)
                        } else {
                            if (frame.outcome == Outcome.Active) {
                                Helm(state, model, lesson?.suggested)
                            } else {
                                if (board.journey != null && frame.outcome == Outcome.Rescued) {
                                    TrainOutcome(board, model, state.busy) { sheet = Sheet.Routes }
                                } else Ending(board, model, state.busy) { sheet = Sheet.Routes }
                                if (state.remote?.receipt?.shareable() == true) {
                                    OutlinedButton(enabled = !state.busy, onClick = { model.readRoom(RoomRead.Index) }) {
                                        Text("Offer this route as a tug")
                                    }
                                }
                            }
                            if (board.level in UNDERPASS..SURFACE && frame.outcome != Outcome.Rescued) {
                                TextButton(enabled = !state.busy, onClick = { model.travel(TICKET) }) { Text("Revisit ticket hall") }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                TextButton(enabled = turn > 0 && !state.busy,
                                    onClick = { model.inspect(turn - 1) }) { Text("Review") }
                                val archived = state.remote?.let { it.receipt.week != null &&
                                    it.receipt.week != it.harbor.featured.week } == true
                                if (!archived) TextButton(enabled = !state.busy, onClick = {
                                    if (frame.outcome == Outcome.Active && turn > 0) sheet = Sheet.Restart
                                    else model.launch(board.level, fresh = true)
                                }) { Text("Restart") }
                            }
                        }
                    }
                }
            }
        }
    }

    val close = { sheet = null }
    when (sheet) {
        Sheet.Routes -> Routes(state, reduced, {
            reduced = it
            onMotionPref(it)
        }, close, model, { close(); mirror = true }) { sheet = Sheet.DeleteGuest }
        Sheet.Pontoon -> if (board != null) Pontoon(board, close, model::place)
        Sheet.DeleteGuest -> Confirm("Delete online guest?", "This removes guest progress and shared rooms for both participants. Local rescues stay on this phone.", close) {
            model.deleteGuest()
        }
        Sheet.Chart -> if (board != null) Chart(
            board, board.frames[state.review ?: board.turn],
            guide = if (state.canGuide && lesson == null) ({
                guide = true
                requested = true
                inspected = null
                onGuidePref(true)
                close()
            }) else null,
            close = close,
        )
        Sheet.Reset -> Confirm("Erase local progress?", "All local rescues and records on this device will be erased.", close) {
            model.reset()
        }
        Sheet.Restart -> if (board != null) Confirm("Restart this crossing?",
            if (state.online) "Begin a new online attempt? Your completed rescues stay saved." else "The current route will be replaced. Your personal best stays saved.", close) {
            model.launch(board.level, fresh = true)
        }
        null -> Unit
    }
}

@Composable
private fun Heading(board: Board, turn: Int, reviewing: Boolean, online: Boolean,
    routes: () -> Unit, chart: () -> Unit, home: (() -> Unit)?, busy: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (home != null) {
            TextButton(onClick = home, enabled = !busy) { Text("← Worlds") }
            Spacer(Modifier.weight(1f))
        }
        TextButton(onClick = routes) { Text("Routes") }
        TextButton(onClick = chart) { Text("How to play") }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(board.name, Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("${if (online) "GUEST" else "LOCAL"}   •   ${stationLabel(board.level)}",
            color = Copper, letterSpacing = 1.2.sp,
            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(if (reviewing) "Reviewing turn $turn of ${board.turn}" else board.goal(),
            Modifier.weight(1f).padding(end = 8.dp), color = if (reviewing) Lamp else Ivory)
        Text(if (board.current.outcome == Outcome.Active && !reviewing) board.movesLeft(turn) else "$turn / ${board.limit}",
            color = Mint, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Helm(state: PlayState, model: WakeModel, suggested: Direction?) {
    val board = state.board ?: return
    Directions(board, state.selection, state.canChoose, state.busy, state.online, model::select, suggested, model::commit)
}

@Composable
internal fun Directions(
    board: Board, chosen: Direction?, canChoose: Boolean, busy: Boolean, online: Boolean,
    select: (Direction?) -> Unit, suggested: Direction? = null, confirm: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (dir in Direction.entries) {
            val enabled = canChoose && dir in board.legal
            val selected = chosen == dir
            val coached = suggested == dir && !selected
            Surface(onClick = { select(dir) }, enabled = enabled, shape = MaterialTheme.shapes.medium,
                border = if (coached) BorderStroke(2.dp, Mint) else null,
                color = when { selected -> Mint; enabled -> Water; else -> Water.copy(alpha = .3f) },
                contentColor = when { selected -> Ink; enabled -> Ivory; else -> Mist.copy(alpha = .55f) },
                modifier = Modifier.weight(1f).heightIn(min = 60.dp).semantics {
                    if (coached) stateDescription = "Suggested move"
                    if (selected) stateDescription = "Selected"
                }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(dir.symbol, fontSize = 22.sp)
                    Text(dir.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { select(null) }, enabled = !busy && chosen != null,
            modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
        Button(onClick = confirm, enabled = canChoose && chosen != null,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(when {
                busy -> if (online) "Confirming…" else "Saving…"
                chosen == null -> "Choose a direction"
                else -> "Confirm ${chosen.wire}"
            })
        }
    }
}

@Composable
private fun Review(board: Board, turn: Int, model: WakeModel, busy: Boolean, readOnly: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(enabled = turn > 0 && !busy, onClick = { model.inspect(turn - 1) }) { Text("Previous") }
        OutlinedButton(enabled = turn < board.turn && !busy, onClick = { model.inspect(turn + 1) }) { Text("Next") }
    }
    if (turn < board.turn && !readOnly) {
        Button(onClick = model::branch, enabled = !busy) { Text("Try from here") }
    }
    TextButton(onClick = { model.inspect(null) }, enabled = !busy) { Text("Return to live turn") }
}

@Composable
private fun Ending(board: Board, model: WakeModel, busy: Boolean, routes: () -> Unit) {
    val frame = board.current
    val won = frame.outcome == Outcome.Rescued
    val next = nextStation(board.level)
    Text(when (frame.outcome) {
        Outcome.Rescued -> if (frame.pickedUp) "Station lit • Passenger safe" else "Station lit • Rescue complete"
        Outcome.Collision -> "The craft collided"
        Outcome.Exhausted -> "Out of turns"
        else -> return
    }, style = MaterialTheme.typography.titleMedium, color = if (won) Mint else Copper)
    if (!won || board.level == 1) Text(board.outcomeReason(frame), color = Mist)
    Button(onClick = {
        when {
            !won -> model.inspect(board.turn - 1)
            board.level == 7 -> model.newPractice()
            next != null -> model.launch(next)
            else -> routes()
        }
    }, enabled = !busy) {
        Text(when { !won -> "Review last turn"; board.level == 7 -> "Another board"; next != null -> "Next rescue"; else -> "View routes" })
    }
}

@Composable
private fun Reconnect(model: WakeModel, busy: Boolean) {
    Button(enabled = !busy, onClick = model::connect) { Text("Reconnect") }
    TextButton(enabled = !busy, onClick = model::resume) { Text("Play locally") }
}
