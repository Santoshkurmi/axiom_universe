package dev.axiom.wake

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag

@Composable
internal fun Routes(state: PlayState, reduced: Boolean, setReduced: (Boolean) -> Unit,
    close: () -> Unit, model: WakeModel, mirror: () -> Unit, delete: () -> Unit) {
    val book = state.game?.book ?: return
    val completed = if (state.online) state.remote?.completed.orEmpty() else book.best.keys
    var tab by rememberSaveable { mutableStateOf("Stations") }
    val tabs = if (state.online) listOf("Stations", "Options") else listOf("Stations", "Logbook", "Options")
    AlertDialog(onDismissRequest = close,
        title = { Text("Harbor   •   ${completed.size}/${stops.size} lit") },
        text = {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    tabs.forEach { name ->
                        TextButton(onClick = { tab = name }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text(name, color = if (tab == name) Mint else Mist)
                        }
                    }
                }
                HorizontalDivider()
                key(tab) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        when (tab) {
                            "Stations" -> {
                                Text(if (state.online) "Connected guest" else "On this device",
                                    Modifier.padding(vertical = 8.dp), color = Copper)
                                state.remote?.let { remote ->
                                    Button(enabled = !state.busy && state.error == null, onClick = {
                                        close()
                                        model.readRoom(RoomRead.Index)
                                    }) { Text("Private rooms · 2 phones") }
                                    GuestWeeks(remote.harbor, !state.busy && state.error == null) {
                                        close()
                                        model.weekly(it)
                                    }
                                }
                                if (!state.online) OutlinedButton(onClick = mirror, enabled = !state.busy) {
                                    Text("Friendly series · 2 players")
                                }
                                if (!state.online) TrainEntry(book, !state.busy) {
                                    close()
                                    model.launch(book.train.stop)
                                }
                                if (!state.online) book.recommendation()?.let { next ->
                                    Text(next.reason, color = Mist)
                                    TextButton(enabled = !state.busy, onClick = { close(); model.launch(next.level) }) {
                                        Text("Try ${next.level.stopName()}")
                                    }
                                }
                                stops.forEach { (level, name) ->
                                    if (level == 9) {
                                        HorizontalDivider()
                                        Text("Second line", Modifier.padding(vertical = 8.dp), color = Copper)
                                    }
                                    val best = if (state.online) null else book.best[level]
                                    TextButton(onClick = {
                                        close()
                                        model.launch(level)
                                    }, enabled = !state.busy && state.error == null,
                                        modifier = Modifier.fillMaxWidth()) {
                                        Text("${stationLabel(level)}    $name", Modifier.weight(1f), color = Ivory)
                                        if (level in completed) Text(if (best == null) "✓" else "✓ ${best.moves.size}", color = Mint)
                                        else if (state.online) state.remote?.harbor?.routes?.find { it.level == level }?.let {
                                            Text("Turn ${it.revision}", color = Mist)
                                        }
                                    }
                                }
                                if (!state.online) {
                                    HorizontalDivider()
                                    Text("Local challenges", Modifier.padding(vertical = 8.dp), color = Copper)
                                    OutlinedButton(onClick = { close(); model.launch(7) }, enabled = !state.busy) {
                                        Text(if (book.attempts.containsKey(7)) "Resume drift practice" else "Try drift practice")
                                    }
                                    if (book.attempts.containsKey(7)) {
                                        TextButton(onClick = { close(); model.newPractice() }, enabled = !state.busy) {
                                            Text("Replace practice board")
                                        }
                                    }
                                    TextButton(onClick = { close(); model.launch(8) }, enabled = !state.busy) {
                                        Text("The echo tug • Studio recording")
                                    }
                                }
                            }
                            "Logbook" -> {
                                if (book.passengerSaved) Text("Passenger rescued", color = Lamp)
                                AtlasEntries(book, !state.busy) { save, turn -> close(); model.showRecord(save, turn) }
                                SavedEndings(book.train, !state.busy) { close(); model.showRecord(it) }
                                val routes = book.savedRoutes()
                                Text("Saved routes", Modifier.padding(vertical = 8.dp), color = Copper)
                                if (routes.isEmpty()) Text("Finish a rescue or branch from a turn to keep its route here.")
                                routes.forEach { (title, save) ->
                                    TextButton(enabled = !state.busy, onClick = { close(); model.showRecord(save) }) {
                                        Text("$title   ·   ${save.moves.joinToString(" ") { it.symbol }}")
                                    }
                                }
                            }
                            "Options" -> {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Reduce motion", Modifier.weight(1f))
                                    Switch(checked = reduced, onCheckedChange = setReduced, modifier = Modifier.testTag("motion"))
                                }
                                if (state.online) {
                                    Text("Station and weekly attempts resume separately. Local progress stays on this device.")
                                    TextButton(onClick = { close(); model.connect() }, enabled = !state.busy) { Text("Refresh harbor") }
                                    Button(onClick = { close(); model.resume() }, enabled = !state.busy) { Text("Play locally") }
                                    TextButton(onClick = delete, enabled = !state.busy) { Text("Delete online guest") }
                                } else {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Route suggestions", Modifier.weight(1f))
                                        Switch(checked = book.suggest, enabled = !state.busy, onCheckedChange = model::suggestions)
                                    }
                                    Text("Progress saves locally after every move. Choose a route to resume it.")
                                    if (BuildConfig.API_ORIGIN.isNotEmpty()) {
                                        HorizontalDivider(Modifier.padding(vertical = 12.dp))
                                        Text("Optional online guest", color = Copper)
                                        Text("Connect to start or resume a separate 30-day guest session. Only online moves go to the server.")
                                        Button(enabled = !state.busy, onClick = { close(); model.connect() }) { Text("Connect as guest") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = close) { Text("Back to water") } })
}

@Composable
internal fun Chart(board: Board, frame: Frame, close: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text("Station map") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(board.describe(frame))
                Text("The triangle is your skiff. Steer with the arrows or swipe the water, then confirm. " +
                    "The split ring is the ${board.companionName}. An obstruction can stop its move. " +
                    "Sharing a cell or swapping places ends the rescue.")
                if (board.recording != null) {
                    Text("The tug follows ${board.limit} recorded orders, one per move. Place a pontoon before the first move to block one of them. Dock while the tug holds the pad on the final move.")
                    if (board.passenger != null) Text("Pick up the passenger at B4 for the full rescue.")
                }
                if (board.level == 5 || board.level == 9) Text("The ring turns either left or right for this crossing.")
                board.notice(board.frames.indexOf(frame))?.let { Text(it) }
                if (board.level == 6) Text("The ring turns clockwise. The passenger is optional.")
                for (row in 0..4) {
                    Text("Row ${row + 1}", color = Lamp)
                    Text((row * 5..row * 5 + 4).joinToString("\n") { "${it.cell()}   ${board.contents(it, frame)}" })
                }
            }
        }, confirmButton = { TextButton(onClick = close) { Text("Close map") } })
}

@Composable
internal fun Confirm(title: String, detail: String, close: () -> Unit, accept: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text(title) }, text = { Text(detail) },
        confirmButton = { TextButton(onClick = { close(); accept() }) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}


internal fun Logbook.savedRoutes(): List<Pair<String, Save>> = buildList {
    lastBranch?.let { add("Before branching" to it) }
    passengerRoute?.let { add("Passenger" to it) }
    echo?.let { add("Echo tug" to it) }
    lastPractice?.let { add("Practice" to it) }
    best.toSortedMap().forEach { (level, save) -> add(stops.getValue(level) to save) }
}

@Composable
internal fun Pontoon(board: Board, close: () -> Unit, place: (Int?) -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text("Place one pontoon") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Choose an empty cell. Both boats stop at the pontoon. You can move it until the first turn.")
                for (row in 0..4) {
                    Row(Modifier.fillMaxWidth()) {
                        for (col in 0..4) {
                            val cell = row * 5 + col
                            val selected = cell == board.wall
                            TextButton(enabled = board.canPlace(cell), onClick = { close(); place(cell) },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text(if (selected) "✓${cell.cell()}" else cell.cell())
                            }
                        }
                    }
                }
                board.wall?.let {
                    TextButton(onClick = { close(); place(null) }) { Text("Remove pontoon") }
                }
            }
        }, confirmButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable
private fun GuestWeeks(harbor: GuestHarbor, enabled: Boolean, open: (String) -> Unit) {
    val feature = harbor.featured
    val current = harbor.weeks.find { it.week == feature.week }
    Text("Week of ${feature.week}", color = Lamp)
    Button(onClick = { open(feature.week) }, enabled = enabled) {
        Text((if (current == null) "Start " else "Resume ") + feature.level.stopName())
    }
    if (current?.cleared == true) Text("Weekly rescue complete", color = Mint)
    for (slot in harbor.weeks.filter { it.week != feature.week }) {
        TextButton(enabled = enabled, onClick = { open(requireNotNull(slot.week)) }) {
            Text("${slot.week}  ·  ${slot.level.stopName()}" + if (slot.cleared) " ✓" else "")
        }
    }
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
}
