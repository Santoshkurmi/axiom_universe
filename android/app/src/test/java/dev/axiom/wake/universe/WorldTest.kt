package dev.axiom.wake.universe

import dev.axiom.wake.Logbook
import dev.axiom.wake.Save
import dev.axiom.wake.Storage
import dev.axiom.wake.codec
import org.junit.Assert.*
import org.junit.Test

class WorldTest {
    private fun readOnly(raw: String?) = object : Storage {
        override fun read() = raw
        override fun clear() = error("Map cannot erase a save")
        override fun write(value: String) = error("Map cannot rewrite a save")
    }

    @Test fun legacyLabelsAreReadOnlyAndOptional() {
        assertNull(harborTitle(readOnly(null)))
        assertNull(harborTitle(readOnly("invalid")))
        assertNull(harborTitle(readOnly("""{"selected":43}""")))
        assertEquals("Two lights", harborTitle(readOnly("""{"selected":1}""")))
        assertEquals("Ticket hall", harborTitle(readOnly("""{"selected":16}""")))
        val saved = Logbook(selected = 4, attempts = mapOf(4 to Save(4, 7)))
        assertEquals("Breakwater", harborTitle(readOnly(codec.encodeToString(saved))))
    }

    @Test fun threeNewStorageSlotsStaySeparate() {
        val files = destinations.map { it.filename }
        assertEquals(3, files.toSet().size)
        assertTrue(files.none { it in setOf("logbook.json", "guest.json", "friendly.json") })
        assertThrows(IllegalArgumentException::class.java) { World.Wake.filename }
    }
}
