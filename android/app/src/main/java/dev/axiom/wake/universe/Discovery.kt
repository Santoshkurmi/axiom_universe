package dev.axiom.wake.universe

import dev.axiom.wake.Storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import uniffi.axiom_android.discoveryTurn
import kotlin.random.Random

internal val discoveryCodec = Json {
    classDiscriminator = "kind"
    encodeDefaults = true
}

@Serializable
internal sealed interface Pick {
    @Serializable @SerialName("orbit")
    data class Launch(val rail: Int?, @SerialName("wait") val delay: Int) : Pick

    @Serializable @SerialName("delta")
    data class Shade(val starts: List<Int?>) : Pick

    @Serializable @SerialName("freight")
    data class Dispatch(val order: List<Int>) : Pick
}

@Serializable
internal sealed interface Command {
    @Serializable @SerialName("open") data object Open : Command
    @Serializable @SerialName("plan") data class Plan(val pick: Pick) : Command
    @Serializable @SerialName("clear") data object Clear : Command
    @Serializable @SerialName("submit") data object Submit : Command
    @Serializable @SerialName("retry") data object Retry : Command
    @Serializable @SerialName("next") data object Next : Command
    @Serializable @SerialName("review") data class Review(val stage: Int) : Command
}

@Serializable
internal enum class Phase {
    @SerialName("planning") Planning,
    @SerialName("miss") Miss,
    @SerialName("won") Won,
}

@Serializable internal data class Rail(val port: Int, val travel: Int)
@Serializable internal data class Train(val ready: Int, val duration: Int, val due: Int)
@Serializable internal data class Slot(val train: Int, val start: Int, val end: Int)

@Serializable
internal sealed interface Scene {
    fun validate(pick: Pick, hint: Pick)
    val frames: Int

    @Serializable @SerialName("orbit")
    data class Orbit(
        val ports: Int,
        val path: List<Int>,
        val rails: List<Rail>,
        @SerialName("max_wait") val maxWait: Int,
        @SerialName("reverse_after") val reverseAfter: Int?,
        @SerialName("boost_at") val boostAt: Int?,
        val arrival: Int?,
    ) : Scene {
        override val frames get() = arrival ?: 0
        override fun validate(pick: Pick, hint: Pick) {
            require(pick is Pick.Launch && hint is Pick.Launch)
            require(ports in 8..12 && rails.size in 2..3 && maxWait in 2..4)
            require(rails.all { it.port in 0 until ports && it.travel in 1..4 })
            require(path.size == maxWait + 5 && path.all { it in 0 until ports })
            require(pick.delay in 0..maxWait && hint.delay in 0..maxWait && hint.rail != null && hint.rail in rails.indices)
            require(pick.rail == null || pick.rail in rails.indices)
            require(arrival == pick.rail?.let { rails[it].travel + pick.delay })
            require(reverseAfter == null || reverseAfter in 1 until path.lastIndex)
            require(boostAt == null || boostAt in 1..path.lastIndex)
        }
    }

    @Serializable @SerialName("delta")
    data class Delta(
        val trees: List<Int>, val widths: List<Int>, val need: List<Int>,
        val shade: List<Int>, val raised: List<Boolean>,
    ) : Scene {
        val gaps get() = need.size
        override val frames get() = raised.indexOfFirst { !it }.let { if (it < 0) gaps + 1 else it + 1 }
        override fun validate(pick: Pick, hint: Pick) {
            require(pick is Pick.Shade && hint is Pick.Shade)
            require(gaps in 3..7 && need.all { it in 1..2 } && widths.size in 1..2)
            require(trees.all { it in need.indices } && widths.all { it in 2..3 })
            require(shade.size == gaps && raised.size == gaps)
            for (p in listOf(pick, hint)) {
                require(p.starts.size == widths.size)
                p.starts.forEachIndexed { i, value -> require(value == null || value in 0..gaps - widths[i]) }
            }
            require(hint.starts.none { it == null })
        }
    }

    @Serializable @SerialName("freight")
    data class Freight(val trains: List<Train>, val closure: Int?, val slots: List<Slot>) : Scene {
        override val frames get() = slots.lastOrNull()?.end ?: 0
        override fun validate(pick: Pick, hint: Pick) {
            require(pick is Pick.Dispatch && hint is Pick.Dispatch)
            require(trains.size in 2..4 && trains.all { it.ready in 0..4 && it.duration in 1..3 && it.due in 1..20 })
            require(closure == null || closure in 1..6)
            require(hint.order.sorted() == trains.indices.toList())
            require(slots.map { it.train } == pick.order && pick.order.distinct() == pick.order)
            require(slots.all { it.train in trains.indices && it.start in 0 until it.end && it.end <= 20 })
        }
    }
}

@Serializable
internal data class Challenge(
    val game: String, val edition: Int, val stage: Int, val cleared: Int, val misses: Long,
    val phase: Phase, val ready: Boolean, val reviewing: Boolean,
    val pick: Pick, val hint: Pick, val scene: Scene, val archive: List<Int>,
) {
    val world get() = destinations.single { it.ref == game }
    fun validate(expected: World) = apply {
        require(game == expected.ref && edition == 1 && stage in 1..1_000_000_000 && misses >= 0)
        require(archive.size <= 6 && archive.all { it in 1..cleared })
        require(if (reviewing) phase == Phase.Won && stage in archive
            else cleared == if (phase == Phase.Won) stage else stage - 1)
        require(ready || phase == Phase.Planning)
        require(when (expected) {
            World.Orbit -> scene is Scene.Orbit
            World.Delta -> scene is Scene.Delta
            World.Freight -> scene is Scene.Freight
            World.Wake -> false
        })
        scene.validate(pick, hint)
    }
    val summary get() = WorldSummary(cleared, phase != Phase.Won)
}

@Serializable
internal data class DiscoveryReply(val save: String? = null, val view: Challenge? = null, val error: String? = null)

internal fun interface DiscoveryEngine {
    fun call(world: World, saved: String?, seed: Int, command: Command): DiscoveryReply
}

internal object NativeDiscovery : DiscoveryEngine {
    override fun call(world: World, saved: String?, seed: Int, command: Command): DiscoveryReply {
        val raw = discoveryTurn(world.ref, saved, seed, discoveryCodec.encodeToString<Command>(command))
        return discoveryCodec.decodeFromString<DiscoveryReply>(raw)
    }
}

/** Each game has one atomic, private file. A read or a replay never repairs or overwrites a save. */
internal class DiscoveryStore(
    private val file: (World) -> Storage,
    private val engine: DiscoveryEngine = NativeDiscovery,
    private val seed: () -> Int = { Random.nextInt() },
) {
    fun summary(world: World): WorldSummary? {
        val raw = file(world).read() ?: return null
        return requireNotNull(engine.call(world, raw, 0, Command.Open).view).validate(world).summary
    }

    fun apply(world: World, command: Command): Challenge {
        require(world in destinations)
        val slot = file(world)
        val before = slot.read()
        require(before != null || command == Command.Open)
        val reply = engine.call(world, before, if (before == null) seed() else 0, command)
        require(reply.error == null) { reply.error.orEmpty() }
        val snapshot = requireNotNull(reply.view).validate(world)
        val after = requireNotNull(reply.save)
        require(after.length in 1..8192)
        require(snapshot.reviewing == (command is Command.Review))
        if (before == null || (command !is Command.Review && command != Command.Open && before != after)) {
            slot.write(after)
        }
        return snapshot
    }

    fun reset(world: World): Challenge {
        require(world in destinations)
        val reply = engine.call(world, null, seed(), Command.Open)
        val initial = requireNotNull(reply.view).validate(world)
        require(reply.error == null && initial.cleared == 0 && initial.stage == 1)
        file(world).write(requireNotNull(reply.save))
        return initial
    }
}
