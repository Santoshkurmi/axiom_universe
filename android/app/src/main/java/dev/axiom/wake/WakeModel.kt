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

data class PlayState(
    val game: LocalGame? = null,
    val selection: Direction? = null,
    val review: Int? = null,
    val busy: Boolean = false,
    val error: String? = null,
) {
    val board get() = game?.board
    val canChoose get() = !busy && review == null && board?.current?.outcome == Outcome.Active

    fun select(order: Direction?): PlayState {
        val visible = board ?: return this
        if (!canChoose || (order != null && order !in visible.legal)) return this
        return copy(selection = order)
    }

    fun inspect(turn: Int?): PlayState {
        val visible = board ?: return this
        if (busy || (turn != null && turn !in visible.frames.indices)) return this
        return copy(review = turn, selection = null)
    }
}

class WakeModel(application: Application, private val local: LocalPlay) : AndroidViewModel(application) {
    constructor(application: Application) : this(application,
        LocalPlay(DeviceFile(File(application.noBackupFilesDir, "logbook.json"))))
    private val current = MutableStateFlow(PlayState())
    val state = current.asStateFlow()

    init { resume() }

    private fun update(operation: () -> LocalGame) {
        val before = current.value
        if (before.busy) return
        current.value = before.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                current.value = PlayState(game = withContext(Dispatchers.IO) { operation() })
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.value = before.copy(error = "Could not read or save this rescue. Retry before continuing.")
            } catch (_: LinkageError) {
                current.value = before.copy(error = "The game library could not load on this device.")
            }
        }
    }

    fun resume() = update { local.resume() }
    fun reset() = update { local.reset() }
    fun select(direction: Direction?) { current.value = current.value.select(direction) }
    fun inspect(turn: Int?) { current.value = current.value.inspect(turn) }

    fun launch(level: Int, fresh: Boolean = false) {
        val book = current.value.game?.book ?: return
        update { local.open(book, level, fresh) }
    }

    fun commit() {
        val state = current.value
        val selection = state.selection ?: return
        val game = state.game ?: return
        if (state.canChoose) update { local.play(game.book, selection) }
    }

    fun branch() {
        val state = current.value
        val turn = state.review ?: return
        val game = state.game ?: return
        update { local.branch(game.book, turn) }
    }
}
