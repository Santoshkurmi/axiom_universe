package dev.axiom.wake

import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Receipt(
    @SerialName("attempt_id") val attemptId: String,
    val revision: Int,
    val view: Board,
) {
    fun validate(): Receipt = apply {
        UUID.fromString(attemptId)
        require(view.validate().turn == revision && view.level in stops)
    }
}

@Serializable
private data class Guest(val token: String)
@Serializable
private data class Progress(val completed: Set<Int>)
@Serializable
private data class Begin(@SerialName("request_id") val requestId: String, val level: Int)
@Serializable
private data class Action(
    @SerialName("action_id") val actionId: String,
    val revision: Int,
    val direction: Direction,
)
@Serializable
private data class Account(
    val origin: String,
    val token: String,
    val receipt: Receipt? = null,
    val pendingStart: Begin? = null,
    val pendingAction: Action? = null,
)

data class OnlineGame(val receipt: Receipt, val completed: Set<Int>)

/** All calls are serialized on the same worker as local play. Never opens a local logbook. */
class OnlinePlay(private val storage: Storage, private val api: GuestApi) {
    private fun load(): Account? = storage.read()?.let {
        val value = codec.decodeFromString<Account>(it)
        require(value.origin == api.origin && value.token.matches(Regex("[0-9a-f]{64}")))
        require(value.pendingStart == null || value.pendingAction == null)
        value.receipt?.validate()
        value
    }

    private fun persist(account: Account): Account = account.also { storage.write(codec.encodeToString(it)) }

    private fun request(a: Account, method: String, path: String, body: String? = null): String {
        try {
            return api.request(method, path, a.token, body)
        } catch (error: ServiceError) {
            if (error.status == 401) storage.clear()
            throw error
        }
    }

    fun connect(): OnlineGame {
        val account = load() ?: run {
            val guest = codec.decodeFromString<Guest>(api.request("POST", "/v1/guests"))
            require(guest.token.matches(Regex("[0-9a-f]{64}")))
            persist(Account(api.origin, guest.token))
        }
        val restored = when {
            account.pendingStart != null || account.pendingAction != null -> submit(account)
            account.receipt == null -> begin(account, 1)
            else -> account
        }
        val latest = refresh(restored)
        val progress = codec.decodeFromString<Progress>(request(latest, "GET", "/v1/progress"))
        return OnlineGame(requireNotNull(latest.receipt), progress.completed)
    }

    private fun current(game: OnlineGame): Account {
        val value = requireNotNull(load())
        check(value.receipt == game.receipt && value.pendingStart == null && value.pendingAction == null)
        return value
    }

    private fun begin(account: Account, level: Int): Account {
        require(level in stops)
        val pending = account.copy(pendingStart = Begin(UUID.randomUUID().toString(), level))
        return submit(persist(pending))
    }

    fun start(game: OnlineGame, level: Int): OnlineGame =
        game.copy(receipt = requireNotNull(begin(current(game), level).receipt))

    fun play(game: OnlineGame, direction: Direction): OnlineGame {
        val account = current(game)
        val before = game.receipt
        require(direction in before.view.legal)
        val action = Action(UUID.randomUUID().toString(), before.revision, direction)
        val accepted = submit(persist(account.copy(pendingAction = action)))
        val receipt = requireNotNull(accepted.receipt)
        val completed = if (receipt.view.current.outcome == Outcome.Rescued) {
            game.completed + receipt.view.level
        } else game.completed
        return OnlineGame(receipt, completed)
    }

    private fun refresh(account: Account): Account {
        val previous = requireNotNull(account.receipt)
        val raw = request(account, "GET", "/v1/attempts/${previous.attemptId}")
        val latest = codec.decodeFromString<Receipt>(raw).validate()
        require(latest.attemptId == previous.attemptId && latest.revision >= previous.revision)
        return persist(account.copy(receipt = latest, pendingAction = null))
    }

    private fun submit(account: Account): Account {
        val start = account.pendingStart
        val action = account.pendingAction
        val previous = account.receipt
        val raw = try {
            if (start != null) {
                request(account, "POST", "/v1/attempts", codec.encodeToString(start))
            } else {
                val id = requireNotNull(previous).attemptId
                request(account, "POST", "/v1/attempts/$id/moves", codec.encodeToString(requireNotNull(action)))
            }
        } catch (e: ServiceError) {
            if (action != null && (e.status == 409 || e.status == 422)) return refresh(account)
            if (start != null && e.status == 429) persist(account.copy(pendingStart = null))
            throw e
        }
        val result = codec.decodeFromString<Receipt>(raw).validate()
        if (start != null) {
            require(result.view.level == start.level && result.revision == 0)
        } else {
            require(result.attemptId == previous?.attemptId && result.revision == requireNotNull(action).revision + 1)
            require(result.view.current.direction == action.direction)
        }
        return persist(account.copy(receipt = result, pendingAction = null, pendingStart = null))
    }

    fun delete() {
        val account = load() ?: return
        try {
            request(account, "DELETE", "/v1/guest")
        } catch (error: ServiceError) {
            if (error.status != 401) throw error
        }
        storage.clear()
    }
}
