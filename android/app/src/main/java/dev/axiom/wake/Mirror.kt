package dev.axiom.wake

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.random.Random
import uniffi.axiom_android.mirrorTurn

@Serializable
data class Seat(val player: Int, val round: Int, val board: Board)

@Serializable
data class Comparison(
    val first: Board,
    val second: Board,
    @SerialName("first_halves") val firstHalves: Int,
    val divergence: Int?,
) {
    fun validate() {
        first.validate()
        second.validate()
        require(first.level in stops && first.level == second.level && first.limit == second.limit)
        require(first.frames.first() == second.frames.first() && first.pad == second.pad && first.berth == second.berth)
        require(first.current.outcome != Outcome.Active && second.current.outcome != Outcome.Active)
        require(firstHalves in 0..2)
        require(divergence == null || divergence in 1..minOf(first.turn, second.turn))
    }
}

@Serializable
data class MatchSheet(val current: Seat?, val results: List<Comparison>) {
    fun validate(): MatchSheet = apply {
        if (current != null) {
            require(results.isEmpty() && current.player in 1..2 && current.round in 1..3)
            require(current.board.level in stops && current.board.validate().current.outcome == Outcome.Active)
        } else {
            require(results.size == 3)
            results.forEach { it.validate() }
        }
    }
}

@Serializable
internal data class MirrorReply(
    val save: String? = null,
    val sheet: MatchSheet? = null,
    val error: String? = null,
)

internal fun interface MatchEngine {
    fun resolve(save: String?, seed: Int, order: String?): MirrorReply
}

internal class MatchStore(
    private val storage: Storage,
    private val engine: MatchEngine = MatchEngine { raw, seed, order ->
        codec.decodeFromString<MirrorReply>(mirrorTurn(raw, seed, order))
    },
    private val randomSeed: () -> Int = { Random.nextInt() },
) {
    fun advance(move: Direction? = null, fresh: Boolean = false): MatchSheet {
        require(!fresh || move == null)
        val previous = if (fresh) null else storage.read()
        require(previous != null || move == null)
        val result = engine.resolve(previous, if (previous == null) randomSeed() else 0, move?.wire)
        require(result.error == null)
        val sheet = requireNotNull(result.sheet).validate()
        val save = requireNotNull(result.save)
        if (previous != save) storage.write(save)
        return sheet
    }
}

data class MatchState(val sheet: MatchSheet? = null, val busy: Boolean = false, val failed: Boolean = false) {
    fun accepts(displayed: Seat, order: Direction): Boolean =
        !busy && !failed && displayed == sheet?.current && order in displayed.board.legal
}

class MirrorModel internal constructor(app: Application, private val store: MatchStore) : AndroidViewModel(app) {
    constructor(app: Application) : this(app, MatchStore(DeviceFile(File(app.noBackupFilesDir, "friendly.json"))))
    private val current = MutableStateFlow(MatchState())
    val state = current.asStateFlow()

    init { update() }

    fun commit(displayed: Seat, order: Direction) {
        if (current.value.accepts(displayed, order)) submit(order, false)
    }

    fun update(fresh: Boolean = false) = submit(null, fresh)

    private fun submit(move: Direction?, fresh: Boolean) {
        val before = current.value
        if (before.busy) return
        current.value = before.copy(busy = true)
        viewModelScope.launch {
            try {
                current.value = MatchState(sheet = withContext(Dispatchers.IO) { store.advance(move, fresh) })
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.value = MatchState(failed = true)
            } catch (_: LinkageError) {
                current.value = MatchState(failed = true)
            }
        }
    }
}

internal fun scoreText(halves: Int): String = when (halves) {
    1 -> "½"
    3, 5 -> "${halves / 2}½"
    else -> (halves / 2).toString()
}
