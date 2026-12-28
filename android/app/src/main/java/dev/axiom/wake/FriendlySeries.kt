package dev.axiom.wake

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
internal fun FriendlySeries(reduced: Boolean, close: () -> Unit, model: MirrorModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    val seat = state.sheet?.current
    // Never persist reveal state. A seat change, pause or configuration change covers the board.
    var revealed by remember(seat?.player, seat?.round) { mutableStateOf(false) }
    var replace by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { revealed = false }
    BackHandler {
        if (revealed) revealed = false else close()
    }
    Surface(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.safeDrawingPadding().padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center) {
            val side = minOf(maxWidth, (maxHeight - 390.dp).coerceAtLeast(226.dp), 400.dp)
            key(seat?.player, seat?.round, revealed) {
                Column(Modifier.widthIn(max = 540.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("MIRROR   /   FRIENDLY", Modifier.weight(1f), color = Copper,
                            style = MaterialTheme.typography.labelLarge)
                        TextButton(onClick = close) { Text("Save & exit") }
                    }
                    when {
                        state.failed -> {
                            Text("Could not restore this match. Your individual rescues are separate.")
                            Button(onClick = { model.update() }, enabled = !state.busy) { Text("Reload match") }
                        }
                        state.sheet == null -> Text("Opening the series…")
                        seat == null -> Scorecard(requireNotNull(state.sheet), Modifier.width(side))
                        !revealed -> {
                            Station(lit = true, depart = false)
                            Text("Player ${seat.player}", style = MaterialTheme.typography.headlineLarge)
                            Text("Crossing ${seat.round} of 3", color = Mint)
                            Text("Pass the phone to Player ${seat.player}. The other player should look away.")
                            Text("Play three boards each. A rescue beats a miss. If both dock, fewer moves wins. Ties earn half a point each. No timer or retries.",
                                style = MaterialTheme.typography.bodyMedium, color = Mist)
                            Text("On this phone only · No ranking", color = Lamp)
                            Button(enabled = !state.busy, onClick = { revealed = true }) {
                                Text("Show my board")
                            }
                        }
                        else -> {
                            val board = seat.board
                            val openedAt = remember { board.turn }
                            var choice by remember(board.turn) { mutableStateOf<Direction?>(null) }
                            var cell by remember(board.turn) { mutableStateOf<Int?>(null) }
                            var chart by remember { mutableStateOf(false) }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("P${seat.player} · ${board.name}", Modifier.weight(1f),
                                    style = MaterialTheme.typography.titleMedium)
                                TextButton(onClick = { chart = true }) { Text("Map") }
                                TextButton(onClick = { revealed = false }) { Text("Cover") }
                            }
                            Text("Dock and power the pad   ·   ${board.turn} / ${board.limit}")
                            Objectives(board, board.current)
                            board.notice(board.turn)?.let { Text(it, color = Lamp) }
                            Harbor(board, board.turn, !reduced && board.turn > openedAt, choice,
                                { if (!state.busy && it in board.legal) choice = it },
                                { cell = it }, Modifier.width(side))
                            cell?.let { Text("${it.cell()} · ${board.contents(it, board.current)}", color = Lamp) }
                            Text(board.event(board.turn), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = Mist)
                            Directions(board, choice, !state.busy, state.busy, false,
                                { choice = it }, { choice?.let { model.commit(seat, it) } })
                            if (chart) Chart(board, board.current) { chart = false }
                        }
                    }
                    if ((!revealed && state.sheet != null) || state.failed) {
                        TextButton(enabled = !state.busy, onClick = { replace = true }) { Text("New series") }
                    }
                }
            }
        }
    }
    if (replace) Confirm("Replace this series?", "Only this friendly match and its replays will be replaced.",
        { replace = false }) { revealed = false; model.update(fresh = true) }
}

@Composable
internal fun Scorecard(sheet: MatchSheet, boardSize: Modifier, onlineSeat: Int? = null) {
    val total = sheet.results.sumOf { it.firstHalves }
    Text(when {
        total == 3 -> "Series drawn"
        total > 3 -> "Player 1 wins"
        else -> "Player 2 wins"
    }, style = MaterialTheme.typography.headlineMedium)
    Text("Player 1   ${scoreText(total)}   —   ${scoreText(6 - total)}   Player 2", color = Mint)
    Text(if (onlineSeat == null) "Friendly result · Saved on this phone"
        else "You are Player $onlineSeat · Unranked", color = Mist)
    var round by rememberSaveable { mutableIntStateOf(0) }
    sheet.results.forEachIndexed { index, pair ->
        TextButton(onClick = { round = index }, modifier = Modifier.fillMaxWidth()) {
            Text("${index + 1}   ${pair.first.name}", Modifier.weight(1f), color = if (round == index) Lamp else Ivory)
            Text("${scoreText(pair.firstHalves)}   /   ${scoreText(2 - pair.firstHalves)}")
        }
    }
    HorizontalDivider()
    val pair = sheet.results[round]
    var second by remember(round) { mutableStateOf(false) }
    var turn by remember(round) { mutableIntStateOf(pair.divergence ?: 0) }
    val board = if (second) pair.second else pair.first
    val index = turn.coerceAtMost(board.turn)
    fun caption(b: Board) = if (b.current.outcome == Outcome.Rescued) "Docked in ${b.turn}" else "Missed"
    Text("P1 · ${caption(pair.first)}     P2 · ${caption(pair.second)}")
    Text(pair.divergence?.let { "First different move · Turn $it" } ?: "Same route", color = Lamp)
    Text("Player ${if (second) 2 else 1} · Turn $index of ${board.turn}")
    var chart by remember(round, second, index) { mutableStateOf(false) }
    Harbor(board, index, false, null, {}, { chart = true }, boardSize)
    TextButton(onClick = { chart = true }) { Text("Inspect this turn") }
    if (chart) Chart(board, board.frames[index]) { chart = false }
    Text(board.event(index), color = Mist)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { turn = index - 1 }, enabled = index > 0) { Text("Previous") }
        Button(onClick = { second = !second }) { Text(if (second) "Show P1" else "Show P2") }
        TextButton(onClick = { turn = index + 1 }, enabled = index < board.turn) { Text("Next") }
    }
}
