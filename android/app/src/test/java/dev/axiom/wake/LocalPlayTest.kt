package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

internal class MemoryStorage(var value: String? = null) : Storage {
    var fail = false
    override fun read(): String? = value
    override fun write(value: String) {
        check(!fail)
        this.value = value
    }
    override fun clear() { value = null }
}

internal fun board(save: Save, outcome: Outcome = Outcome.Active): Board {
    val frames = (0..save.moves.size).map { i ->
        val direction = save.moves.getOrNull(i - 1)
        Frame(i, 20, false, if (i == save.moves.size) outcome else Outcome.Active, direction, direction, false)
    }
    return Board(1, save.level, "Inlet", 6, 8, 12, 5, null, frames,
        if (outcome == Outcome.Active) Direction.entries else emptyList())
}

class LocalPlayTest {
    private val storage = MemoryStorage()
    private val simple = Rules { save, order ->
        val next = if (order == null) save else save.copy(moves = save.moves + order)
        val outcome = if (next.moves.lastOrNull() == Direction.East) Outcome.Rescued else Outcome.Active
        LocalTurn(next, board(next, outcome))
    }
    private val play = LocalPlay(storage, simple) { 42L }

    @Test fun restoreMultipleAttemptsAndKeepFastestRoute() {
        val first = play.resume()
        val won = play.play(first.book, Direction.East)
        val fork = play.branch(won.book, 0)
        val moved = play.play(fork.book, Direction.North)
        val second = play.open(moved.book, 2)
        assertEquals(second, LocalPlay(storage, simple).resume())
        val resumed = play.open(second.book, 1)
        assertEquals(moved.board, resumed.board)
        val slower = play.play(resumed.book, Direction.East)
        assertEquals(won.book.best, slower.book.best)
        val retry = play.open(slower.book, 1, fresh = true)
        assertEquals(0, retry.board.turn)
        assertEquals(won.book.best, retry.book.best)
        assertTrue(play.reset().book.best.isEmpty())
    }

    @Test fun interruptedWriteKeepsOriginalProgress() {
        val loaded = play.resume()
        storage.fail = true
        assertThrows(IllegalStateException::class.java) { play.play(loaded.book, Direction.East) }
        assertEquals(loaded, play.resume())
        assertThrows(IllegalArgumentException::class.java) { play.branch(loaded.book, 1) }
    }

    @Test fun neverOverwriteCorruptionOnRead() {
        storage.value = "broken"
        assertThrows(IllegalArgumentException::class.java) { play.resume() }
        assertEquals("broken", storage.value)
    }

    @Test fun invalidSnapshotsFailBeforeDisplay() {
        val clean = board(Save(1, 1)).validate()
        for (bad in listOf(clean.copy(edition = 99), clean.copy(wall = 25),
            clean.copy(frames = emptyList()), clean.copy(legal = emptyList()))) {
            assertThrows(IllegalArgumentException::class.java) { bad.validate() }
        }
    }
}
