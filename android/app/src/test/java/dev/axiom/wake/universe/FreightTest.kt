package dev.axiom.wake.universe

import org.junit.Assert.*
import org.junit.Test

class FreightTest {
    private val service = Scene.Freight(listOf(Train(0,3,5),Train(1,1,2)),null,
        listOf(Slot(1,1,2),Slot(0,2,5)))

    @Test fun firstTicketAlsoSelectsTheLast() {
        val base = Pick.Dispatch(emptyList())
        val express = base.choose(1,2)
        assertEquals(listOf(1,0),express.order)
        assertEquals(listOf(0,1),express.choose(0,2).order)
        assertThrows(IllegalArgumentException::class.java) { base.choose(4,4) }
    }

    @Test fun editingAnOrderNeverDuplicatesTrains() {
        val planned = Pick.Dispatch(emptyList()).choose(1,4).choose(2,4).choose(3,4)
        assertEquals(listOf(1,2,3,0),planned.order)
        val changed = planned.choose(2,4).choose(0,4).choose(2,4)
        assertEquals(listOf(1,0,2,3),changed.order)
        assertEquals(listOf(1,2),planned.choose(0,4).order)
    }

    @Test fun exactHandoffAndDeadlinesUseHalfOpenIntervals() {
        assertNull(service.trainAt(.8f))
        assertEquals(1,service.trainAt(1f)?.train)
        assertEquals(0,service.trainAt(2f)?.train)
        assertNull(service.trainAt(5f))
        assertFalse(service.timetable().contains("late"))
        val late = service.copy(slots = listOf(Slot(0,0,3),Slot(1,3,4)))
        assertTrue(late.explainOrder().contains("Express"))
        assertTrue(late.timetable().contains("late"))
    }
}
