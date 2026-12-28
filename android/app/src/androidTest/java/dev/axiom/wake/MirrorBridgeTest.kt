package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class MirrorBridgeTest {
    @Test fun completeSeriesWithProcessRestores() {
        val store = object : Storage {
            private var raw: String? = null
            override fun read() = raw
            override fun write(value: String) { raw = value }
            override fun clear() { raw = null }
        }
        val game = MatchStore(store, randomSeed = { 0 })
        var state = game.advance()
        val opening = requireNotNull(state.current).board
        for ((n, route) in listOf("NEEN", "NWES", "NNENE", "EENNWE", "NWES", "NENNNSE").withIndex()) {
            assertTrue(state.results.isEmpty())
            val seat = requireNotNull(state.current)
            assertEquals(n / 3 + 1, seat.player)
            assertEquals(n % 3 + 1, seat.round)
            if (n == 3) assertEquals(opening, seat.board)
            for (letter in route) {
                state = game.advance(Direction.entries.single { it.label.first() == letter })
                assertEquals(state, MatchStore(store).advance())
            }
        }
        assertNull(state.current)
        assertEquals(5, state.results.sumOf { it.firstHalves })
        assertEquals(listOf(1, null, 2), state.results.map { it.divergence })
        assertThrows(IllegalArgumentException::class.java) { game.advance(Direction.East) }
        assertEquals(state, game.advance())
    }
}
