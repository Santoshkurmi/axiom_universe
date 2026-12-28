package dev.axiom.wake

import java.time.Instant
import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal val inviteFormat = Regex("T?[0-9A-F]{12}")

private fun String.canonicalId() = apply {
    require(UUID.fromString(this).toString() == this)
}

@Serializable
internal enum class RoomStatus {
    @SerialName("inviting") Inviting,
    @SerialName("playing") Playing,
    @SerialName("submitted") Submitted,
    @SerialName("complete") Complete,
}

@Serializable
internal data class RoomLink(val id: String, val complete: Boolean, val deadline: String, val tug: Boolean = false)

@Serializable
internal data class RoomList(val rooms: List<RoomLink>) {
    fun validate() = apply {
        require(rooms.size <= 9 && rooms.count { !it.complete } <= 1)
        require(rooms.map { it.id }.distinct().size == rooms.size)
        rooms.forEach {
            it.id.canonicalId()
            Instant.parse(it.deadline)
        }
    }
}

@Serializable
internal data class Room(
    val id: String,
    val player: Int,
    val status: RoomStatus,
    val deadline: String,
    val revision: Int,
    val invite: String? = null,
    val sheet: MatchSheet? = null,
    val previous: Board? = null,
    val tug: Boolean = false,
    val board: Board? = null,
) {
    fun validate() = apply {
        id.canonicalId()
        Instant.parse(deadline)
        require(player in 1..2 && revision in 0..21)
        require((invite != null) == (status == RoomStatus.Inviting))
        invite?.let { require(it.startsWith("T") == tug) }
        if (tug) {
            require(sheet == null && previous == null)
            when (status) {
                RoomStatus.Inviting -> {
                    require(player == 1 && revision == 0 && board == null)
                    require(inviteFormat.matches(requireNotNull(invite)))
                }
                RoomStatus.Submitted -> require(player == 1 && revision == 0 && board == null)
                RoomStatus.Playing, RoomStatus.Complete -> {
                    val relay = requireNotNull(board).validate()
                    require(relay.level == 20 && relay.limit in 4..7 && relay.passenger == null)
                    require((relay.wall == null) == (relay.turn == 0))
                    require((relay.current.outcome == Outcome.Active) == (status == RoomStatus.Playing))
                    require(if (player == 1) revision == 0 && status == RoomStatus.Complete else revision == relay.turn)
                    relay.frames.drop(1).forEachIndexed { i, frame ->
                        require(frame.response == requireNotNull(relay.recording)[i])
                    }
                }
            }
            return@apply
        }
        require(board == null)
        previous?.let { prior ->
            require(status == RoomStatus.Playing || status == RoomStatus.Submitted)
            require(prior.validate().current.outcome != Outcome.Active && prior.level in stops)
            require(prior.turn <= revision)
            if (status == RoomStatus.Playing) {
                val now = requireNotNull(sheet?.current)
                require(now.round > 1 && now.board.turn == 0 && now.board.level != prior.level)
            }
        }
        when (status) {
            RoomStatus.Inviting -> {
                require(player == 1 && revision == 0 && sheet == null)
                require(inviteFormat.matches(requireNotNull(invite)))
            }
            RoomStatus.Playing -> {
                val active = requireNotNull(requireNotNull(sheet).validate().current)
                require(active.player == player && revision >= active.board.turn + active.round - 1)
            }
            RoomStatus.Submitted -> require(sheet == null && revision >= 3)
            RoomStatus.Complete -> {
                val comparisons = requireNotNull(sheet).validate().results
                require(comparisons.size == 3)
                require(comparisons.sumOf { if (player == 1) it.first.turn else it.second.turn } == revision)
            }
        }
    }
}

internal sealed interface RoomPage {
    data class Lobby(val list: RoomList) : RoomPage
    data class Detail(val room: Room) : RoomPage
    data class Pending(val description: String) : RoomPage
}

internal sealed interface RoomRead {
    data object Index : RoomRead
    data object Retry : RoomRead
    data class Latest(val id: String) : RoomRead
}

/** Persist the exact intent, never an arbitrary path or authentication token. */
@Serializable
internal sealed class RoomWrite {
    @Serializable @SerialName("create")
    data class Create(val request: String = UUID.randomUUID().toString(), val source: String? = null) : RoomWrite()

    @Serializable @SerialName("join")
    data class Join(val invite: String) : RoomWrite()

    @Serializable @SerialName("move")
    data class Move(val id: String, val player: Int, val revision: Int, val order: Direction,
        val action: String = UUID.randomUUID().toString(), val pontoon: Int? = null) : RoomWrite()

    @Serializable @SerialName("leave")
    data class Leave(val id: String) : RoomWrite()

    fun description(): String = when (this) {
        is Create -> if (source == null) "Create invitation" else "Offer recorded route"
        is Join -> "Join invitation"
        is Move -> "Move ${order.wire} · Action ${revision + 1}"
        is Leave -> "Remove shared room"
    }

    fun validate() = apply {
        when (this) {
            is Create -> { request.canonicalId(); source?.canonicalId() }
            is Join -> require(inviteFormat.matches(invite))
            is Move -> {
                id.canonicalId()
                action.canonicalId()
                require(player in 1..2 && revision in 0..20)
                if (pontoon != null) require(player == 2 && revision == 0 && pontoon in 0..24)
            }
            is Leave -> id.canonicalId()
        }
    }
}

internal typealias RoomCall = (method: String, path: String, body: String?) -> String

/** A room command never consumes or clears a pending solo move. */
internal class GuestRooms(
    private val call: RoomCall,
    private val pending: RoomWrite?,
    private val save: (RoomWrite?) -> Unit,
) {
    private val root = "/v1/rooms"

    private fun index(): RoomPage.Lobby =
        RoomPage.Lobby(codec.decodeFromString<RoomList>(call("GET", root, null)).validate())

    private fun latest(id: String): RoomPage.Detail {
        val room = codec.decodeFromString<Room>(call("GET", "$root/${id.canonicalId()}", null)).validate()
        require(room.id == id)
        return RoomPage.Detail(room)
    }

    fun read(query: RoomRead): RoomPage {
        if (pending != null) {
            if (query == RoomRead.Retry) return submit(pending, retry = true)
            return RoomPage.Pending(pending.description())
        }
        return if (query is RoomRead.Latest) latest(query.id) else index()
    }

    fun write(command: RoomWrite): RoomPage {
        if (pending != null) return RoomPage.Pending(pending.description())
        command.validate()
        save(command)
        return submit(command, retry = false)
    }

    private fun send(command: RoomWrite): String = when (command) {
        is RoomWrite.Create -> call("POST", root,
            buildJsonObject {
                put("request_id", command.request)
                command.source?.let { put("source_attempt", it) }
            }.toString())
        is RoomWrite.Join -> call("POST", "$root/join",
            buildJsonObject { put("invite", command.invite) }.toString())
        is RoomWrite.Leave -> call("DELETE", "$root/${command.id}", null)
        is RoomWrite.Move -> call("POST", "$root/${command.id}/moves",
            buildJsonObject {
                put("action_id", command.action)
                put("revision", command.revision)
                put("direction", command.order.wire)
                command.pontoon?.let { put("pontoon", it) }
            }.toString())
    }

    private fun submit(command: RoomWrite, retry: Boolean): RoomPage {
        command.validate()
        val raw = try {
            send(command)
        } catch (e: ServiceError) {
            // 401 deletes the entire account in the shared request handler.
            if (e.status in listOf(400, 404, 409, 422, 429)) save(null)
            if (command is RoomWrite.Move && e.status in listOf(409, 422)) return latest(command.id)
            throw e
        }
        if (command is RoomWrite.Leave) {
            require(codec.decodeFromString<Map<String, Boolean>>(raw)["removed"] == true)
            save(null)
            return index()
        }
        val result = codec.decodeFromString<Room>(raw).validate()
        when (command) {
            is RoomWrite.Create -> require(result.player == 1 && result.tug == (command.source != null))
            is RoomWrite.Join -> require(result.player == 2 && result.tug == command.invite.startsWith("T"))
            is RoomWrite.Move -> {
                require(result.id == command.id && result.player == command.player)
                require(result.status != RoomStatus.Inviting && result.revision == command.revision + 1)
                if (command.pontoon != null) require(result.board?.wall == command.pontoon)
            }
            is RoomWrite.Leave -> error("Removal has no room response")
        }
        save(null)
        // A replayed receipt may be older than the current room, including after settlement.
        return if (retry) latest(result.id) else RoomPage.Detail(result)
    }
}
