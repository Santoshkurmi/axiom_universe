package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class PresentationTest {
    @Test fun swipeThresholdAndDiagonals() {
        assertNull(swipe(1f, 2f, 8f))
        assertNull(swipe(20f, -21f, 8f))
        assertEquals(Direction.North, swipe(2f, -18f, 8f))
        assertEquals(Direction.South, swipe(-2f, 18f, 8f))
        assertEquals(Direction.West, swipe(-18f, 2f, 8f))
        assertEquals(Direction.East, swipe(18f, 2f, 8f))
    }

    @Test fun noSteeringDuringReviewOrCommit() {
        val live = board(Save(1, 0, listOf(Direction.North))).copy(legal = listOf(Direction.North))
        val state = PlayState(game = LocalGame(Logbook(), live))
        val chosen = state.select(Direction.North)
        assertEquals(Direction.North, chosen.selection)
        assertEquals(state, chosen.select(null))
        assertEquals(state, state.select(Direction.South))
        assertEquals(chosen, chosen.inspect(2))
        val review = chosen.inspect(0)
        assertNull(review.selection)
        assertEquals(review, review.select(Direction.North))
        assertTrue(review.inspect(null).canChoose)
        assertFalse(chosen.copy(busy = true).canChoose)
        assertFalse(PlayState().canChoose)
    }

    @Test fun chartAndDescriptionsUseTheReviewedTurn() {
        val b = board(Save(1, 0, listOf(Direction.North)))
        assertEquals("A1", 0.cell())
        assertEquals("E5", 24.cell())
        assertEquals("skiff", b.contents(0, b.frames.first()))
        assertEquals("water", b.contents(0, b.current))
        assertTrue(b.describe(b.current).contains("Skiff B1"))
        assertTrue(b.event(1).contains("north"))
        assertFalse(b.event(0).contains("north"))
        assertEquals("wall", b.contents(5, b.current))
        assertEquals("pad", b.contents(12, b.current))
    }
}
