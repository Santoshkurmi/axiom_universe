package dev.axiom.wake

import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
data class Logbook(
    val selected: Int = 1,
    val attempts: Map<Int, Save> = emptyMap(),
    val best: Map<Int, Save> = emptyMap(),
    val passengerSaved: Boolean = false,
    val lastBranch: Save? = null,
    val passengerRoute: Save? = null,
    val lastPractice: Save? = null,
    val echo: Save? = null,
    val atlas: Atlas? = null,
    val suggest: Boolean = true,
    val train: TrainLog = TrainLog(),
)

data class LocalGame(val book: Logbook, val board: Board, val previews: List<Frame> = emptyList())

/** A dedicated file contains only personal play. No service token or online receipt is accepted. */
class LocalPlay(
    private val storage: Storage,
    private val rules: Rules = RustRules,
    private val seed: () -> Long = { Random.nextLong(1L shl 32) },
) {
    fun resume(): LocalGame {
        val book = storage.read()?.let { codec.decodeFromString<Logbook>(it) } ?: Logbook()
        require(book.train.stop in journeyStops)
        require(book.train.endings.all { (id,record) ->
            id in UNDERPASS..SURFACE && record.finish.level == id && record.ticket.level == TICKET
        })
        require(book.selected in 1..19 && book.best.keys.all { it in stops })
        for (records in listOf(book.attempts, book.best)) {
            require(records.all { (level, save) -> level == save.level && level in 1..19 })
        }
        if (book.atlas == null) {
            // Rebuild once from previously saved clears without changing the active crossing.
            val examples = book.savedRoutes().map { it.second }.distinct()
            val updated = book.copy(atlas = examples.fold(Atlas()) { atlas, save ->
                atlas.observe(rules.resolve(save, null))
            })
            if (book.attempts.isNotEmpty()) storage.write(codec.encodeToString(updated))
            return open(updated, updated.selected)
        }
        return open(book, book.selected)
    }

    fun open(book: Logbook, level: Int, fresh: Boolean = false): LocalGame {
        require(level !in journeyStops || level == book.train.stop)
        val attempt = book.attempts[level]
        val saved = when {
            attempt == null -> Save(level, seed())
            fresh -> attempt.copy(moves = emptyList())
            else -> attempt
        }
        return commit(book, rules.resolve(saved, null))
    }

    fun travel(game: LocalGame, destination: Int): LocalGame {
        val (book,board) = game
        val route = requireNotNull(board.journey)
        require(book.selected == book.train.stop && book.selected == board.level)
        val revisit = board.level in UNDERPASS..SURFACE && destination == TICKET
        require(revisit || destination in route.onward)
        val next = book.copy(train = book.train.copy(stop = destination))
        // Reopening the junction never erases earlier endings or a separate station save.
        val crossing = if (revisit) book.attempts.getValue(TICKET).copy(moves = emptyList())
            else Save(destination, seed())
        return commit(next, rules.resolve(crossing, null))
    }

    fun play(book: Logbook, direction: Direction): LocalGame =
        commit(book, rules.resolve(book.attempts.getValue(book.selected), direction))

    fun place(game: LocalGame, cell: Int?): LocalGame {
        require(game.board.level == 8 && game.board.turn == 0 && game.book.selected == 8)
        require(cell == null || game.board.canPlace(cell))
        val save = game.book.attempts.getValue(8)
        return commit(game.book, rules.resolve(save.copy(pontoon = cell), null))
    }

    fun suggestions(game: LocalGame, enabled: Boolean): LocalGame {
        val book = game.book.copy(suggest = enabled)
        storage.write(codec.encodeToString(book))
        return game.copy(book = book)
    }

    fun newPractice(book: Logbook): LocalGame =
        commit(book, rules.resolve(Save(7, seed()), null))

    fun preview(save: Save): LocalTurn = rules.resolve(save, null)

    fun branch(book: Logbook, turn: Int, source: Save = book.attempts.getValue(book.selected)): LocalGame {
        require(source.level !in journeyStops ||
            (source.level == book.train.stop && source == book.attempts[book.train.stop]))
        require(turn in 0..source.moves.size)
        val result = rules.resolve(source.copy(moves = source.moves.take(turn)), null)
        return commit(book, result, preserve = true)
    }

    private fun commit(book: Logbook, result: LocalTurn, preserve: Boolean = false): LocalGame {
        val (save, board) = result
        val won = board.current.outcome == Outcome.Rescued
        val previous = book.best[save.level]
        val displaced = book.attempts[save.level]
        val passengerWin = won && save.level == 6 && board.current.pickedUp
        val personalBest = won && save.level in stops && (previous == null || previous.moves.size > save.moves.size)
        val updated = book.copy(
            selected = save.level,
            train = book.train.record(book, result),
            atlas = (book.atlas ?: Atlas()).observe(result),
            attempts = book.attempts + (save.level to save),
            best = if (personalBest) book.best + (save.level to save) else book.best,
            passengerSaved = book.passengerSaved || passengerWin,
            lastBranch = if (preserve && displaced != null && displaced.moves.isNotEmpty()) displaced else book.lastBranch,
            passengerRoute = if (passengerWin) save else book.passengerRoute,
            echo = if (won && save.level == 8 && (book.echo == null || board.current.pickedUp)) save else book.echo,
            lastPractice = if (won && save.level == 7) save else book.lastPractice,
        )
        if (updated != book) storage.write(codec.encodeToString(updated))
        return LocalGame(updated, board, result.previews)
    }

    fun reset(): LocalGame {
        storage.clear()
        return resume()
    }
}
