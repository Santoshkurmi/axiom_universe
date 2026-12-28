package dev.axiom.wake

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class TugScreenTest {
    @get:Rule val compose = createComposeRule()
    private val id = UUID.randomUUID().toString()

    @Test fun previewAndCancelNeverCreateARoom() {
        val route = listOf(Direction.North, Direction.East, Direction.East, Direction.North)
        val source = Receipt(id, 4, RustRules.resolve(Save(1, 0, route), null).board)
        var command: RoomWrite? = null
        compose.setContent {
            MaterialTheme {
                RoomScreen(RoomSession(RoomPage.Lobby(RoomList(emptyList()))),
                    true, {}, { command = it }, {}, source = source)
            }
        }
        compose.onNodeWithText("Preview handoff").performScrollTo().performClick()
        compose.onNodeWithText("North · East · East · North", substring = true).assertExists()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { assertNull(command) }
        compose.onNodeWithText("Preview handoff").performScrollTo().performClick()
        compose.onNodeWithText("Confirm").performClick()
        compose.runOnIdle { assertEquals(id, (command as RoomWrite.Create).source) }
    }

    @Test fun receiverMustPlaceBeforeLaunch() {
        val start = Frame(24, 0, false, Outcome.Active, null, null, false)
        val board = Board(1,20,"A borrowed wake",4,12,1,null,null,listOf(start),
            listOf(Direction.North,Direction.West),listOf(Direction.North,Direction.East,Direction.East,Direction.North))
        val room = Room(id, 2, RoomStatus.Playing, "2026-12-31T12:00:00Z", 0, tug = true, board = board)
        var command: RoomWrite? = null
        compose.setContent {
            MaterialTheme { RoomScreen(RoomSession(RoomPage.Detail(room)), true, {}, { command = it }, {}) }
        }
        compose.onNodeWithText("North").assertIsNotEnabled()
        compose.onNodeWithText("Place pontoon").performScrollTo().performClick()
        compose.onNodeWithText("C1").performScrollTo().performClick()
        compose.onNodeWithText("North").performScrollTo().performClick()
        compose.runOnIdle { assertNull(command) }
        compose.onNodeWithText("Confirm north").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(2, (command as RoomWrite.Move).pontoon) }
    }
}
