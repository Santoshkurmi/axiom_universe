package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class MirrorTest {
    private val initial = board(Save(1, 0))
    private val win = board(Save(1, 0, listOf(Direction.North)), Outcome.Rescued)
    private val miss = board(Save(1, 0, listOf(Direction.East)), Outcome.Collision)
    private val compared = Comparison(win, miss, 2, 1)

    @Test fun scorecardsRequireAllComparisonsAndNoActiveSeat() {
        val current = Seat(1, 1, initial)
        val all = List(3) { compared }
        MatchSheet(current, emptyList()).validate()
        MatchSheet(null, all).validate()
        for (bad in listOf(MatchSheet(current, all), MatchSheet(null, all.take(2)),
                MatchSheet(Seat(3, 1, initial), emptyList()), MatchSheet(Seat(1, 4, initial), emptyList()),
                MatchSheet(Seat(1, 1, win), emptyList()))) {
            assertThrows(IllegalArgumentException::class.java) { bad.validate() }
        }
    }

    @Test fun roundCannotChangeBoardsOrReportOutOfRangeScores() {
        for (bad in listOf(compared.copy(firstHalves = -1), compared.copy(firstHalves = 3),
                compared.copy(divergence = 5), compared.copy(second = miss.copy(level = 2)),
                compared.copy(second = initial))) {
            assertThrows(IllegalArgumentException::class.java) { bad.validate() }
        }
        assertEquals(listOf("0", "½", "1", "1½", "2", "2½", "3"), (0..6).map(::scoreText))
    }

    @Test fun persistOnlyValidTransitionsAndReuseSaveOnReopen() {
        val file = MemoryStorage()
        val engine = MatchEngine { previous, _, order ->
            when {
                previous == null -> MirrorReply("first", MatchSheet(Seat(1, 1, initial), emptyList()))
                order == "south" -> MirrorReply(error = "blocked")
                order == "north" || previous == "second" ->
                    MirrorReply("second", MatchSheet(Seat(1, 2, initial), emptyList()))
                else -> error("unexpected input")
            }
        }
        val store = MatchStore(file, engine)
        assertThrows(IllegalArgumentException::class.java) { store.advance(Direction.West) }
        val opening = store.advance()
        assertThrows(IllegalArgumentException::class.java) { store.advance(Direction.South) }
        assertEquals("first", file.read())
        file.fail = true
        assertThrows(IllegalStateException::class.java) { store.advance(Direction.North) }
        assertEquals("first", file.read())
        file.fail = false
        val second = store.advance(Direction.North)
        assertEquals(second, MatchStore(file, engine).advance())
        assertEquals(opening, store.advance(fresh = true))
    }

    @Test fun heldConfirmCannotAdvanceANewTurnOrRevealASubsequentSeat() {
        val shown = Seat(1, 1, initial)
        val state = MatchState(MatchSheet(shown, emptyList()))
        assertTrue(state.accepts(shown, Direction.East))
        assertFalse(state.copy(busy = true).accepts(shown, Direction.East))
        assertFalse(state.accepts(shown.copy(player = 2), Direction.East))
        assertFalse(state.accepts(shown.copy(round = 2), Direction.East))
        val advanced = shown.copy(board = board(Save(1, 0, listOf(Direction.East))))
        assertFalse(MatchState(MatchSheet(advanced, emptyList())).accepts(shown, Direction.East))
    }
}
