package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class TrainTest {
    private val memory = MemoryStorage()
    private val play = LocalPlay(memory, Rules { save, order ->
        val next = if (order == null) save else save.copy(moves = save.moves + order)
        val won = next.moves.isNotEmpty()
        val onward = when {
            !won -> emptyList()
            next.level == SIGNAL -> listOf(TICKET)
            next.level == TICKET -> listOf(if (next.moves.first() == Direction.North) TOWER else UNDERPASS, SURFACE)
            else -> emptyList()
        }
        LocalTurn(next, board(next, if (won) Outcome.Rescued else Outcome.Active).copy(
            journey = if (next.level in journeyStops) Journey(if (next.level in UNDERPASS..TOWER) 2 else null, onward) else null,
        ).validate())
    }) { 4 }

    @Test fun canResumeRevisitAndArchiveIndependentEndings() {
        val active = play.open(Logbook(), SIGNAL)
        val ticket = play.travel(play.play(active.book, Direction.East), TICKET)
        assertEquals(ticket, play.resume())
        val short = play.play(ticket.book, Direction.East)
        assertThrows(IllegalArgumentException::class.java) { play.travel(short, TOWER) }
        val pumps = play.travel(short, UNDERPASS)
        val away = play.open(pumps.book, 1)
        val resumed = play.open(away.book, away.book.train.stop)
        assertEquals(pumps.board, resumed.board)
        val dry = play.play(resumed.book, Direction.East)
        val back = play.travel(dry, TICKET)
        assertEquals(0, back.board.turn)
        val detour = play.play(back.book, Direction.North)
        val restored = play.play(play.travel(detour, TOWER).book, Direction.East)
        assertEquals(setOf(UNDERPASS, TOWER), restored.book.train.endings.keys)
        assertEquals(listOf(Direction.East), restored.book.train.endings.getValue(UNDERPASS).ticket.moves)
        assertTrue(restored.book.best.isEmpty())
        assertEquals(restored, play.resume())
    }

    @Test fun cannotSkipAStopOrPersistAnUnacceptedTransition() {
        val signal = play.open(Logbook(), SIGNAL)
        assertThrows(IllegalArgumentException::class.java) { play.open(signal.book, UNDERPASS) }
        assertThrows(IllegalArgumentException::class.java) { play.travel(signal, TICKET) }
        val won = play.play(signal.book, Direction.East)
        memory.fail = true
        assertThrows(IllegalStateException::class.java) { play.travel(won, TICKET) }
        assertEquals(won, play.resume())
    }

    @Test fun surgeOnlyAppearsAtThePumpRoom() {
        val plain = board(Save(15,0))
        assertThrows(IllegalArgumentException::class.java) { plain.validate() }
        val tower = plain.copy(level = TOWER, journey = Journey(3,emptyList())).validate()
        assertTrue(tower.notice(0)!!.contains("turn 3"))
        assertTrue(tower.notice(3)!!.contains("sent the ring east"))
        assertThrows(IllegalArgumentException::class.java) { tower.copy(level = SURFACE).validate() }
    }
}
