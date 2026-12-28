package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class AtlasTest {
    private fun crossing(id: Int, seed: Long = 0): LocalTurn {
        val save = Save(id, seed, listOf(Direction.East, Direction.North))
        return LocalTurn(save, board(save, Outcome.Rescued), listOf(Fact(Idea.Pier, 1)))
    }

    @Test fun keepAtMostTwoDistinctExamplesPerIdea() {
        val first = crossing(2)
        val atlas = Atlas().observe(first)
        assertEquals(atlas, atlas.observe(crossing(2, 1)))
        assertEquals(atlas, atlas.observe(first.copy(board = board(first.save))))
        val pair = atlas.observe(crossing(4))
        assertEquals(pair, pair.observe(crossing(13)))
        assertEquals(listOf(2, 4), pair.examples.getValue(Idea.Pier).map { it.route.level })
        assertEquals(pair, codec.decodeFromString<Atlas>(codec.encodeToString(pair)))
        assertThrows(IllegalArgumentException::class.java) {
            atlas.observe(first.copy(facts = listOf(Fact(Idea.Pier, 3))))
        }
    }

    @Test fun upgradeReplaysSavedWinsWithoutReplacingAnAttempt() {
        val won = crossing(2)
        val active = Save(1, 19)
        val book = Logbook(attempts = mapOf(1 to active), best = mapOf(2 to won.save))
        val memory = MemoryStorage(codec.encodeToString(book))
        var reads = 0
        val play = LocalPlay(memory, Rules { save, _ ->
            if (save == active) LocalTurn(active, board(active)) else { reads++; won }
        })
        val restored = play.resume()
        assertEquals(active, restored.book.attempts[1])
        assertEquals(1, restored.book.atlas!!.examples.size)
        assertEquals(restored, play.resume())
        assertEquals(1, reads)
        assertEquals(4, restored.book.recommendation()?.level)
        play.suggestions(restored, false)
        assertNull(play.resume().book.recommendation())
    }

    @Test fun suggestionsRespectAvailableStations() {
        assertNull(Logbook().recommendation())
        val all = Logbook(best = stops.keys.associateWith { Save(it, 0) })
        assertNull(all.recommendation())
        for ((a,b) in listOf(5 to 9, 3 to 10, 12 to 14)) {
            assertEquals(b, Logbook(best = mapOf(a to Save(a, 1))).recommendation()?.level)
        }
    }
}
