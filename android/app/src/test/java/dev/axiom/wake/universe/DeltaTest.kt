package dev.axiom.wake.universe

import org.junit.Assert.*
import org.junit.Test

class DeltaTest {
    private val delta = Scene.Delta(listOf(2),listOf(2),listOf(1,1,1),listOf(0,1,2),listOf(false,true,true))

    @Test fun draggingSnapsToValidPairsAndReportsSunlight() {
        assertEquals(0,delta.startFor(-1f,0))
        assertEquals(1,delta.startFor(2f,0))
        assertEquals("A + B",shadeLabel(0,2))
        assertEquals("B–D",shadeLabel(1,3))
        assertTrue(delta.explain(0).contains("sunlight"))
        assertTrue(delta.explain(2).contains("tree and canopy"))
        assertTrue(delta.shadeBrief().contains("C"))
        assertThrows(IllegalArgumentException::class.java) {
            delta.validate(Pick.Shade(listOf(2)),Pick.Shade(listOf(0)))
        }
    }

    @Test fun theWalkerNeverFallsThroughAGap() {
        assertEquals(delta.walker(0f),delta.walker(1f),0f)
        val partial = delta.copy(raised = listOf(true,false,true))
        assertEquals(2,partial.frames)
        assertEquals(partial.walker(1f),partial.walker(2f),0f)
        val full = delta.copy(raised = listOf(true,true,true))
        assertEquals(4,full.frames)
        assertTrue(full.walker(4f) > .9f)
        assertEquals(.5f,full.walker(2f),.001f)
    }

    @Test fun overlappingCanopiesCanBeRequired() {
        val deep = delta.copy(widths = listOf(2,2), need = listOf(1,2,1),
            trees = emptyList(), shade = listOf(1,1,0), raised = listOf(true,false,false))
        assertTrue(deep.shadeBrief().contains("two layers"))
        assertTrue(deep.explain(1).contains("one more layer"))
        deep.validate(Pick.Shade(listOf(0,null)),Pick.Shade(listOf(0,1)))
    }
}
