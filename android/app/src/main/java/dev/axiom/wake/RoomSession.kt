package dev.axiom.wake

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class RoomSession(
    val page: RoomPage? = null,
    val busy: Boolean = false,
    val error: String? = null,
    val covered: Boolean = false,
) {
    fun cover() = RoomSession(busy = busy, covered = true)
    fun received(page: RoomPage): RoomSession =
        if (covered) RoomSession(covered = true) else RoomSession(page = page)

    val current get() = (page as? RoomPage.Detail)?.room
    val active get() = (page as? RoomPage.Lobby)?.list?.rooms?.firstOrNull { !it.complete }

    fun accepts(write: RoomWrite): Boolean {
        if (busy || error != null || covered) return false
        val room = current
        return when (write) {
            is RoomWrite.Create, is RoomWrite.Join -> page is RoomPage.Lobby && active == null
            is RoomWrite.Leave -> room?.id == write.id
            is RoomWrite.Move -> room != null && room.status == RoomStatus.Playing &&
                room.id == write.id && room.player == write.player && room.revision == write.revision &&
                if (room.tug) {
                    val board = requireNotNull(room.board)
                    val valid = if (room.revision == 0) write.pontoon != null && board.canPlace(write.pontoon)
                        else write.pontoon == null
                    valid && write.order in board.withPlacement(write.pontoon).legal
                } else write.pontoon == null && room.sheet?.current?.board?.legal?.contains(write.order) == true
        }
    }

    fun accepts(query: RoomRead): Boolean {
        if (busy || (covered && query != RoomRead.Index)) return false
        return when (query) {
            RoomRead.Index -> true
            RoomRead.Retry -> page is RoomPage.Pending
            is RoomRead.Latest -> query.id == current?.id ||
                (page as? RoomPage.Lobby)?.list?.rooms?.any { it.id == query.id } == true
        }
    }
}

internal fun roomError(status: Int?) = when (status) {
    400 -> "The service could not read the request. Return to rooms and try again."
    404 -> "This invitation or room is unavailable. It may have expired or been removed."
    409 -> "The room has changed or you already have an active match. Refresh your rooms."
    422 -> "No receiving board was found for this route. Try a different rescue."
    429 -> "Room limit reached. Wait before trying another code or creating a new invitation."
    else -> "Could not confirm the room state. Check your connection and reopen rooms to recover any pending request."
}

internal fun normalizedCode(text: String): String =
    text.filterNot { it == '-' || it.isWhitespace() }.uppercase(Locale.ROOT)

internal fun deadlineLabel(iso: String, zone: ZoneId = ZoneId.systemDefault()): String =
    DateTimeFormatter.ofPattern("d MMM · HH:mm z", Locale.getDefault()).withZone(zone).format(Instant.parse(iso))

internal fun Receipt.shareable(): Boolean = view.level in stops && week == null &&
    revision in 4..7 && revision == view.turn && view.current.outcome == Outcome.Rescued

/** A local preview only. The service validates both fields of the launch command. */
internal fun Board.withPlacement(cell: Int?): Board {
    if (cell == null || !canPlace(cell)) return this
    val from = current.skiff
    return copy(wall = cell, legal = legal.filterNot { from + it.dx + it.dy * 5 == cell })
}
