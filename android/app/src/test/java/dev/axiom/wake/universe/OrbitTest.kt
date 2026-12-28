package dev.axiom.wake.universe

import org.junit.Assert.*
import org.junit.Test

class OrbitTest {
    private val normal = Scene.Orbit(8, listOf(1,2,3,4,5,6,7), listOf(Rail(4,2),Rail(7,2)),2,null,null,null)

    @Test fun crossingsUseTheShortArcInEitherDirection() {
        assertEquals(7.5f, normal.copy(path = listOf(7,0)).position(.5f), .001f)
        assertEquals(-.5f, normal.copy(path = listOf(0,7)).position(.5f), .001f)
        assertEquals(0f, normal.point(0f).x, .001f)
        assertTrue(normal.point(2f).x > 0f)
        assertTrue(normal.point(4f).y > 0f)
        assertTrue(normal.point(6f).x < 0f)
    }

    @Test fun previewsAndRulesExplainBeforeLaunch() {
        val choice = Pick.Launch(0,1)
        assertTrue(normal.firstFlight(Pick.Launch(null,0)).contains("Port 4"))
        assertTrue(normal.firstFlight(Pick.Launch(0,0)).contains("+1"))
        assertTrue(normal.firstFlight(choice).contains("beat 3"))
        assertTrue(normal.travelNotes().contains("Clockwise"))
        val notes = normal.copy(reverseAfter=2, boostAt=4).travelNotes()
        assertTrue(notes.contains("beat 2") && notes.contains("beat 4"))
        assertTrue(normal.arrivalNote(Pick.Launch(null,0)).contains("Choose"))
        assertTrue(normal.copy(arrival=3).arrivalNote(choice).contains("Capsule at 4"))
        assertThrows(IllegalArgumentException::class.java) { normal.validate(choice,choice) }
    }
}
