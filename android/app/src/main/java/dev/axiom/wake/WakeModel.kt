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
    val preview: LocalTurn? = null,
    val remote: OnlineGame? = null,
    val online: Boolean = false,
    val selection: Direction? = null,
    val review: Int? = null,
    val busy: Boolean = false,
    val justMoved: Boolean = false,
    val error: String? = null,
) {
    val board get() = if (online) remote?.receipt?.view else preview?.board ?: game?.board
    val canChoose get() = error == null && !busy && review == null && board?.current?.outcome == Outcome.Active

    fun select(order: Direction?): PlayState {
        val visible = board ?: return this
        if (!canChoose || (order != null && order !in visible.legal)) return this
        return copy(selection = order)
    }

    fun inspect(turn: Int?): PlayState {
        val visible = board ?: return this
        if (busy || (turn != null && turn !in visible.frames.indices)) return this
        return copy(review = turn, selection = null, justMoved = false, preview = if (turn == null) null else preview)
    }
}

class WakeModel(application: Application, private val local: LocalPlay) : AndroidViewModel(application) {
    constructor(application: Application) : this(application,
        LocalPlay(DeviceFile(File(application.noBackupFilesDir, "logbook.json"))))
    private val network by lazy {
        OnlinePlay(
            DeviceFile(File(application.noBackupFilesDir, "guest.json")),
            HttpGuestApi(BuildConfig.API_ORIGIN, BuildConfig.DEBUG),
        )
    }
    private val current = MutableStateFlow(PlayState())
    val state = current.asStateFlow()

    private val rooms = MutableStateFlow<RoomSession?>(null)
    internal val roomState = rooms.asStateFlow()

    init { resume() }

    internal fun coverRooms() {
        rooms.value = rooms.value?.cover()
    }

    internal fun closeRooms() {
        if (rooms.value?.busy != true) rooms.value = null
    }

    internal fun readRoom(query: RoomRead) {
        val session = rooms.value
        if (session == null && query != RoomRead.Index) return
        if (session != null && !session.accepts(query)) return
        inRoom { network.room(query) }
    }

    internal fun writeRoom(write: RoomWrite) {
        if (rooms.value?.accepts(write) != true) return
        if (write is RoomWrite.Create && write.source != null) {
            val source = current.value.remote?.receipt ?: return
            if (!source.shareable() || source.attemptId != write.source) return
        }
        inRoom { network.room(write) }
    }

    private fun inRoom(operation: () -> RoomPage) {
        val guest = current.value
        if (!guest.online || guest.remote == null || guest.busy || guest.error != null) return
        val before = rooms.value ?: RoomSession()
        if (before.busy) return
        rooms.value = before.copy(busy = true, error = null, covered = false)
        viewModelScope.launch {
            try {
                val page = withContext(Dispatchers.IO) { operation() }
                rooms.value = rooms.value?.received(page)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val status = (e as? ServiceError)?.status
                if (status == 401) {
                    current.value = guest.copy(remote = null, selection = null, review = null,
                        error = "Your guest session ended. Reconnect to start a new one.")
                    rooms.value = null
                } else {
                    // Never keep an expired code or withdrawn replay on the screen.
                    rooms.value = RoomSession(error = roomError(status))
                }
            }
        }
    }

    private fun update(move: Boolean = false, operation: () -> LocalGame) {
        val before = current.value
        if (before.busy || rooms.value != null) return
        current.value = before.copy(busy = true, error = null)
        viewModelScope.launch {
            try {
                current.value = PlayState(game = withContext(Dispatchers.IO) { operation() }, justMoved = move)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.value = before.copy(error = "Could not read or save this rescue. Retry before continuing.")
            } catch (_: LinkageError) {
                current.value = before.copy(error = "The game library could not load on this device.")
            }
        }
    }

    private fun connected(move: Boolean = false, operation: () -> OnlineGame?) {
        val before = current.value
        if (before.busy || rooms.value != null) return
        val pending = before.copy(preview = null, online = true, busy = true, selection = null, review = null, error = null)
        current.value = pending
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { operation() }
                current.value = PlayState(game = before.game, online = result != null, remote = result, justMoved = move)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val error = when ((e as? ServiceError)?.status) {
                    401 -> "This guest session has ended. Reconnect to start a new one."
                    409 -> "The featured rescue has changed. Reconnect for the current week."
                    429 -> "The guest limit has been reached. Local play is available."
                    else -> "Connection interrupted. Reconnect to check the last confirmed turn."
                }
                current.value = pending.copy(busy = false, error = error,
                    remote = if ((e as? ServiceError)?.status == 401) null else pending.remote)
            }
        }
    }

    fun connect() = connected { network.connect() }
    fun deleteGuest() = connected { network.delete(); null }

    fun resume() = update { local.resume() }
    fun reset() = update { local.reset() }
    fun select(direction: Direction?) { current.value = current.value.select(direction) }
    fun inspect(turn: Int?) { current.value = current.value.inspect(turn) }

    fun launch(level: Int, fresh: Boolean = false) {
        val state = current.value
        if (state.online) {
            val remote = state.remote ?: return
            if (state.error == null) connected {
                val week = remote.receipt.week
                if (fresh && week != null && week == remote.harbor.featured.week) {
                    network.weekly(remote, week, fresh = true)
                } else network.open(remote, level, fresh)
            }
            return
        }
        val book = state.game?.book ?: return
        update { local.open(book, level, fresh) }
    }

    fun travel(stop: Int) {
        val state = current.value
        val game = state.game ?: return
        if (!state.online && state.review == null) update { local.travel(game, stop) }
    }

    fun weekly(week: String) {
        val state = current.value
        val remote = state.remote ?: return
        if (state.error == null) connected { network.weekly(remote, week) }
    }

    fun commit() {
        val state = current.value
        val selection = state.selection ?: return
        val game = state.game ?: return
        if (!state.canChoose) return
        val remote = state.remote
        if (state.online && remote != null) connected(move = true) { network.play(remote, selection) }
        else if (!state.online) update(move = true) { local.play(game.book, selection) }
    }

    fun place(cell: Int?) {
        val state = current.value
        val game = state.game ?: return
        if (state.canChoose && !state.online) update { local.place(game, cell) }
    }

    fun newPractice() {
        val state = current.value
        val game = state.game ?: return
        if (!state.online) update { local.newPractice(game.book) }
    }

    fun suggestions(enabled: Boolean) {
        val state = current.value
        val game = state.game ?: return
        if (!state.online) update { local.suggestions(game, enabled) }
    }

    fun showRecord(save: Save, turn: Int = 0) {
        val before = current.value
        if (before.busy || before.online) return
        current.value = before.copy(busy = true)
        viewModelScope.launch {
            current.value = try {
                val preview = withContext(Dispatchers.IO) { local.preview(save) }
                require(turn in preview.board.frames.indices)
                before.copy(preview = preview, review = turn, selection = null, justMoved = false)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                before.copy(error = "This archived route could not be opened.")
            }
        }
    }

    internal fun restoreLesson() {
        val state = current.value
        if (!state.canGuide || state.busy) return
        val game = state.game ?: return
        val turn = game.board.guidedTurns()
        if (turn < game.board.turn) update { local.branch(game.book, turn) }
    }

    fun branch() {
        val state = current.value
        if (state.online) return
        if (state.preview?.board?.journey != null) return
        val turn = state.review ?: return
        val game = state.game ?: return
        val source = state.preview?.save ?: game.book.attempts.getValue(game.book.selected)
        update { local.branch(game.book, turn, source) }
    }
}
