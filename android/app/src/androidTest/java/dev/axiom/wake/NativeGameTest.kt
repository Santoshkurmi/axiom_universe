package dev.axiom.wake

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class NativeGameTest {
    @Test fun nativeRoundTripOnDevice() {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val file = DeviceFile(File.createTempFile("wake", ".json", dir))
        file.clear()
        try {
            val play = LocalPlay(file)
            var game = play.resume()
            for (d in listOf(Direction.North, Direction.East, Direction.East, Direction.North)) {
                game = play.play(game.book, d)
                assertEquals(game, LocalPlay(file).resume())
            }
            assertEquals(Outcome.Rescued, game.board.current.outcome)
            assertEquals(8, game.board.current.skiff)
            assertEquals(12, game.board.current.sentinel)
            assertEquals(2, play.branch(game.book, 2).board.turn)
        } finally {
            file.clear()
        }
    }

    @Test fun includesBothLawsAndRejectsOutOfBounds() {
        val left = Save(5, 1)
        val right = Save(5, 0)
        assertEquals(RustRules.resolve(left, null).board, RustRules.resolve(right, null).board)
        assertEquals(1, RustRules.resolve(left, Direction.North).board.current.sentinel)
        assertEquals(3, RustRules.resolve(right, Direction.North).board.current.sentinel)
        assertThrows(IllegalArgumentException::class.java) { RustRules.resolve(right, Direction.South) }
    }

    @Test fun practiceReplayIsStableOnDevice() {
        val record = Save(7, 4294967295L)
        val initial = RustRules.resolve(record, null)
        val moved = RustRules.resolve(record, initial.board.legal.first())
        assertEquals(moved, RustRules.resolve(moved.save, null))
        assertEquals(initial.board.wall, moved.board.wall)
        assertEquals(initial.board.berth, moved.board.berth)
    }

    @Test fun echoLocksPlacementAtLaunchAndKeepsPassengerSeparate() {
        val store = object : Storage {
            private var saved: String? = null
            override fun read() = saved
            override fun write(value: String) { saved = value }
            override fun clear() { saved = null }
        }
        val play = LocalPlay(store)
        val echo = play.open(Logbook(), 8)
        assertEquals(6, echo.board.recording?.size)
        assertFalse(echo.board.canPlace(16))
        assertThrows(IllegalArgumentException::class.java) { play.place(echo, 10) }
        var game = play.place(echo, 7)
        assertEquals(7, game.board.wall)
        assertEquals(game, play.resume())
        for (order in listOf(Direction.East, Direction.North, Direction.East, Direction.South,
                Direction.East, Direction.East)) {
            game = play.play(game.book, order)
            assertThrows(IllegalArgumentException::class.java) { play.place(game, null) }
        }
        assertTrue(game.board.current.pickedUp)
        assertEquals(Outcome.Rescued, game.board.current.outcome)
        assertEquals(7, game.book.echo?.pontoon)
        assertFalse(game.book.passengerSaved)
        assertTrue(game.book.best.isEmpty())
        val fork = play.branch(game.book, 0)
        assertNull(play.place(fork, null).board.wall)
    }

    @Test fun repeatedNativeLoadsPreserveSecondLineFrames() {
        for ((level, route) in mapOf(9 to "EWWE", 10 to "ENEN", 11 to "WWNN", 12 to "NEEN", 13 to "NNWE", 14 to "NEEN")) {
            var game = RustRules.resolve(Save(level, 0), null)
            for (symbol in route) {
                val order = Direction.entries.single { it.label.first() == symbol }
                game = RustRules.resolve(game.save, order)
                assertEquals(game, RustRules.resolve(game.save, null))
            }
            assertEquals(Outcome.Rescued, game.board.current.outcome)
        }
    }
}
