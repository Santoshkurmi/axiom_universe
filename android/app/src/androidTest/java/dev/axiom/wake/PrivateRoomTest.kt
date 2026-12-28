package dev.axiom.wake

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class PrivateRoomTest {
    @get:Rule val compose = createComposeRule()
    private val id = UUID.randomUUID().toString()
    private val code = "123456ABCDEF"
    private val waiting = Room(id, 1, RoomStatus.Inviting, "2026-12-29T10:00:00Z", 0, invite = code)

    @Test fun joiningRequiresAnExplicitValidCode() {
        val submitted = mutableListOf<RoomWrite>()
        compose.setContent {
            MaterialTheme {
                RoomScreen(RoomSession(RoomPage.Lobby(RoomList(emptyList()))), true, {}, { submitted.add(it) }, {})
            }
        }
        compose.onNodeWithText("Join private match").assertIsNotEnabled()
        compose.onNode(hasSetTextAction()).performScrollTo().performTextInput("1234-56ab-cdef")
        compose.onNodeWithText("Join private match").assertIsEnabled()
        compose.runOnIdle { assertTrue(submitted.isEmpty()) }
        compose.onNodeWithText("Join private match").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(RoomWrite.Join(code), submitted.single()) }
    }

    @Test fun hostMustConfirmRemovalAndPendingRequestsCannotBeReplaced() {
        val state = mutableStateOf(RoomSession(RoomPage.Detail(waiting)))
        var action: RoomWrite? = null
        var read: RoomRead? = null
        compose.setContent {
            MaterialTheme { RoomScreen(state.value, true, { read = it }, { action = it }, {}) }
        }
        compose.onNodeWithText("1234 56AB CDEF").assertExists()
        compose.onNodeWithText("Cancel invitation").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { assertNull(action) }
        compose.onNodeWithText("Cancel invitation").performScrollTo().performClick()
        compose.onNodeWithText("Confirm").performClick()
        compose.runOnIdle {
            assertEquals(RoomWrite.Leave(id),action)
            state.value = RoomSession(RoomPage.Pending("Remove shared room"))
        }
        compose.onNodeWithText("Create invitation").assertDoesNotExist()
        compose.onNodeWithText("Recover request").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(RoomRead.Retry, read) }
    }

    @Test fun guestMoveUsesRoomRevisionAndHidesUnreleasedScorecards() {
        val board = RustRules.resolve(Save(1,0),null).board
        val room = waiting.copy(status = RoomStatus.Playing, revision = 6, invite = null,
            sheet = MatchSheet(Seat(1,2,board), emptyList()))
        val state = mutableStateOf(RoomSession(RoomPage.Detail(room)))
        var command: RoomWrite? = null
        compose.setContent {
            MaterialTheme { RoomScreen(state.value, true, {}, { command = it }, {}) }
        }
        compose.onNodeWithText("East").performScrollTo().performClick()
        compose.runOnIdle { assertNull(command) }
        compose.onNodeWithText("Confirm east").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(6,(command as RoomWrite.Move).revision)
            state.value = state.value.copy(busy = true)
        }
        compose.onNodeWithText("Confirming…").assertIsNotEnabled()
        compose.runOnIdle {
            state.value = RoomSession(RoomPage.Detail(room.copy(status = RoomStatus.Submitted, sheet = null)))
        }
        compose.onNodeWithText("All three crossings saved").assertExists()
        compose.onNodeWithText("East").assertDoesNotExist()
        compose.onNodeWithText("Player 1 wins").assertDoesNotExist()
    }
}
