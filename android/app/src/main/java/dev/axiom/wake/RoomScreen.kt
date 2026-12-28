package dev.axiom.wake

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

@Composable
internal fun RoomScreen(
    session: RoomSession,
    reduced: Boolean,
    read: (RoomRead) -> Unit,
    write: (RoomWrite) -> Unit,
    exit: () -> Unit,
    cover: () -> Unit = {},
    source: Receipt? = null,
) {
    // A partner may withdraw consent while the app is away. Discard the room
    // and request a fresh member-scoped list before showing details again.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { cover() }
    val room = session.current
    val enabled = !session.busy
    var removing by remember(room?.id) { mutableStateOf(false) }
    val back: () -> Unit = {
        if (enabled) {
            if (room == null) exit() else read(RoomRead.Index)
        }
    }
    BackHandler(enabled = !removing) { back() }
    if (room != null && !removing && room.status in listOf(RoomStatus.Inviting, RoomStatus.Submitted)) {
        WaitForPartner(room, read)
    }
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            Modifier.safeDrawingPadding().imePadding().padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val side = minOf(maxWidth, (maxHeight - 406.dp).coerceAtLeast(220.dp), 408.dp)
            key(room?.id, room?.status, room?.sheet?.current?.round) {
                Column(Modifier.widthIn(max = 540.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("WAKE   /   PRIVATE", Modifier.weight(1f), color = Copper,
                            style = MaterialTheme.typography.labelLarge)
                        TextButton(onClick = back, enabled = enabled) {
                            Text(if (room == null) "Harbor" else "All rooms")
                        }
                    }
                    if (session.covered) {
                        Text("Room paused", style = MaterialTheme.typography.titleLarge)
                        Text("Refresh to check which rooms are still available.")
                        Button(onClick = { read(RoomRead.Index) }, enabled = enabled) { Text("Reopen rooms") }
                    } else if (session.error != null) {
                        Text(session.error, color = Lamp)
                        Button(onClick = { read(RoomRead.Index) }, enabled = enabled) { Text("Reopen rooms") }
                    } else when (val page = session.page) {
                        null -> Text("Checking rooms…", color = Mist)
                        is RoomPage.Lobby -> Lobby(page.list, enabled, read, write, source)
                        is RoomPage.Pending -> {
                            Text("Unconfirmed request", style = MaterialTheme.typography.headlineSmall)
                            Text(page.description, color = Lamp)
                            Text("Your last reply was interrupted. Retry the saved request to check whether it counted.")
                            Button(onClick = { read(RoomRead.Retry) }, enabled = enabled) {
                                Text(if (enabled) "Recover request" else "Checking…")
                            }
                        }
                        is RoomPage.Detail -> {
                            val match = page.room
                            RoomDetail(match, side, reduced, enabled, read, write)
                            HorizontalDivider()
                            Text("Available until ${deadlineLabel(match.deadline)}", color = Mist,
                                style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(enabled = enabled, onClick = { read(RoomRead.Latest(match.id)) }) {
                                    Text(if (enabled) "Refresh" else "Updating…")
                                }
                                TextButton(enabled = enabled, onClick = { removing = true }) {
                                    Text(when (match.status) {
                                        RoomStatus.Inviting -> "Cancel invitation"
                                        RoomStatus.Complete -> "Remove replays"
                                        else -> "Withdraw"
                                    }, color = Copper)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (room != null && removing) {
        Confirm("Remove this room?",
            "The invitation, match and both players’ replays will be removed for everyone. Solo saves are unaffected.",
            { removing = false }) {
            write(RoomWrite.Leave(room.id))
        }
    }
}

@Composable
private fun WaitForPartner(room: Room, read: (RoomRead) -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentRead by rememberUpdatedState(read)
    LaunchedEffect(lifecycle, room.id, room.status) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Stop after two minutes. Refresh remains available for asynchronous matches.
            repeat(15) {
                delay(8_000L)
                currentRead(RoomRead.Latest(room.id))
            }
        }
    }
}

@Composable
private fun Lobby(
    list: RoomList, enabled: Boolean, read: (RoomRead) -> Unit, write: (RoomWrite) -> Unit, source: Receipt?,
) {
    var code by remember { mutableStateOf("") }
    val current = list.rooms.firstOrNull { !it.complete }
    Station(lit = current != null, depart = false)
    Text("Private rooms", style = MaterialTheme.typography.headlineMedium)
    Text("Two phones   •   One partner   •   Unranked", color = Mint)
    if (current == null) {
        Text("Either player can remove a room. Invitations last up to 30 minutes, play up to 24 hours and replays up to 7 days.",
            color = Mist, style = MaterialTheme.typography.bodyMedium)
        if (source != null && source.shareable()) {
            OfferRoute(source, enabled, write)
        }
        Text("Mirror Series", color = Lamp, style = MaterialTheme.typography.titleMedium)
        Text("Take the same three crossings in your own time. A rescue beats a miss. Fewer moves wins when both dock. Split ties. Both players see each other’s routes only after finishing.")
        Button(enabled = enabled, onClick = { write(RoomWrite.Create()) },
            modifier = Modifier.fillMaxWidth()) { Text("Create invitation") }
        if (source?.shareable() != true) {
            Text("To offer a tug, finish a regular guest rescue in 4–7 moves and open rooms from that crossing.",
                style = MaterialTheme.typography.bodyMedium, color = Mist)
        }
        HorizontalDivider()
        val tug = code.startsWith("T")
        OutlinedTextField(value = code, enabled = enabled, singleLine = true,
            label = { Text("Invitation code") },
            placeholder = { Text("Code from your partner") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            onValueChange = { text ->
                val normalized = normalizedCode(text)
                if (normalized.length <= 13) code = normalized
            },
            supportingText = { Text("12 digits or A–F. Keep the T prefix for a tug.") },
            modifier = Modifier.fillMaxWidth())
        if (tug) {
            Text("Tug handoff", color = Lamp)
            Text("Their recorded orders steer the tug. You place a pontoon and steer your skiff. Both of you can see your finished route, including a miss.")
        }
        OutlinedButton(enabled = enabled && inviteFormat.matches(code),
            onClick = { write(RoomWrite.Join(code)) }) { Text(if (tug) "Accept tug handoff" else "Join private match") }
    } else {
        Text(if (current.tug) "Your tug handoff is open." else "An invitation or a match is open. Your solo crossing is saved.")
        Button(enabled = enabled, onClick = { read(RoomRead.Latest(current.id)) }) { Text("Resume room") }
    }
    val completed = list.rooms.filter { it.complete }
    if (completed.isNotEmpty()) {
        HorizontalDivider()
        Text("Recent replays", style = MaterialTheme.typography.titleMedium, color = Lamp)
        completed.forEach { item ->
            TextButton(enabled = enabled, onClick = { read(RoomRead.Latest(item.id)) }) {
                Text("${if (item.tug) "Tug" else "Match"} ${item.id.take(6)}   ·   Until ${deadlineLabel(item.deadline)}")
            }
        }
    }
    TextButton(enabled = enabled, onClick = { read(RoomRead.Index) }) {
        Text(if (enabled) "Refresh rooms" else "Contacting the harbor…")
    }
}

@Composable
private fun RoomDetail(
    room: Room, side: Dp, reduced: Boolean, enabled: Boolean,
    read: (RoomRead) -> Unit, write: (RoomWrite) -> Unit,
) {
    room.previous?.let { prior ->
        val outcome = when (prior.current.outcome) {
            Outcome.Rescued -> "Docked in ${prior.turn}"
            Outcome.Exhausted -> "Out of moves"
            Outcome.Collision -> "Collision"
            Outcome.Active -> error("Expected a finished crossing")
        }
        var show by remember(prior.level) { mutableStateOf(false) }
        Text("${prior.name}   ·   $outcome", color = Lamp)
        TextButton(onClick = { show = !show }) { Text(if (show) "Hide last turn" else "See last turn") }
        if (show) {
            var chart by remember { mutableStateOf(false) }
            Harbor(prior, prior.turn, false, null, {}, { chart = true }, Modifier.width(side))
            Text(prior.event(prior.turn))
            TextButton(onClick = { chart = true }) { Text("Read last position") }
            if (chart) Chart(prior, prior.current) { chart = false }
        }
        HorizontalDivider()
    }
    when (room.status) {
        RoomStatus.Inviting -> {
            Station(lit = false, depart = false)
            Text(if (room.tug) "Tug ready for handoff" else "Waiting for Player 2", style = MaterialTheme.typography.headlineSmall)
            Text("Give this one-use code to your partner. The first guest to enter it takes the seat.")
            SelectionContainer {
                val invite = requireNotNull(room.invite)
                val display = invite.removePrefix("T").chunked(4).joinToString(" ")
                Text(if (room.tug) "T $display" else display,
                    fontFamily = FontFamily.Monospace, fontSize = 25.sp, color = Lamp)
            }
            Text(if (room.tug) "Ask your partner to enter the complete T code in Private rooms and accept the handoff."
                else "On their phone, open Private rooms, enter the code and choose Join private match.")
            WaitMessage()
        }
        RoomStatus.Submitted -> {
            Station(lit = true, depart = false)
            Text(if (room.tug) "Tug accepted" else "All three crossings saved", style = MaterialTheme.typography.headlineSmall)
            Text(if (room.tug) "Your partner is steering. The shared route will appear when the crossing ends."
                else "Both players can compare routes once your partner finishes. You can return to the harbor now.")
            WaitMessage()
        }
        RoomStatus.Playing -> if (room.tug) TugPlay(room, side, reduced, enabled, write)
            else PlayRoom(room, side, reduced, enabled, write)
        RoomStatus.Complete -> {
            if (room.tug) TugReview(requireNotNull(room.board), side)
            else Scorecard(requireNotNull(room.sheet), Modifier.width(side), onlineSeat = room.player)
            TextButton(onClick = { read(RoomRead.Index) }, enabled = enabled) { Text("Back to rooms") }
        }
    }
}

@Composable
private fun WaitMessage() {
    Text("This screen checks for changes for two minutes. Use Refresh at any time.",
        color = Mist, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun PlayRoom(room: Room, side: Dp, reduced: Boolean, enabled: Boolean, write: (RoomWrite) -> Unit) {
    val seat = requireNotNull(room.sheet?.current)
    val board = seat.board
    val openedAt = remember { board.turn }
    var chosen by remember(room.revision) { mutableStateOf<Direction?>(null) }
    var cell by remember(room.revision) { mutableStateOf<Int?>(null) }
    var chart by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Player ${seat.player}   ·   Crossing ${seat.round} of 3", color = Mint)
            Text(board.name, style = MaterialTheme.typography.titleLarge)
        }
        TextButton(onClick = { chart = true }) { Text("Map") }
    }
    Text("Dock and hold the pad   ·   ${board.turn} / ${board.limit}")
    Objectives(board, board.current)
    board.notice(board.turn)?.let { Text(it, color = Lamp) }
    Harbor(board, board.turn, !reduced && board.turn > openedAt, chosen,
        { if (enabled && it in board.legal) chosen = it }, { cell = it }, Modifier.width(side))
    cell?.let { Text("${it.cell()} · ${board.contents(it, board.current)}", color = Lamp) }
    Text(if (enabled) board.event(board.turn) else "Waiting for the service. Showing the last accepted turn.",
        Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = Mist)
    Directions(board, chosen, enabled, !enabled, true, { chosen = it }, {
        chosen?.let { write(RoomWrite.Move(room.id, room.player, room.revision, it)) }
    })
    if (chart) Chart(board, board.current) { chart = false }
}
