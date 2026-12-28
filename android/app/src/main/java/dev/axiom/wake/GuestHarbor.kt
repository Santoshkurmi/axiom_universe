package dev.axiom.wake

import java.time.LocalDate
import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Feature(@SerialName("week_of") val week: String, val level: Int)

@Serializable
data class RouteRef(
    @SerialName("attempt_id") val id: String,
    val level: Int,
    val revision: Int,
    @SerialName("week_of") val week: String? = null,
    val cleared: Boolean = false,
)

@Serializable
data class GuestHarbor(
    val completed: Set<Int>,
    val routes: List<RouteRef>,
    val featured: Feature,
    val weeks: List<RouteRef>,
) {
    fun validate(): GuestHarbor = apply {
        require(completed.all { it in stops } && featured.level in stops)
        LocalDate.parse(featured.week)
        require(routes.map { it.level }.distinct().size == routes.size)
        require(weeks.map { it.week }.distinct().size == weeks.size)
        require(routes.all { it.week == null } && weeks.all { it.week != null })
        for (slot in routes + weeks) {
            require(slot.level in stops && slot.revision in 0..7)
            UUID.fromString(slot.id)
            slot.week?.let { LocalDate.parse(it) }
        }
    }

    fun accepted(receipt: Receipt): GuestHarbor {
        val level = receipt.view.level
        val won = receipt.view.current.outcome == Outcome.Rescued
        val progress = if (won) completed + level else completed
        val slot = RouteRef(receipt.attemptId, level, receipt.revision, receipt.week)
        if (receipt.week == null) {
            return copy(completed = progress, routes = (routes.filterNot { it.level == level } + slot).sortedBy { it.level })
        }
        val earlier = weeks.find { it.week == receipt.week }
        val updated = slot.copy(cleared = won || earlier?.cleared == true)
        return copy(completed = progress, weeks = (weeks.filterNot { it.week == slot.week } + updated)
            .sortedByDescending { it.week })
    }
}

data class OnlineGame(val receipt: Receipt, val harbor: GuestHarbor) {
    val completed get() = harbor.completed
    fun accepted(next: Receipt) = OnlineGame(next, harbor.accepted(next))
}
