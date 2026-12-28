package dev.axiom.wake

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val lessonPath = listOf(Direction.North, Direction.East, Direction.East, Direction.North)

internal data class Lesson(
    val suggested: Direction?,
    val preview: Frame?,
    val title: String,
    val detail: String,
    val undo: Int = 0,
)

internal val PlayState.canGuide: Boolean
    get() = !online && review == null && preview == null && error == null &&
        board?.level == 1 && board?.current?.outcome != Outcome.Rescued

/** Compare the accepted history to the teaching route, never to a tap count. */
internal fun Board.guidedTurns(): Int {
    require(level == 1)
    return lessonPath.indices.firstOrNull { frames.getOrNull(it + 1)?.direction != lessonPath[it] }
        ?: lessonPath.size
}

private fun Board.forecast(f: Frame): String {
    if (f.outcome == Outcome.Collision) return "These moves would bring the pieces together. Choose a different arrow."
    val boat = "Your boat will move ${f.direction?.plain}."
    if (f.blocked) {
        val obstacle = if (f.hitWall(wall)) "wall" else "edge"
        return "$boat The $obstacle will keep the ring still."
    }
    return "$boat The ring will move ${f.response?.plain}."
}

internal fun PlayState.lesson(enabled: Boolean, requested: Boolean = false): Lesson? {
    val local = game ?: return null
    if (!enabled || !canGuide || (!requested && 1 in local.book.best)) return null
    val b = local.board
    val step = b.guidedTurns()
    val undo = b.turn - step
    val direction = if (undo == 0) lessonPath.getOrNull(step) else null
    val preview = local.previews.firstOrNull { it.direction == (selection ?: direction) }
    if (undo > 0) {
        val outcome = when {
            b.current.outcome != Outcome.Active -> b.outcomeReason(b.current)
            selection != null && preview != null -> b.forecast(preview)
            else -> b.event(b.turn)
        }
        return Lesson(null, preview, "Try a different path", outcome, undo)
    }
    if (direction == null) return null
    if (selection != null) {
        val title = if (selection == direction) "Tap Confirm ${direction.wire}" else "Try ${direction.label} to follow the guide"
        return Lesson(direction, preview, title, preview?.let { b.forecast(it) }
            ?: "Nothing moves until you confirm. You can still change your choice.")
    }
    val detail = when (step) {
        0 -> "One arrow moves both. Your boat goes up, and the orange ring goes right."
        1 -> "The ring turns your arrow 90° clockwise. Move right and it goes down."
        2 -> "The boat is on the orange circle. Move right again to make room for the ring."
        else -> "One last move. The boat goes up into the square as the ring goes right into the circle."
    }
    return Lesson(direction, preview, "Tap ${direction.label} ${direction.symbol}", detail)
}

@Composable
internal fun Coach(
    lesson: Lesson, busy: Boolean, inspection: String?, skip: () -> Unit, restore: () -> Unit,
) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = Water.copy(alpha = .58f)) {
        Column(Modifier.padding(start = 12.dp, end = 8.dp, bottom = 10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (busy) "Saving your move…" else lesson.title,
                    Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    color = Mint, fontWeight = FontWeight.Bold)
                TextButton(onClick = skip, enabled = !busy) { Text("Skip guide", color = Mist) }
            }
            Text(inspection ?: lesson.detail,
                Modifier.padding(end = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium, color = if (inspection == null) Ivory else Lamp)
            if (lesson.undo > 0) {
                OutlinedButton(enabled = !busy, onClick = restore) {
                    Text(if (lesson.undo == 1) "Undo 1 move" else "Undo ${lesson.undo} moves")
                }
            }
        }
    }
}
