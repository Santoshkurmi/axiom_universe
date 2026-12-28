package dev.axiom.wake

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Use the exact same silhouettes as the water, including the gap in the orange ring. */
@Composable
internal fun Objectives(board: Board, frame: Frame) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val boatHome = frame.skiff == board.berth
        val ringHome = frame.sentinel == board.pad
        val name = board.companionName.replaceFirstChar { it.uppercase() }
        if (maxWidth.value / LocalDensity.current.fontScale < 320) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PairKey("Boat", "Square", false, boatHome, Modifier.fillMaxWidth())
                PairKey(name, "Circle", true, ringHome, Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PairKey("Boat", "Square", false, boatHome, Modifier.weight(1f))
                PairKey(name, "Circle", true, ringHome, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PairKey(piece: String, goal: String, round: Boolean, home: Boolean, modifier: Modifier) {
    val color = if (home) Mint else if (round) Copper else Ivory
    Surface(modifier.clearAndSetSemantics {
        contentDescription = if (home) "$piece is on the $goal. Signal lit." else "Move the $piece to the $goal."
    }, color = if (home) Mint.copy(alpha = .14f) else Water.copy(alpha = .62f),
        shape = MaterialTheme.shapes.small, contentColor = color) {
        Row(Modifier.padding(horizontal = 5.dp).heightIn(min = 38.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Canvas(Modifier.size(24.dp)) {
                if (round) ringMark(center, size.width * 1.28f) else boatMark(center, size.width * 1.32f)
            }
            Text(piece, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(if (home) " ✓ " else " → ", style = MaterialTheme.typography.labelLarge)
            Canvas(Modifier.size(21.dp)) { target(center, size.width, round, home) }
            Text(goal, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
