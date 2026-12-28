package dev.axiom.wake

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val stops = listOf("Two lights", "The other berth", "The meeting", "Breakwater",
    "The silent crossing", "The second passenger")

@Composable
internal fun Routes(state: PlayState, reduced: Boolean, setReduced: (Boolean) -> Unit,
    close: () -> Unit, model: WakeModel) {
    val book = state.game?.book ?: return
    AlertDialog(onDismissRequest = close,
        title = { Text("Harbor   •   ${book.best.size}/6 lit") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("On this device", color = Copper)
                stops.forEachIndexed { i, name ->
                    val level = i + 1
                    val best = book.best[level]
                    TextButton(onClick = { close(); model.launch(level) }, enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth()) {
                        Text("0$level    $name", Modifier.weight(1f), color = Ivory)
                        if (best != null) Text("✓ ${best.moves.size}", color = Mint)
                    }
                }
                if (book.passengerSaved) Text("Passenger rescued", color = Lamp)
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Reduce motion", Modifier.weight(1f))
                    Switch(checked = reduced, onCheckedChange = setReduced)
                }
                Text("Progress saves locally after every move. Choose a route to resume it.")
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Back to water") } })
}

@Composable
internal fun Chart(board: Board, frame: Frame, close: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text("Station map") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(board.describe(frame))
                Text("The triangle is your skiff. Steer with the arrows or swipe the water, then confirm. " +
                    "The split ring is the sentinel. A wall can stop its move. " +
                    "Sharing a cell or swapping places ends the rescue.")
                if (board.level == 5) Text("The ring turns either left or right for this crossing.")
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
