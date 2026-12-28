package dev.axiom.wake

import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
data class Logbook(
    val selected: Int = 1,
    val attempts: Map<Int, Save> = emptyMap(),
    val best: Map<Int, Save> = emptyMap(),
    val passengerSaved: Boolean = false,
)

data class LocalGame(val book: Logbook, val board: Board)

/** A dedicated file contains only personal play. No service token or online receipt is accepted. */
class LocalPlay(
    private val storage: Storage,
    private val rules: Rules = RustRules,
    private val seed: () -> Long = { Random.nextLong(1L shl 32) },
) {
    fun resume(): LocalGame {
        val book = storage.read()?.let { codec.decodeFromString<Logbook>(it) } ?: Logbook()
        require(book.selected in 1..6)
        for (records in listOf(book.attempts, book.best)) {
            require(records.all { (level, save) -> level == save.level && level in 1..6 })
        }
        return open(book, book.selected)
    }

    fun open(book: Logbook, level: Int, fresh: Boolean = false): LocalGame {
        val saved = if (fresh) null else book.attempts[level]
        return commit(book, rules.resolve(saved ?: Save(level, seed()), null))
    }

    fun play(book: Logbook, direction: Direction): LocalGame =
        commit(book, rules.resolve(book.attempts.getValue(book.selected), direction))

    fun branch(book: Logbook, turn: Int): LocalGame {
        val previous = book.attempts.getValue(book.selected)
        require(turn in 0..previous.moves.size)
        return commit(book, rules.resolve(previous.copy(moves = previous.moves.take(turn)), null))
    }

    private fun commit(book: Logbook, result: LocalTurn): LocalGame {
        val (save, board) = result
        val won = board.current.outcome == Outcome.Rescued
        val previous = book.best[save.level]
        val personalBest = won && (previous == null || previous.moves.size > save.moves.size)
        val updated = book.copy(
            selected = save.level,
            attempts = book.attempts + (save.level to save),
            best = if (personalBest) book.best + (save.level to save) else book.best,
            passengerSaved = book.passengerSaved || (won && board.current.pickedUp),
        )
        if (updated != book) storage.write(codec.encodeToString(updated))
        return LocalGame(updated, board)
    }

    fun reset(): LocalGame {
        storage.clear()
        return resume()
    }
}
