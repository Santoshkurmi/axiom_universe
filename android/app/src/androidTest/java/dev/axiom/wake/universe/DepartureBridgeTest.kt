package dev.axiom.wake.universe

import dev.axiom.wake.Storage
import org.junit.Assert.*
import org.junit.Test

internal class TempSlot(var raw: String? = null) : Storage {
    override fun read() = raw
    override fun clear() { raw = null }
    override fun write(value: String) { raw = value }
}

class DepartureBridgeTest {
    @Test fun threeDifferentChoicesCrossTheNativeBoundaryAndResumeIndependently() {
        val files = destinations.associateWith { TempSlot() }
        fun store() = DiscoveryStore(files::getValue, seed = { -1 })
        val solutions = mapOf(
            World.Orbit to listOf(Pick.Launch(0,1), Pick.Launch(1,0)),
            World.Delta to listOf(Pick.Shade(listOf(0)),Pick.Shade(listOf(1))),
            World.Freight to listOf(Pick.Dispatch(listOf(1,0)),Pick.Dispatch(listOf(0,1))),
        )
        for (w in destinations) {
            assertNull(store().summary(w))
            val initial = store().apply(w,Command.Open)
            val pair = solutions.getValue(w)
            assertEquals(pair.first(),initial.hint)
            val plan = store().apply(w,Command.Plan(pair.first()))
            assertEquals(plan,store().apply(w,Command.Open))
            val win = store().apply(w,Command.Submit)
            assertEquals(Phase.Won, win.phase)
            val second = store().apply(w,Command.Next)
            assertEquals(pair.last(),second.hint)
            store().apply(w,Command.Plan(pair.first()))
            assertEquals(Phase.Miss,store().apply(w,Command.Submit).phase)
            val retry = store().apply(w,Command.Retry)
            val bytes = files.getValue(w).read()
            val archived = store().apply(w,Command.Review(1))
            assertEquals(win.scene, archived.scene)
            assertTrue(archived.reviewing)
            assertEquals(bytes,files.getValue(w).read())
            assertEquals(retry,store().apply(w,Command.Open))
            store().apply(w,Command.Plan(pair.last()))
            assertEquals(2,store().apply(w,Command.Submit).cleared)
        }
        for (w in destinations) assertEquals(2,store().summary(w)?.cleared)
    }

    @Test fun generatedStagesRetainLegalExampleSolutionsAfterReload() {
        val slots = destinations.associateWith { TempSlot() }
        val store = DiscoveryStore(slots::getValue, seed = { 17 })
        for (world in destinations) {
            var state = store.apply(world, Command.Open)
            repeat(16) {
                assertEquals(state.stage, it + 1)
                val plan = store.apply(world, Command.Plan(state.hint))
                assertTrue(plan.ready)
                assertEquals(Phase.Won, store.apply(world, Command.Submit).phase)
                state = store.apply(world, Command.Next)
                assertTrue(state.archive.size <= 6)
            }
        }
    }
}
