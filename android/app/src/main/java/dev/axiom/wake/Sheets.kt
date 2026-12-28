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
internal fun Chart(
    board: Board, frame: Frame, guide: (() -> Unit)? = null, close: () -> Unit,
) {
    var coordinates by rememberSaveable { mutableStateOf(false) }
    AlertDialog(onDismissRequest = close, title = { Text(if (coordinates) "Station map" else "How to play") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (coordinates) {
                    Text(board.describe(frame))
                    for (row in 0..4) {
                        Text("Row ${row + 1}", color = Lamp)
                        Text((row * 5..row * 5 + 4).joinToString("\n") { "${it.cell()}   ${board.contents(it, frame)}" })
                    }
                } else {
                    Text("Light both signals", color = Lamp, style = MaterialTheme.typography.titleMedium)
                    Objectives(board, frame)
                    Text("Move the white boat into the white square. Get the orange ${board.companionName} into the orange circle at the same time.")
                    Text("One arrow moves both", color = Lamp, style = MaterialTheme.typography.titleMedium)
                    Text("Tap an arrow or swipe on the water. The boat follows that direction when you confirm.")
                    Text(board.steeringRule())
                    if (board.recording != null) {
                        Text("Place a pontoon before the first move. Match both targets on move ${board.limit}.")
                    }
                    if (board.passenger != null) Text("Pick up the passenger at ${board.passenger.cell()} by crossing that cell.")
                    Text("A wall or the edge can stop the ${board.companionName}. Keep the pieces apart. Meeting or swapping places ends the attempt.")
                    board.notice(board.frames.indexOf(frame))?.let { Text(it) }
                    if (guide != null) Button(onClick = guide) { Text("Guide me on this board") }
                }
                TextButton(onClick = { coordinates = !coordinates }) {
                    Text(if (coordinates) "Back to rules" else "Show station map")
                }
            }
        }, confirmButton = { TextButton(onClick = close) { Text("Back to game") } })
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
