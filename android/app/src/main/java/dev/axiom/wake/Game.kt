package dev.axiom.wake

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import uniffi.axiom_android.localTurn

internal val codec = Json { encodeDefaults = true }

@Serializable
enum class Direction(val label: String, val symbol: String, val dx: Int, val dy: Int) {
    @SerialName("north") North("North", "↑", 0, -1),
    @SerialName("east") East("East", "→", 1, 0),
    @SerialName("south") South("South", "↓", 0, 1),
    @SerialName("west") West("West", "←", -1, 0);

    val wire get() = name.lowercase()
}

@Serializable
enum class Outcome {
    @SerialName("active") Active,
    @SerialName("rescued") Rescued,
    @SerialName("collision") Collision,
    @SerialName("exhausted") Exhausted,
}

@Serializable
data class Frame(
    val skiff: Int,
    val sentinel: Int,
    @SerialName("picked_up") val pickedUp: Boolean,
    val outcome: Outcome,
    val direction: Direction?,
    val response: Direction?,
    val blocked: Boolean,
    val projection: Int? = null,
    val queued: Direction? = null,
)

@Serializable
data class Board(
    val edition: Int,
    val level: Int,
    val name: String,
    val limit: Int,
    val berth: Int,
    val pad: Int,
    val wall: Int?,
    val passenger: Int?,
    val frames: List<Frame>,
    val legal: List<Direction>,
    val recording: List<Direction>? = null,
    val journey: Journey? = null,
) {
    val turn get() = frames.lastIndex
    val current get() = frames.last()
    val companionName get() = if (recording == null) "ring" else "tug"

    fun canPlace(cell: Int): Boolean = recording != null && turn == 0 && cell in 0..24 &&
        cell !in listOf(current.skiff, current.sentinel, berth, pad, passenger)

    fun validate(): Board = apply {
        require(edition == 1 && level in 1..20 && limit in 1..7 && turn in 0..limit)
        require((level in journeyStops) == (journey != null))
        journey?.let {
            require(if (level in UNDERPASS..TOWER) it.surge == 2 || it.surge == 3 else it.surge == null)
            require(it.onward.all { next -> next in TICKET..SURFACE })
            require(it.onward.isEmpty() || current.outcome == Outcome.Rescued)
        }
        require(if (level == 8 || level == 20) recording?.size == limit else recording == null)
        require(listOfNotNull(berth, pad, wall, passenger).all { it in 0..24 })
        frames.forEachIndexed { i, f ->
            require(f.skiff in 0..24 && f.sentinel in 0..24)
            require((f.direction == null) == (i == 0))
            val idle = i == 0 || (level == 12 && i == 1)
            if (idle) require(f.response == null && !f.blocked)
            else if (f.response == null) require(level == 9 && f.blocked)
            require(if (level == 11) f.projection != null && f.projection in 0..24 else f.projection == null)
            require(if (level == 12) f.queued == f.direction else f.queued == null)
            require(i == turn || f.outcome == Outcome.Active)
        }
        require((current.outcome == Outcome.Active) == legal.isNotEmpty())
    }
}

@Serializable
data class Save(
    val level: Int,
    val seed: Long,
    val moves: List<Direction> = emptyList(),
    val edition: Int = 1,
    val pontoon: Int? = null,
)

@Serializable
internal data class NativeReply(
    val save: Save? = null,
    val view: Board? = null,
    val error: String? = null,
    val facts: List<Fact> = emptyList(),
    val previews: List<Frame> = emptyList(),
)

data class LocalTurn(
    val save: Save, val board: Board, val facts: List<Fact> = emptyList(),
    val previews: List<Frame> = emptyList(),
)

fun interface Rules {
    fun resolve(save: Save, direction: Direction?): LocalTurn
}

object RustRules : Rules {
    override fun resolve(save: Save, direction: Direction?): LocalTurn {
        val raw = localTurn(codec.encodeToString(save), direction?.wire)
        val result = codec.decodeFromString<NativeReply>(raw)
        require(result.error == null) { result.error.orEmpty() }
        val next = requireNotNull(result.save)
        val board = requireNotNull(result.view).validate()
        require(next == if (direction == null) save else save.copy(moves = save.moves + direction))
        require(board.level == next.level && board.turn == next.moves.size)
        return LocalTurn(next, board, result.facts, result.previews)
    }
}
