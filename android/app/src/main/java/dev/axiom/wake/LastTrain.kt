package dev.axiom.wake

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable

internal const val SIGNAL = 15
internal const val TICKET = 16
internal const val UNDERPASS = 17
internal const val TOWER = 18
internal const val SURFACE = 19
internal val journeyStops = SIGNAL..SURFACE

@Serializable
data class Journey(val surge: Int?, val onward: List<Int>)

@Serializable
data class Arrival(val ticket: Save, val finish: Save)

@Serializable
data class TrainLog(
    val stop: Int = SIGNAL,
    val endings: Map<Int, Arrival> = emptyMap(),
) {
    fun record(book: Logbook, result: LocalTurn): TrainLog {
        val level = result.save.level
        if (level !in journeyStops) return this
        require(stop == level)
        if (level < UNDERPASS || result.board.current.outcome != Outcome.Rescued) return this
        val ending = Arrival(book.attempts.getValue(TICKET), result.save)
        return copy(endings = endings + (level to ending))
    }
}

internal fun Int.lineName(): String = when (this) {
    SIGNAL -> "Signal house"
    TICKET -> "Ticket hall"
    UNDERPASS -> "Dry underpass"
    TOWER -> "Signal tower"
    SURFACE -> "Surface railway"
    else -> error("Invalid train stop")
}

internal fun Board.trainNotice(turn: Int): String = when (level) {
    SIGNAL -> "Stop 1 of 3 · Bring the ferry back to the flooded station."
    TICKET -> if (frames[turn].pickedUp) "Surveyor aboard · Tide marks available ahead."
        else "Stop 2 of 3 · Collect the surveyor at B4 for a forecast, or dock without them for a brace."
    UNDERPASS -> if (turn >= requireNotNull(journey?.surge)) "The brace held. The ring still turns clockwise."
        else "Stop 3 of 3 · Your brace will absorb one surge. The ring turns clockwise."
    TOWER -> {
        val surge = requireNotNull(journey?.surge)
        if (turn < surge) "Stop 3 of 3 · On turn $surge the tide sends the ring east. Otherwise it turns clockwise."
        else "The tide sent the ring east on turn $surge. Clockwise steering resumes."
    }
    SURFACE -> "Stop 3 of 3 · The longer route costs two extra turns. No tide on this line."
    else -> error("Missing journey")
}

@Composable
internal fun TrainEntry(book: Logbook, enabled: Boolean, open: () -> Unit) {
    val train = book.train
    val active = book.attempts.containsKey(train.stop)
    Text("Last Train · ${train.endings.size}/3 endings", color = Lamp)
    Text(if (active) "Return to ${train.stop.lineName()}." else "Three linked rescues. Your choice at the ticket hall changes the final crossing.",
        style = MaterialTheme.typography.bodyMedium)
    OutlinedButton(enabled = enabled, onClick = open) {
        Text(if (active) "Resume expedition" else "Start expedition")
    }
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
}

@Composable
internal fun TrainOutcome(board: Board, model: WakeModel, busy: Boolean, routes: () -> Unit) {
    val onward = requireNotNull(board.journey).onward
    Text(when (board.level) {
        SIGNAL -> "The ferry is running. The ticket hall is open."
        TICKET -> if (board.current.pickedUp) "The surveyor knows when the tide turns."
            else "You reached the workshop in time to fit a brace."
        UNDERPASS -> "You held the pumps steady. The train takes the dry underpass."
        TOWER -> "The surveyor’s forecast paid off. The tower signals the train home."
        else -> "The last train crosses the rooftops. The surface line is open."
    }, color = Lamp)
    for (next in onward) {
        Button(onClick = { model.travel(next) }, enabled = !busy) {
            Text(when (next) {
                TICKET -> "Continue to ticket hall"
                TOWER -> "Read tide marks · 4 moves"
                UNDERPASS -> "Use the brace · 4 moves"
                else -> "Surface route · 6 moves"
            })
        }
    }
    if (onward.isEmpty()) {
        Button(onClick = { model.travel(TICKET) }, enabled = !busy) { Text("Revisit the ticket hall") }
        TextButton(onClick = routes) { Text("Return to harbor") }
    }
}

@Composable
internal fun SavedEndings(train: TrainLog, enabled: Boolean, open: (Save) -> Unit) {
    if (train.endings.isEmpty()) return
    Text("Last Train endings", color = Lamp)
    for ((level, arrival) in train.endings.toSortedMap()) {
        Text(level.lineName(), color = Mint)
        TextButton(enabled = enabled, onClick = { open(arrival.ticket) }) { Text("Replay ticket hall choice") }
        TextButton(enabled = enabled, onClick = { open(arrival.finish) }) { Text("Replay final crossing") }
    }
    HorizontalDivider()
}
