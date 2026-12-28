package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

internal fun inlet() = Board(
    1, 1, "Two lights", 6, 8, 12, 5, null,
    listOf(Frame(16, 0, false, Outcome.Active, null, null, false)),
    Direction.entries,
)

class LearningTest {
    @Test fun identifyEveryLandmarkWithoutKnowingCoordinates() {
        val b = inlet()
        for ((pos, words) in mapOf(
            16 to "your boat", 0 to "orange circle", 8 to "boat’s destination",
            12 to "ring’s destination", 5 to "wall", 24 to "Open water",
        )) assertTrue(b.explainCell(pos, b.current).contains(words))
        assertEquals("6 moves left", b.movesLeft(0))
        assertEquals("1 move left", b.movesLeft(5))
        assertTrue(b.goal().contains("at once"))
    }

    @Test fun explainWrongTargetsAndSimultaneousGoals() {
        val b = inlet()
        assertTrue(b.explainCell(12, b.current.copy(skiff = 12)).contains("only the ring"))
        assertTrue(b.explainCell(8, b.current.copy(sentinel = 8)).contains("belongs to the boat"))
        assertTrue(b.outcomeReason(b.current.copy(outcome = Outcome.Exhausted, skiff = 8)).contains("ring missed"))
        assertTrue(b.outcomeReason(b.current.copy(outcome = Outcome.Exhausted, sentinel = 12)).contains("boat missed"))
        assertTrue(b.outcomeReason(b.current.copy(outcome = Outcome.Collision)).contains("apart"))
    }

    @Test fun hiddenAndDelayedRulesHaveTheirOwnExplanation() {
        val b = inlet()
        assertTrue(b.steeringRule().contains("clockwise"))
        for (id in listOf(5,9)) {
            assertTrue(b.copy(level = id).steeringRule().contains("either left or right"))
            assertFalse(b.copy(level = id).steeringRule().contains("clockwise"))
        }
        assertTrue(b.copy(level = 12).steeringRule().contains("previous"))
        assertTrue(b.copy(level = 14).steeringRule().contains("counterclockwise"))
    }

    @Test fun avoidConfusingAnEdgeAndAWall() {
        val b = inlet()
        val held = b.current.copy(direction = Direction.East, response = Direction.South, blocked = true)
        assertTrue(b.copy(frames = listOf(b.current, held)).event(1).contains("hit the wall"))
        assertTrue(b.copy(frames = listOf(b.current, held.copy(response = Direction.West))).event(1).contains("edge"))
    }
}
