package dev.axiom.wake

import org.junit.Assert.*
import org.junit.Test

class SecondLineTest {
    @Test fun orderingNeverRoutesIntoPractice() {
        assertEquals(12, stops.size)
        assertEquals(9, nextStation(6))
        assertEquals("07", stationLabel(9))
        assertEquals("12", stationLabel(14))
        for (id in listOf(7, 8, 14)) assertNull(nextStation(id))
        assertEquals("The return fare", Logbook(best = mapOf(14 to Save(14, 1))).savedRoutes().single().first)
    }

    @Test fun queueIsVisibleButIdleIsNotABlock() {
        val b = board(Save(12, 0, listOf(Direction.North)))
        val frame = b.current.copy(response = null, queued = Direction.North)
        val view = b.copy(frames = listOf(b.frames.first(), frame)).validate()
        assertTrue(view.event(1).contains("waiting"))
        assertTrue(view.notice(1)!!.contains("North"))
        assertFalse(view.describe(view.frames.first()).contains("queued"))
        assertThrows(IllegalArgumentException::class.java) { b.validate() }
    }

    @Test fun projectedMarkerAndSwitchUseOnlyTheReviewedFrame() {
        val b = board(Save(11,0))
        val f = b.current.copy(projection = b.pad)
        val view = b.copy(frames = listOf(f)).validate()
        assertTrue(view.contents(b.pad, f).contains("projected diamond"))
        assertTrue(view.describe(f).contains("diamond"))
        assertThrows(IllegalArgumentException::class.java) { b.validate() }
        val fare = board(Save(14,0, listOf(Direction.North, Direction.East)))
        assertTrue(fare.notice(1)!!.contains("Clockwise"))
        assertTrue(fare.notice(2)!!.contains("counterclockwise"))
    }

    @Test fun twoBlockedExitsNeverAnnounceTheSecretDirection() {
        val b = board(Save(9, 0, listOf(Direction.North)))
        val stop = b.current.copy(response = null, blocked = true)
        val visible = b.copy(frames = listOf(b.frames.first(), stop)).validate()
        assertTrue(visible.event(1).contains("Both sides"))
        assertFalse(visible.event(1).contains("west"))
        assertFalse(visible.event(1).contains("east"))
        assertThrows(IllegalArgumentException::class.java) { visible.copy(level = 1).validate() }
    }
}
