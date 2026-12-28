package dev.axiom.wake.universe

import dev.axiom.wake.Logbook
import dev.axiom.wake.Storage
import dev.axiom.wake.codec
import dev.axiom.wake.stopName

/** Stable references. Never use the enum ordinal for saves or Wake service requests. */
internal enum class World(
    val ref: String,
    val title: String,
    val game: String,
    val invitation: String,
) {
    Orbit("orbit.catch-dawn", "Orbital Salvage", "Catch the Dawn", "Launch ahead of a drifting capsule"),
    Delta("delta.living-bridge", "Glassback Delta", "Living Bridge", "Move shade to build a living bridge"),
    Freight("freight.empty-platform", "Night Freight", "The Empty Platform", "Schedule trains on one shared track"),
    Wake("wake", "Wake", "My harbor", "Steer the boat and ring together"),
    ;

    val filename: String get() {
        require(this != Wake)
        return "discovery-$ref-v1.json"
    }
}

internal val destinations = listOf(World.Orbit, World.Delta, World.Freight)

internal data class WorldSummary(val cleared: Int, val resumed: Boolean = false)

internal data class DepartureMap(
    val harbor: String? = null,
    val worlds: Map<World, WorldSummary> = emptyMap(),
)

/** The home screen cannot initialize, upgrade, or erase an existing harbor. */
internal fun harborTitle(storage: Storage): String? = try {
    storage.read()?.let { raw ->
        val book = codec.decodeFromString<Logbook>(raw)
        book.selected.takeIf { it in 1..19 }?.stopName()
    }
} catch (_: Exception) {
    // Wake retains its own recovery flow. Other worlds can still open.
    null
}
