package dev.axiom.wake

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

class TurnCoverTest {
    @get:Rule val compose = createComposeRule()

    @Test fun handOffNeverShowsFirstPlayersMovesOrScores() {
        val file = object : Storage {
            var saved: String? = null
            override fun read() = saved
            override fun write(value: String) { saved = value }
            override fun clear() { saved = null }
        }
        val match = MatchStore(file, randomSeed = { 0 })
        match.advance()
        // Last rescue of the first seat, one east move from the gate.
        for (symbol in "NEENNWESNNEN") {
            match.advance(Direction.entries.single { it.label.first() == symbol })
        }
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val model = MirrorModel(app, match)
        compose.setContent { MaterialTheme { FriendlySeries(reduced = true, close = {}, model = model) } }
        compose.waitUntil(10_000) { model.state.value.sheet != null }
        compose.onNodeWithText("Player 1").assertExists()
        compose.onNodeWithText("East").assertDoesNotExist()
        compose.onNodeWithText("Show my board").performScrollTo().performClick()
        compose.onNodeWithText("Cover").performScrollTo().performClick()
        compose.onNodeWithText("East").assertDoesNotExist()
        compose.onNodeWithText("Show my board").performScrollTo().performClick()
        compose.onNodeWithText("East").performScrollTo().performClick()
        compose.onNodeWithText("Confirm east").performScrollTo().performClick()
        compose.waitUntil(10_000) { model.state.value.sheet?.current?.player == 2 }
        compose.onNodeWithText("Player 2").assertExists()
        compose.onNodeWithText("East").assertDoesNotExist()
        compose.onNodeWithText("Two lights", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Player 1 wins").assertDoesNotExist()
    }
}
