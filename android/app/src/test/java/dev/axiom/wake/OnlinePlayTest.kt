package dev.axiom.wake

import java.io.IOException
import java.util.UUID
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test

class OnlinePlayTest {
    class FakeApi : GuestApi {
        override var origin = "https://wake.invalid"
        var loseStart = false
        var loseMove = false
        var stale = false
        var expiry = false
        var deleted = false
        val submits = mutableListOf<String>()
        val starts = mutableListOf<String>()
        val tokenText = "a".repeat(64)
        private val id = UUID.randomUUID().toString()
        var record = Save(1, 0)
        private val weeklyId = UUID.randomUUID().toString()
        val monday = "2026-12-28"
        var rolled = false
        private val weekly get() = codec.encodeToString(Receipt(weeklyId, 0, board(Save(1,0)), monday))

        override fun request(method: String, path: String, token: String?, body: String?): String {
            if (path == "/v1/guests") {
                assertNull(token)
                return """{"token":"$tokenText"}"""
            }
            assertEquals(tokenText, token)
            if (expiry) throw ServiceError(401)
            when (path) {
                "/v1/guest" -> {
                    assertEquals("DELETE", method)
                    deleted = true
                    return """{"deleted":true}"""
                }
                "/v1/harbor" -> return codec.encodeToString(GuestHarbor(
                    setOf(3), listOf(RouteRef(id, 1, record.moves.size)), Feature(monday, 1), emptyList()))
                "/v1/attempts/$weeklyId" -> return weekly
                "/v1/attempts" -> {
                    starts.add(requireNotNull(body))
                    if (loseStart) throw IOException()
                    if (monday in body) {
                        if (rolled) throw ServiceError(409)
                        return weekly
                    }
                }
                "/v1/attempts/$id/moves" -> {
                    submits.add(requireNotNull(body))
                    record = record.copy(moves = listOf(if (stale) Direction.East else Direction.North))
                    if (loseMove) throw IOException()
                    if (stale) throw ServiceError(409)
                }
                "/v1/attempts/$id" -> assertEquals("GET", method)
                else -> error(path)
            }
            return codec.encodeToString(Receipt(id, record.moves.size, board(record)))
        }
    }

    private val file = MemoryStorage()
    private val api = FakeApi()
    private val online = OnlinePlay(file, api)

    @Test fun pendingActionSurvivesProcessLossWithSameId() {
        val first = online.connect()
        assertEquals(setOf(3), first.completed)
        api.loseMove = true
        assertThrows(IOException::class.java) { online.play(first, Direction.North) }
        assertThrows(IllegalStateException::class.java) { online.play(first, Direction.East) }
        api.loseMove = false
        val restored = OnlinePlay(file, api).connect()
        assertEquals(1, restored.receipt.revision)
        assertEquals(2, api.submits.size)
        assertEquals(api.submits.first(), api.submits.last())
        val fields = codec.parseToJsonElement(api.submits.first()).jsonObject.keys
        assertEquals(setOf("action_id", "revision", "direction"), fields)
    }

    @Test fun retryStartAndResolveConflictFromOfficialBoard() {
        api.loseStart = true
        assertThrows(IOException::class.java) { online.connect() }
        api.loseStart = false
        val game = online.connect()
        assertEquals(api.starts.first(), api.starts.last())
        api.stale = true
        val authoritative = online.play(game, Direction.North)
        assertEquals(Direction.East, authoritative.receipt.view.current.direction)
        assertEquals(1, api.submits.size)
        assertEquals(authoritative, online.connect())
        assertEquals(1, api.submits.size)
    }

    @Test fun failedPersistenceNeverSendsMove() {
        val current = online.connect()
        file.fail = true
        assertThrows(IllegalStateException::class.java) { online.play(current, Direction.East) }
        assertTrue(api.submits.isEmpty())
    }

    @Test fun missingNetworkNeverFallsBackToLocalBoard() {
        val local = LocalGame(Logbook(), board(Save(1,0)))
        val disconnected = PlayState(game = local, online = true, error = "offline")
        assertNull(disconnected.board)
        assertFalse(disconnected.canChoose)
    }

    @Test fun deleteAndExpiredAccessRemoveOnlyGuestCredentials() {
        online.connect()
        online.delete()
        assertTrue(api.deleted)
        assertNull(file.value)
        online.connect()
        api.expiry = true
        assertThrows(ServiceError::class.java) { online.connect() }
        assertNull(file.value)
    }

    @Test fun rejectWrongOriginAndUnsafeAddresses() {
        online.connect()
        api.origin = "https://another.invalid"
        assertThrows(IllegalArgumentException::class.java) { online.connect() }
        for (url in listOf("http://example.org", "https://user@example.org", "https://example.org/path",
                "http://127.0.0.1:8080", "https://example.org?q=1")) {
            assertThrows(IllegalArgumentException::class.java) { HttpGuestApi(url, false) }
        }
        HttpGuestApi("http://127.0.0.1:8080", true)
        HttpGuestApi("https://example.org", false)
    }

    @Test fun switchBetweenRegularAndWeeklyWithoutAnotherStart() {
        val regular = online.connect()
        val weekly = online.weekly(regular, api.monday)
        assertNotEquals(regular.receipt.attemptId, weekly.receipt.attemptId)
        val resumed = online.open(weekly, 1, fresh = false)
        assertEquals(regular.receipt, resumed.receipt)
        assertEquals(weekly.receipt, online.weekly(resumed, api.monday).receipt)
        assertEquals(2, api.starts.size)
    }

    @Test fun rolloverRejectsANewStartWithoutStickingInRetry() {
        val regular = online.connect()
        api.rolled = true
        assertThrows(ServiceError::class.java) { online.weekly(regular, api.monday) }
        assertEquals(regular, online.connect())
        assertEquals(2, api.starts.size)
    }

    @Test fun clearedWeekSurvivesRestartAndCannotBecomeARegularSlot() {
        val game = online.connect()
        val won = Receipt(UUID.randomUUID().toString(), 1, board(Save(1,0,listOf(Direction.East)), Outcome.Rescued), api.monday)
        val updated = game.harbor.accepted(won).accepted(won.copy(revision = 0, view = board(Save(1,0))))
        assertEquals(game.harbor.routes, updated.routes)
        assertTrue(updated.weeks.single().cleared)
        assertThrows(IllegalArgumentException::class.java) { updated.copy(routes = updated.weeks).validate() }
    }
}
