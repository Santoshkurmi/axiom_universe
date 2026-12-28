package dev.axiom.wake.universe

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ObservatoryTest {
    @get:Rule val ui = createComposeRule()

    @Test fun everyPinHasAnEquivalentListActionAndWakeCanResume() {
        val list = mutableStateOf(false)
        val chosen = mutableListOf<World>()
        ui.setContent {
            MaterialTheme {
                Box(Modifier.width(320.dp)) {
                    Observatory(DepartureMap("Ticket hall"), list.value, { list.value = it }, {}, { chosen.add(it) })
                }
            }
        }
        for (w in destinations) ui.onNodeWithContentDescription("Open ${w.title}", substring = true)
            .performScrollTo().performClick()
        ui.onNodeWithText("List").performScrollTo().performClick()
        for (w in destinations) {
            ui.onNodeWithContentDescription("Open ${w.title}", substring = true).assertDoesNotExist()
            ui.onNodeWithText(w.title).performScrollTo().performClick()
        }
        ui.onNodeWithText("Continue · Ticket hall").performScrollTo().performClick()
        ui.runOnIdle { assertEquals(destinations + destinations + World.Wake, chosen) }
    }
}
