package dev.axiom.wake

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Idea(val title: String, val detail: String) {
    @SerialName("pier_stop")
    Pier("Hold at the pier", "An obstruction held the other craft while the skiff continued."),
    @SerialName("vacated_cell")
    Follow("Follow through", "The skiff entered the cell the sentinel or tug just left."),
    @SerialName("passenger")
    Passenger("Bring someone along", "A detour brought a passenger aboard before docking."),
    @SerialName("second_arrival")
    Return("Leave the berth", "The skiff left the berth and returned later with the pad powered."),
    @SerialName("delayed_order")
    Delay("One move behind", "The sentinel responded to the previous order while the skiff changed direction."),
    @SerialName("switch")
    Switch("Change of course", "The third order turned the sentinel left after two clockwise responses."),
}

@Serializable
data class Fact(val idea: Idea, val turn: Int)

@Serializable
data class Example(val route: Save, val turn: Int)

@Serializable
data class Atlas(val examples: Map<Idea, List<Example>> = emptyMap()) {
    /** One example per board, at most two boards per idea. Never store unfinished attempts here. */
    fun observe(result: LocalTurn): Atlas {
        if (result.board.current.outcome != Outcome.Rescued || result.facts.isEmpty()) return this
        val next = examples.toMutableMap()
        result.facts.forEach { (idea, turn) ->
            require(turn in 1..result.board.turn)
            val saved = next[idea].orEmpty()
            if (saved.size < 2 && saved.none { it.route.level == result.save.level }) {
                next[idea] = saved + Example(result.save, turn)
            }
        }
        return Atlas(next)
    }
}

internal fun Int.stopName(): String = when (this) {
    in journeyStops -> lineName()
    7 -> "Drift practice"
    8 -> "Echo tug"
    else -> stops[this] ?: "Saved crossing"
}

internal data class Suggestion(val level: Int, val reason: String)

internal fun Logbook.recommendation(): Suggestion? {
    if (!suggest || best.isEmpty()) return null
    // Keep this explainable. Nothing about the suggestion changes an existing board.
    if (2 in best && 4 !in best) return Suggestion(4, "Try the pier from another side.")
    if (5 in best && 9 !in best) return Suggestion(9, "Read a new machine behind a pier.")
    if (3 in best && 10 !in best) return Suggestion(10, "Move through a cell as it clears.")
    if (12 in best && 14 !in best) return Suggestion(14, "Watch the timing of a rule change.")
    val next = stops.keys.firstOrNull { it !in best } ?: return null
    return Suggestion(next, "The next unlit station on your line.")
}

@Composable
internal fun AtlasEntries(book: Logbook, enabled: Boolean, open: (Save, Int) -> Unit) {
    Text("Discovery Atlas", Modifier.padding(vertical = 8.dp), color = Copper)
    val examples = book.atlas?.examples.orEmpty()
    if (examples.isEmpty()) Text("After a rescue, return here to see a move that mattered.")
    examples.forEach { (idea, records) ->
        Text(idea.title, color = Lamp, style = MaterialTheme.typography.titleMedium)
        Text(idea.detail, style = MaterialTheme.typography.bodyMedium)
        if (records.size == 2) Text("Seen in two crossings", color = Mint)
        records.forEach { (route, turn) ->
            TextButton(onClick = { open(route, turn) }, enabled = enabled) {
                Text("${route.level.stopName()}  ·  Turn $turn")
            }
        }
    }
    HorizontalDivider()
}
