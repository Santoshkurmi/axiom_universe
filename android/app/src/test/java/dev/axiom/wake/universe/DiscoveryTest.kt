package dev.axiom.wake.universe

import dev.axiom.wake.MemoryStorage
import org.junit.Assert.*
import org.junit.Test

class DiscoveryTest {
    private val pick = Pick.Launch(0, 1)
    private val board = Scene.Orbit(8, listOf(1,2,3,4,5,6,7), listOf(Rail(4,2), Rail(7,2)), 2, null, null, 3)
    private val stage = Challenge(World.Orbit.ref, 1, 1, 0, 0, Phase.Planning, true, false, pick, pick, board, emptyList())

    @Test fun onlyCurrentDisplayedSceneCanBeCommitted() {
        val flight = Flight(destination = World.Orbit, game = stage)
        assertTrue(flight.accepts(stage, Command.Submit))
        assertFalse(flight.accepts(stage.copy(), Command.Submit))
        assertFalse(flight.accepts(stage, Command.Next))
        assertFalse(flight.accepts(stage, Command.Review(2)))
        assertFalse(flight.copy(busy = true).accepts(stage, Command.Submit))
        val review = stage.copy(reviewing = true)
        assertFalse(flight.copy(game = review).accepts(review, Command.Submit))
        assertTrue(flight.copy(game = review).accepts(review, Command.Open))
    }

    @Test fun corruptOrWrongWorldCannotOverwriteAnExistingSlot() {
        val file = MemoryStorage("older save")
        val client = DiscoveryStore({ file }, DiscoveryEngine { _, _, _, _ -> DiscoveryReply("new", stage) })
        assertThrows(IllegalArgumentException::class.java) { client.apply(World.Delta, Command.Open) }
        assertThrows(IllegalArgumentException::class.java) { stage.copy(edition = 2).validate(World.Orbit) }
        assertThrows(IllegalArgumentException::class.java) {
            stage.copy(scene = board.copy(path = listOf(1))).validate(World.Orbit)
        }
        assertEquals("older save", file.read())
        file.fail = true
        assertThrows(IllegalStateException::class.java) { client.apply(World.Orbit, Command.Plan(pick)) }
        assertEquals("older save", file.read())
    }

    @Test fun lookingAtTheMapOrAReplayCannotCreateOrOverwriteASave() {
        val file = MemoryStorage()
        val client = DiscoveryStore({ file }, DiscoveryEngine { _, _, _, command ->
            if (command is Command.Review) DiscoveryReply("discard",stage.copy(
                phase = Phase.Won, cleared = 1, reviewing = true, archive = listOf(1)))
            else DiscoveryReply("live", stage)
        })
        assertNull(client.summary(World.Orbit))
        assertNull(file.read())
        client.apply(World.Orbit,Command.Open)
        file.fail = true
        client.apply(World.Orbit,Command.Review(1))
        assertEquals("live",file.read())
    }

    @Test fun serializedActionsUseTheNativeContract() {
        assertEquals("""{"kind":"open"}""",discoveryCodec.encodeToString<Command>(Command.Open))
        assertEquals("""{"kind":"plan","pick":{"kind":"orbit","rail":0,"wait":1}}""",
            discoveryCodec.encodeToString<Command>(Command.Plan(pick)))
        assertEquals(stage,discoveryCodec.decodeFromString<Challenge>(discoveryCodec.encodeToString(stage)))
    }
}
