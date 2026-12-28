package dev.axiom.wake

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FirstCrossingDeviceTest {
    @get:Rule val compose = createComposeRule()

    private fun tap(name: String) = compose.onNodeWithText(name).performScrollTo().performClick()

    @Test fun explainTheFirstMoveSkipResumeAndRecoverFromAWall() {
        val file = object : Storage {
            var text: String? = null
            override fun read() = text
            override fun write(value: String) { text = value }
            override fun clear() { text = null }
        }
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val model = WakeModel(app, LocalPlay(file))
        val toggles = mutableListOf<Boolean>()
        compose.setContent {
            MaterialTheme { Wake(model, initialReduced = true, onGuidePref = { toggles.add(it) }) }
        }
        compose.waitUntil(10_000) { model.state.value.game != null }
        compose.onNodeWithText("Tap North ↑").assertExists()
        val saved = file.read()
        tap("North")
        compose.onNodeWithText("Tap Confirm north").assertExists()
        tap("Cancel")
        assertEquals(saved, file.read())
        tap("Skip guide")
        compose.onNodeWithText("Tap North ↑").assertDoesNotExist()
        tap("How to play")
        tap("Guide me on this board")
        assertEquals(listOf(false,true), toggles)
        tap("East")
        compose.onNodeWithText("The wall will keep the ring still.", substring = true).assertExists()
        tap("Confirm east")
        compose.waitUntil(10_000) { model.state.value.board?.turn == 1 }
        tap("Undo 1 move")
        compose.waitUntil(10_000) { model.state.value.board?.turn == 0 }
        assertEquals(listOf(Direction.East), model.state.value.game!!.book.lastBranch?.moves)
        for ((step, name) in listOf("North", "East", "East", "North").withIndex()) {
            val before = model.state.value.game!!
            val prediction = before.previews.single { it.direction?.label == name }
            tap(name)
            tap("Confirm ${name.lowercase()}")
            compose.waitUntil(10_000) { model.state.value.board?.turn == step + 1 }
            assertEquals(prediction, model.state.value.board?.current)
        }
        compose.onNodeWithText("Skip guide").assertDoesNotExist()
        tap("Next rescue")
        compose.waitUntil(10_000) { model.state.value.board?.level == 2 }
        assertTrue(model.state.value.game!!.previews.isEmpty())
        compose.onNodeWithText("Skip guide").assertDoesNotExist()
    }
}
