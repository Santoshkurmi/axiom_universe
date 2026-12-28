package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class FirstCrossingTest {
    private val start = inlet()
    private val north = Frame(11, 1, false, Outcome.Active, Direction.North, Direction.East, false)
    private val east = Frame(17, 0, false, Outcome.Active, Direction.East, Direction.South, true)
    private val first = PlayState(game = LocalGame(Logbook(), start, listOf(north, east)))

    @Test fun selectionMatchesTheScreenshotAndIsReversible() {
        val opening = requireNotNull(first.lesson(true))
        assertEquals(Direction.North, opening.suggested)
        assertEquals(north, opening.preview)
        val selected = first.select(Direction.North)
        val preview = requireNotNull(selected.lesson(true))
        assertEquals("Tap Confirm north", preview.title)
        assertTrue(preview.detail.contains("up") && preview.detail.contains("right"))
        assertEquals(0, selected.board!!.turn)
        assertEquals(opening, selected.select(null).lesson(true))
    }

    @Test fun previewingEastExplainsTheWallButNeverSpendsAMove() {
        val hint = requireNotNull(first.select(Direction.East).lesson(true))
        assertEquals(east, hint.preview)
        assertTrue(hint.detail.contains("wall"))
        assertEquals(Direction.North, hint.suggested)
        assertEquals(0, first.board!!.turn)
    }

    @Test fun aResumedGuideUsesTheActualHistoryAndCanUndoOnlyTheDetour() {
        val second = Frame(12, 6, false, Outcome.Active, Direction.East, Direction.South, false)
        val wrong = Frame(7, 7, false, Outcome.Collision, Direction.North, Direction.East, false)
        val b = start.copy(frames = start.frames + listOf(north, second, wrong), legal = emptyList())
        val restored = PlayState(game = LocalGame(Logbook(), b))
        assertEquals(2, b.guidedTurns())
        val guide = requireNotNull(restored.lesson(true))
        assertNull(guide.suggested)
        assertEquals(1, guide.undo)
        assertTrue(guide.detail.contains("apart"))
    }

    @Test fun noGuideOutsideFirstLocalRescue() {
        assertNull(first.lesson(false))
        assertNull(first.copy(online = true).lesson(true, true))
        assertNull(first.copy(review = 0).lesson(true))
        assertNull(first.copy(preview = LocalTurn(Save(1,0), start)).lesson(true))
        for (level in 2..19) {
            val state = PlayState(game = LocalGame(Logbook(), start.copy(level = level)))
            assertNull(state.lesson(true, true))
        }
        val completed = first.copy(game = LocalGame(Logbook(best = mapOf(1 to Save(1,0))), start))
        assertNull(completed.lesson(true))
        assertNotNull(completed.lesson(true, requested = true))
    }
}
