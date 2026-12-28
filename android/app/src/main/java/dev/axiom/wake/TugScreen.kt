package dev.axiom.wake

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun OfferRoute(source: Receipt, enabled: Boolean, write: (RoomWrite) -> Unit) {
    var preview by remember(source.attemptId) { mutableStateOf(false) }
    val orders = source.view.frames.mapNotNull { it.direction }
    Text("Leave a tug · ${source.view.name}", color = Lamp, style = MaterialTheme.typography.titleMedium)
    Text(orders.joinToString("   ") { it.symbol }, color = Mint, style = MaterialTheme.typography.headlineSmall)
    OutlinedButton(enabled = enabled, onClick = { preview = true }) { Text("Preview handoff") }
    if (preview) {
        val directions = orders.joinToString(" · ") { it.label }
        Confirm("Offer these ${orders.size} moves?",
            "$directions\n\nOne guest with the code can use these orders on a new board. Your original board and guest identity stay private. Both players can review the partner’s finished crossing. You can cancel in Private rooms.",
            { preview = false }) { write(RoomWrite.Create(source = source.attemptId)) }
    }
    HorizontalDivider()
}

@Composable
private fun TugStrip(board: Board, turn: Int, replay: Boolean = false) {
    val line = requireNotNull(board.recording)
    val highlighted = if (replay) turn - 1 else turn
    Text("Recorded tug · ${turn}/${line.size}", color = Copper)
    Text(line.mapIndexed { index, d -> if (index == highlighted) "[${d.symbol}]" else d.symbol }.joinToString("   "),
        style = MaterialTheme.typography.titleLarge, color = Lamp)
    Text(line.joinToString(" · ") { it.label }, style = MaterialTheme.typography.bodySmall)
    line.getOrNull(highlighted)?.let {
        Text(if (replay) "Recorded order · ${it.label}" else "Next tug order · ${it.label}", color = Mist)
    }
}

@Composable
internal fun TugPlay(
    room: Room, side: Dp, reduced: Boolean, enabled: Boolean, write: (RoomWrite) -> Unit,
) {
    val confirmed = requireNotNull(room.board)
    var placement by remember(room.id, room.revision) { mutableStateOf<Int?>(null) }
    val board = confirmed.withPlacement(placement)
    val openedAt = remember(room.id) { confirmed.turn }
    var chooser by remember { mutableStateOf(false) }
    var chart by remember { mutableStateOf(false) }
    var choice by remember(room.revision, placement) { mutableStateOf<Direction?>(null) }
    var inspected by remember(room.revision, placement) { mutableStateOf<Int?>(null) }
    val ready = enabled && board.wall != null
    Text("A borrowed wake", style = MaterialTheme.typography.headlineSmall)
    Text("Get the boat into the square and the tug into the circle on the last move. A blocked tug order is spent.")
    TugStrip(board, board.turn)
    Objectives(board, board.current)
    Harbor(board, board.turn, !reduced && board.turn > openedAt, choice,
        { if (ready && it in board.legal) choice = it }, { inspected = it }, Modifier.width(side))
    inspected?.let { Text(board.explainCell(it, board.current), color = Lamp) }
    if (board.turn == 0) {
        Button(onClick = { chooser = true }, enabled = enabled) {
            Text(placement?.let { "Move pontoon from ${it.cell()}" } ?: "Place pontoon")
        }
        Text("The pontoon locks when you confirm your first direction.", color = Mist)
    }
    TextButton(onClick = { chart = true }) { Text("Help") }
    if (!enabled || board.turn > 0) Text(if (enabled) board.event(board.turn) else "Waiting for confirmation…",
        Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    Directions(board, choice, ready, !enabled, true, { choice = it }) {
        choice?.let { write(RoomWrite.Move(room.id, room.player, room.revision, it, pontoon = placement)) }
    }
    if (chooser) Pontoon(board, { chooser = false }) { placement = it }
    if (chart) Chart(board, board.current) { chart = false }
}

@Composable
internal fun TugReview(board: Board, side: Dp) {
    val stop = board.pontoonTurn()
    var index by remember(board) { mutableIntStateOf(if (stop > 0) stop else board.turn) }
    val frame = board.frames[index]
    var map by remember { mutableStateOf(false) }
    Text(when (board.current.outcome) {
        Outcome.Rescued -> "The gate opened"
        Outcome.Collision -> "The boats collided"
        else -> "The gate stayed closed"
    }, style = MaterialTheme.typography.headlineSmall)
    Text("Shared replay · No ranking", color = Mint)
    TugStrip(board, index, replay = true)
    if (index == stop) Text("The pontoon stopped this order.", color = Lamp)
    else if (stop > 0) TextButton(onClick = { index = stop }) { Text("Show pontoon contact · Turn $stop") }
    Harbor(board, index, false, null, {}, { map = true }, Modifier.width(side))
    Text(if (index == 0) "Pontoon at ${board.wall?.cell()}." else board.event(index), color = Mist)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(enabled = index > 0, onClick = { index-- }) { Text("Previous") }
        OutlinedButton(onClick = { map = true }) { Text("Help") }
        TextButton(enabled = index < board.turn, onClick = { index++ }) { Text("Next") }
    }
    if (map) Chart(board, frame) { map = false }
}

/** A boundary stop is not the player's intervention. Avoid wrapping across rows. */
internal fun Board.pontoonTurn(): Int {
    val cell = wall ?: return -1
    return frames.indexOfFirst { frame ->
        val direction = frame.response
        frame.blocked && direction != null &&
            frame.sentinel % 5 + direction.dx == cell % 5 &&
            frame.sentinel / 5 + direction.dy == cell / 5
    }
}
