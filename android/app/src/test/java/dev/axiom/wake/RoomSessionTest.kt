package dev.axiom.wake

import java.time.ZoneOffset
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test

class RoomSessionTest {
    private val id = UUID.randomUUID().toString()
    private val expiry = "2026-12-29T07:15:00Z"
    private val seat = Seat(2,2,board(Save(9,1)))
    private val session = RoomSession(RoomPage.Detail(Room(
        id, 2, RoomStatus.Playing, expiry, 5, sheet = MatchSheet(seat,emptyList())
    )))
    private val move = RoomWrite.Move(id, 2, 5, Direction.North)

    @Test fun staleOrCrossSeatInputCannotSpendTheNextMove() {
        assertTrue(session.accepts(move))
        assertFalse(session.accepts(move.copy(player = 1)))
        assertFalse(session.accepts(move.copy(revision = 0)))
        assertFalse(session.accepts(move.copy(id = UUID.randomUUID().toString())))
        assertFalse(session.copy(busy = true).accepts(move))
        assertFalse(session.copy(error = "closed").accepts(move))
        assertFalse(session.accepts(RoomWrite.Create()))
        assertFalse(session.accepts(RoomWrite.Join("123456ABCDEF")))
        assertTrue(session.accepts(RoomWrite.Leave(id)))
        assertFalse(session.accepts(RoomWrite.Leave("other")))
    }

    @Test fun lobbyOnlyOffersOneActiveRoomAndNoForeignIds() {
        val lobby = RoomSession(RoomPage.Lobby(RoomList(emptyList())))
        val entry = RoomLink(id, false, expiry)
        val active = RoomSession(RoomPage.Lobby(RoomList(listOf(entry))))
        assertTrue(lobby.accepts(RoomWrite.Create()))
        assertFalse(active.accepts(RoomWrite.Create()))
        assertTrue(active.accepts(RoomRead.Latest(entry.id)))
        assertFalse(active.accepts(RoomRead.Latest("foreign")))
        assertThrows(IllegalArgumentException::class.java) {
            RoomList(listOf(entry, entry.copy(id = UUID.randomUUID().toString()))).validate()
        }
        assertFalse(lobby.accepts(RoomRead.Retry))
        assertTrue(RoomSession(RoomPage.Pending("resume")).accepts(RoomRead.Retry))
    }


    @Test fun typedCodeAndServerDeadlines() {
        assertEquals("ABCDEF123456", normalizedCode(" abcd-ef12 3456 "))
        assertFalse(inviteFormat.matches(normalizedCode("ABCDEG123456")))
        assertFalse(inviteFormat.matches(normalizedCode("AABBCC")))
        assertTrue(deadlineLabel(expiry, ZoneOffset.UTC).isNotBlank())
        assertNotEquals(roomError(404), roomError(429))
    }

    @Test fun coveringAnInFlightRequestDiscardsSubsequentPrivateData() {
        val hidden = session.copy(busy = true).cover()
        assertNull(hidden.page)
        assertFalse(hidden.accepts(RoomRead.Index))
        val received = hidden.received(requireNotNull(session.page))
        assertNull(received.page)
        assertNull(received.current)
        assertFalse(received.accepts(move))
        assertFalse(received.accepts(RoomRead.Latest(id)))
        assertTrue(received.accepts(RoomRead.Index))
    }

    @Test fun onlyTerminalPersonalFeedbackBetweenCrossings() {
        val result = board(Save(1,0,listOf(Direction.East)),Outcome.Collision)
        val player = requireNotNull(session.current).copy(previous = result)
        player.validate()
        assertThrows(IllegalArgumentException::class.java) {
            player.copy(previous = board(Save(1,0))).validate()
        }
        assertThrows(IllegalArgumentException::class.java) {
            player.copy(sheet = MatchSheet(seat.copy(round = 1),emptyList())).validate()
        }
    }
}
