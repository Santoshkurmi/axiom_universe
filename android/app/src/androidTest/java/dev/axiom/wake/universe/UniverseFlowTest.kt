package dev.axiom.wake.universe

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import dev.axiom.wake.LocalPlay
import dev.axiom.wake.WakeModel
import java.util.UUID
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class UniverseFlowTest {
    @get:Rule val ui = createComposeRule()
    private val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
    private val prefsId = "test-map-${UUID.randomUUID()}"
    private val prefs = app.getSharedPreferences(prefsId,Context.MODE_PRIVATE)
    private val slots = destinations.associateWith { TempSlot() }
    private val wake = TempSlot()
    private val model by lazy { UniverseModel(app,DiscoveryStore(slots::getValue, seed = { 0 }),wake) }

    private fun mount(harbor: WakeModel? = null) {
        prefs.edit().putBoolean("reduceMotion",true).apply()
        ui.setContent {
            MaterialTheme { Box(Modifier.width(320.dp)) { Universe(prefs, model, harbor) } }
        }
        idle()
    }

    private fun idle() {
        ui.waitUntil(10_000) { !model.state.value.busy }
        ui.waitForIdle()
    }

    private fun tap(label: String) {
        val node = ui.onNodeWithText(label)
        if (label !in listOf("Launch catcher", "Cross the river", "Dispatch trains")) node.performScrollTo()
        node.performClick()
        idle()
    }

    @After fun clearPreferences() { app.deleteSharedPreferences(prefsId) }

    @Test fun illustratedHomeToAllThreeWinsAndReplay() {
        mount()
        ui.onNodeWithText("Choose a world").assertExists()
        tap("Orbital Salvage")
        ui.onNodeWithText("Select a launch port").assertIsNotEnabled()
        tap("Port 4\n2 beats")
        tap("+1")
        tap("Launch catcher")
        ui.onNodeWithText("Puzzle 1 complete").assertExists()
        tap("Next puzzle")
        tap("Replays")
        ui.onNodeWithText("Review puzzle 1").performClick()
        idle()
        assertTrue(model.state.value.game!!.reviewing)
        tap("Back to my puzzle")
        assertEquals(2,model.state.value.game!!.stage)
        tap("← Worlds")
        tap("Glassback Delta")
        tap("A + B")
        tap("Cross the river")
        assertEquals(Phase.Won,model.state.value.game!!.phase)
        tap("Try Night Freight →")
        tap("Express first")
        tap("Dispatch trains")
        assertEquals(Phase.Won,model.state.value.game!!.phase)
        tap("← Worlds")
        assertEquals(setOf(World.Orbit, World.Delta, World.Freight), model.state.value.home.worlds.keys)
        assertTrue(model.state.value.home.worlds.values.all { it.cleared == 1 })
        assertNull(wake.read())
    }

    @Test fun interruptedPlanSurvivesLeavingOneWorldForAnother() {
        mount()
        tap("Glassback Delta")
        tap("B + C")
        tap("Cross the river")
        assertEquals(Phase.Miss, model.state.value.game!!.phase)
        tap("Try again")
        val before = model.state.value.game
        tap("← Worlds")
        tap("Night Freight")
        tap("← Worlds")
        tap("Glassback Delta")
        assertEquals(before,model.state.value.game)
        tap("A + B")
        tap("Cross the river")
        assertEquals(Phase.Won,model.state.value.game!!.phase)
    }

    @Test fun unreadableSlotDoesNotBlockOtherWorldsOrWake() {
        slots.getValue(World.Delta).raw = "future-file"
        mount()
        tap("Glassback Delta")
        ui.onNodeWithText("Could not open Glassback Delta").assertExists()
        tap("Back to worlds")
        assertEquals("future-file",slots.getValue(World.Delta).raw)
        tap("Night Freight")
        ui.onNodeWithText("The Empty Platform").assertExists()
        assertNull(wake.read())
    }

    @Test fun oldHarborIsReachableAndNameSurvivesReturn() {
        val local = LocalPlay(wake)
        val harbor = WakeModel(app, local)
        ui.waitUntil(10_000) { harbor.state.value.game != null }
        val before = wake.read()
        mount(harbor)
        ui.onNodeWithText("Continue · Two lights").assertExists()
        tap("Wake · My harbor")
        ui.onNodeWithText("Two lights").assertExists()
        tap("← Worlds")
        assertEquals(before,wake.read())
        assertTrue(slots.values.all { it.read() == null })
    }
}
