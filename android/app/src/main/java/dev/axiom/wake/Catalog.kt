package dev.axiom.wake

/** Save IDs are stable. Display order skips the two local-only activities. */
internal val stops = linkedMapOf(
    1 to "Two lights", 2 to "The other berth", 3 to "The meeting",
    4 to "Breakwater", 5 to "The silent crossing", 6 to "The second passenger",
    9 to "Maintenance bay", 10 to "The courteous ferry", 11 to "The wrong witness",
    12 to "Two clocks", 13 to "Pass through", 14 to "The return fare",
)

internal fun stationLabel(id: Int): String = when (id) {
    in journeyStops -> "LAST TRAIN"
    7 -> "PRACTICE"
    8 -> "STUDIO"
    else -> (stops.keys.indexOf(id) + 1).toString().padStart(2, '0')
}

internal fun nextStation(id: Int): Int? {
    val offset = stops.keys.indexOf(id)
    return if (offset < 0) null else stops.keys.elementAtOrNull(offset + 1)
}

internal fun Board.notice(turn: Int): String? = when (level) {
    in journeyStops -> trainNotice(turn)
    11 -> "Diamond · projected track    /    Ring · active sentinel"
    12 -> if (turn == 0) "One turn late · Queue empty" else {
        val order = frames[turn].queued
        if (frames[turn].outcome == Outcome.Active) "Queued ${order?.symbol} ${order?.label} · Rotates clockwise"
        else "End of crossing · Last order unused"
    }
    14 -> when {
        turn < 2 -> "Clockwise for ${2 - turn} more " + (if (turn == 0) "moves" else "move") + ", then left"
        turn < limit -> "Rule changed · Now counterclockwise"
        else -> "Final move · Counterclockwise"
    }
    else -> null
}
