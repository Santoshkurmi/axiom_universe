package dev.axiom.wake

import java.io.IOException
import java.util.UUID
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test

class TugTest {
    private val id = UUID.randomUUID().toString()
    private val expiry = "2026-12-29T11:00:00Z"
    private val line = listOf(Direction.North, Direction.East, Direction.East, Direction.North)
    private val start = Frame(24, 0, false, Outcome.Active, null, null, false)
    private val tug = Board(1,20,"A borrowed wake",4,12,1,null,null,listOf(start),
        listOf(Direction.North, Direction.West),line)
    private val room = Room(id, 2, RoomStatus.Playing, expiry, 0, tug = true, board = tug)
    private val source = Receipt(id, 4, board(Save(1, 40, line), Outcome.Rescued))

    @Test fun onlyFinishedRegularGuestRescuesCanBeOffered() {
        assertTrue(source.shareable())
        assertFalse(source.copy(week = "2026-12-28").shareable())
        assertFalse(source.copy(view = board(Save(1,0,line))).shareable())
        assertFalse(source.copy(view = source.view.copy(level = 8)).shareable())
        assertFalse(source.copy(revision = 3).shareable())
    }

    @Test fun separateCodesAndRedactionUntilFinish() {
        assertTrue(inviteFormat.matches(normalizedCode("T 1234 5678 9abc")))
        assertFalse(inviteFormat.matches("TT123456789ABC"))
        val open = Room(id,1,RoomStatus.Inviting,expiry,0,invite = "T123456789ABC",tug = true)
        open.validate()
        room.validate()
        assertThrows(IllegalArgumentException::class.java) { open.copy(tug = false).validate() }
        assertThrows(IllegalArgumentException::class.java) { room.copy(player = 1).validate() }
        assertThrows(IllegalArgumentException::class.java) { room.copy(status = RoomStatus.Complete).validate() }
        assertThrows(IllegalArgumentException::class.java) { room.copy(tug = false).validate() }
        room.copy(status = RoomStatus.Submitted, player = 1, board = null).validate()
    }

    @Test fun placementPreviewsOnlyTheSkiffAndLocksAfterFirstOrder() {
        val state = RoomSession(RoomPage.Detail(room))
        val first = RoomWrite.Move(id, 2, 0, Direction.North)
        assertFalse(state.accepts(first))
        assertFalse(state.accepts(first.copy(pontoon = tug.pad)))
        assertFalse(state.accepts(first.copy(pontoon = 19)))
        assertTrue(state.accepts(first.copy(pontoon = 2)))
        assertEquals(listOf(Direction.West), tug.withPlacement(19).legal)
        assertNull(tug.wall)
        val advanced = nextRoom()
        assertTrue(RoomSession(RoomPage.Detail(advanced)).accepts(first.copy(revision = 1)))
        assertFalse(RoomSession(RoomPage.Detail(advanced)).accepts(first.copy(revision = 1, pontoon = 2)))
    }

    private fun nextRoom(): Room {
        val frame = Frame(19,0,false,Outcome.Active,Direction.North,Direction.North,true)
        return room.copy(revision = 1, board = tug.copy(frames = listOf(start,frame),wall = 2)).validate()
    }

    @Test fun retryIncludesIdenticalPontoonAndNeverUploadsASave() {
        val posts = mutableListOf<String>()
        var pending: RoomWrite? = null
        val call: RoomCall = { method, _, body ->
            if (method == "POST") {
                posts.add(requireNotNull(body))
                if (posts.size == 1) throw IOException()
            }
            codec.encodeToString(nextRoom())
        }
        val first = RoomWrite.Move(id, 2, 0, Direction.North, pontoon = 2)
        assertThrows(IOException::class.java) { GuestRooms(call,null) {pending = it}.write(first) }
        assertEquals(first, pending)
        GuestRooms(call,pending) {pending = it}.read(RoomRead.Retry)
        assertNull(pending)
        assertEquals(posts.first(),posts.last())
        assertEquals(setOf("revision","direction","action_id","pontoon"),
            codec.parseToJsonElement(posts.first()).jsonObject.keys)
    }

    @Test fun offeringOnlySendsTheAuthorizedReference() {
        val client = GuestRooms({ _, _, raw ->
            val fields = codec.parseToJsonElement(requireNotNull(raw)).jsonObject.keys
            assertEquals(setOf("source_attempt","request_id"),fields)
            codec.encodeToString(Room(id,1,RoomStatus.Inviting,expiry,0,"T123456789ABC",tug = true))
        },null) {}
        client.write(RoomWrite.Create(source = source.attemptId))
    }

    @Test fun highlightFindsThePontoonRatherThanTheFirstBoundary() {
        val boundary = Frame(19,0,false,Outcome.Active,Direction.North,Direction.North,true)
        val moving = Frame(14,1,false,Outcome.Active,Direction.North,Direction.East,false)
        val contact = Frame(13,1,false,Outcome.Active,Direction.West,Direction.East,true)
        val crossing = tug.copy(frames = listOf(start,boundary,moving,contact), wall = 2)
        assertEquals(3,crossing.pontoonTurn())
        assertEquals(-1,crossing.copy(wall = 8).pontoonTurn())
        assertEquals(-1,crossing.copy(wall = 5, frames = listOf(contact.copy(sentinel = 4))).pontoonTurn())
    }
}
