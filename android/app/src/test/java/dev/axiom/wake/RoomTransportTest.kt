package dev.axiom.wake

import java.io.IOException
import java.util.UUID
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test

class RoomTransportTest {
    private val id = UUID.randomUUID().toString()
    private val code = "0FAB1234CDEF"
    private val expiry = "2026-12-29T10:00:00Z"
    private val open = Room(id, 1, RoomStatus.Inviting, expiry, 0, invite = code)
    private val playing = Room(id, 2, RoomStatus.Playing, expiry, 0, sheet = MatchSheet(
        Seat(2, 1, board(Save(1,0))), emptyList()))
    private val moved = playing.copy(revision = 1, sheet = MatchSheet(
        Seat(2, 1, board(Save(1,0,listOf(Direction.East)))), emptyList()))
    private val command = RoomWrite.Move(id, 2, 0, Direction.East)

    private class Endpoint(val call: RoomCall) : GuestApi {
        val guest = OnlinePlayTest.FakeApi()
        override val origin get() = guest.origin
        override fun request(method: String, path: String, token: String?, body: String?): String {
            if (!path.startsWith("/v1/rooms")) return guest.request(method, path, token, body)
            assertEquals(guest.tokenText, token)
            return call(method, path, body)
        }
    }

    @Test fun lostMoveSurvivesProcessRestartAndBlocksOtherWritesUntilRecovered() {
        val bodies = mutableListOf<String>()
        val file = MemoryStorage()
        val endpoint = Endpoint { method, path, body ->
            if (method == "POST") {
                assertEquals("/v1/rooms/$id/moves", path)
                bodies.add(requireNotNull(body))
                if (bodies.size == 1) throw IOException()
            }
            codec.encodeToString(moved)
        }
        val client = OnlinePlay(file, endpoint)
        val station = client.connect()
        assertThrows(IOException::class.java) { client.room(command) }
        val restored = OnlinePlay(file, endpoint)
        assertEquals(station, restored.connect())
        assertTrue(restored.room(RoomRead.Index) is RoomPage.Pending)
        assertTrue(restored.room(RoomWrite.Leave(id)) is RoomPage.Pending)
        assertEquals(1, bodies.size)
        assertEquals(RoomPage.Detail(moved), restored.room(RoomRead.Retry))
        assertEquals(bodies.first(), bodies.last())
        assertEquals(setOf("action_id", "revision", "direction"),
            codec.parseToJsonElement(bodies.first()).jsonObject.keys)
        assertEquals(station, restored.connect())
    }

    @Test fun lostCreateAndJoinRetryWithSamePayload() {
        for ((intent, result) in listOf(RoomWrite.Create() to open, RoomWrite.Join(code) to playing)) {
            val file = MemoryStorage()
            val bodies = mutableListOf<String>()
            val api = Endpoint { method, _, body ->
                if (method == "POST") {
                    bodies.add(requireNotNull(body))
                    if (bodies.size == 1) throw IOException()
                }
                codec.encodeToString(result)
            }
            val client = OnlinePlay(file, api)
            client.connect()
            assertThrows(IOException::class.java) { client.room(intent) }
            assertEquals(RoomPage.Detail(result), OnlinePlay(file, api).room(RoomRead.Retry))
            assertEquals(2, bodies.size)
            assertEquals(bodies.first(), bodies.last())
        }
    }

    @Test fun staleTurnReadsOnlyCurrentSeatAndNeverPostsAnotherMove() {
        val log = mutableListOf<String>()
        val client = OnlinePlay(MemoryStorage(), Endpoint { method, _, _ ->
            log.add(method)
            if (method == "POST") throw ServiceError(409)
            codec.encodeToString(moved)
        })
        client.connect()
        assertEquals(RoomPage.Detail(moved), client.room(command))
        assertEquals(listOf("POST","GET"), log)
    }

    @Test fun unauthorizedClearsTheTokenAndWriteErrorsCannotSendAnything() {
        val file = MemoryStorage()
        var calls = 0
        val client = OnlinePlay(file, Endpoint { _,_,_ -> calls++; throw ServiceError(401) })
        client.connect()
        file.fail = true
        assertThrows(IllegalStateException::class.java) { client.room(command) }
        assertEquals(0, calls)
        file.fail = false
        assertThrows(ServiceError::class.java) { client.room(command) }
        assertNull(file.value)
        assertEquals(1, calls)
    }

    @Test fun roomAndSoloPendingMovesHaveSeparateRecovery() {
        val file = MemoryStorage()
        val endpoint = Endpoint { _,_,_ -> codec.encodeToString(open) }
        val client = OnlinePlay(file, endpoint)
        val solo = client.connect()
        endpoint.guest.loseMove = true
        assertThrows(IOException::class.java) { client.play(solo, Direction.North) }
        assertEquals(RoomPage.Detail(open), client.room(RoomWrite.Create()))
        endpoint.guest.loseMove = false
        assertEquals(1, client.connect().receipt.revision)
    }

    @Test fun deletionHasNoLocalEffectOnIndividualProgress() {
        val index = RoomList(emptyList())
        val client = OnlinePlay(MemoryStorage(), Endpoint { method, path, _ ->
            if (method == "DELETE") {
                assertEquals("/v1/rooms/$id",path)
                """{"removed":true}"""
            } else codec.encodeToString(index)
        })
        val initial = client.connect()
        assertEquals(RoomPage.Lobby(index), client.room(RoomWrite.Leave(id)))
        assertEquals(initial, client.connect())
    }

    @Test fun rejectsLeakageMalformedRequestsAndCrossSeatReceipts() {
        open.validate()
        playing.validate()
        val hidden = Room(id,1,RoomStatus.Submitted,expiry,12)
        hidden.validate()
        for (invalid in listOf(open.copy(invite = null), open.copy(player = 2),
            playing.copy(invite = code), playing.copy(player = 1), hidden.copy(sheet = playing.sheet),
            hidden.copy(status = RoomStatus.Complete), playing.copy(id = "path/escape"))) {
            assertThrows(IllegalArgumentException::class.java) { invalid.validate() }
        }
        assertThrows(IllegalArgumentException::class.java) { RoomWrite.Join("broken").validate() }
        val api = OnlinePlay(MemoryStorage(), Endpoint { _,_,_ -> codec.encodeToString(moved.copy(revision = 2)) })
        api.connect()
        assertThrows(IllegalArgumentException::class.java) { api.room(command) }
        assertTrue(api.room(RoomRead.Index) is RoomPage.Pending)
    }
}
