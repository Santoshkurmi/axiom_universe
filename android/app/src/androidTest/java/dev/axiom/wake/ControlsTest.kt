package dev.axiom.wake

import android.app.Application
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test

class ControlsTest {
    @get:Rule val compose = createComposeRule()

    private fun await(label: String) {
        compose.waitUntil(10_000) { compose.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun tap(label: String) {
        compose.onNodeWithText(label).performScrollTo().performClick()
    }

    @Test fun narrowBoardRequiresConfirmationAndDisablesSteeringInReview() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val store = object : Storage {
            var data: String? = null
            override fun read() = data
            override fun write(value: String) { data = value }
            override fun clear() { data = null }
        }
        val model = WakeModel(app, LocalPlay(store))
        var motionSaved = false
        compose.setContent {
            MaterialTheme { Box(Modifier.width(320.dp)) { Wake(model, onMotionPref = { motionSaved = it }) } }
        }
        await("Two lights")
        tap("North")
        compose.onNodeWithText("6 moves left").assertExists()
        tap("Cancel")
        compose.onNodeWithText("Choose a direction").assertIsNotEnabled()
        tap("North")
        tap("Confirm north")
        await("5 moves left")
        tap("Review")
        compose.onNodeWithText("North").assertDoesNotExist()
        tap("Return to live turn")
        compose.onNodeWithText("5 moves left").assertExists()
        tap("Routes")
        compose.onNodeWithText("Options").performClick()
        compose.onNodeWithTag("motion").performScrollTo().performClick().assertIsOn()
        compose.runOnIdle { check(motionSaved) }
        compose.onNodeWithText("Back to water").performClick()
        tap("How to play")
        compose.onNodeWithText("Show station map").performScrollTo().performClick()
        compose.onNodeWithText("Station map").assertExists()
        compose.onNodeWithText("Back to game").performClick()
        for (dir in listOf("East", "East", "North")) {
            tap(dir)
            tap("Confirm ${dir.lowercase()}")
            compose.waitUntil(10_000) { !model.state.value.busy }
        }
        await("Station lit • Rescue complete")
    }
}
