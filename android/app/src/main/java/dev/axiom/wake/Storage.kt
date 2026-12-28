package dev.axiom.wake

import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException

interface Storage {
    fun read(): String?
    fun write(value: String)
    fun clear()
}

/** Call from a single serialized IO worker. A process death must leave a complete record. */
class DeviceFile(file: File) : Storage {
    private val atomic = AtomicFile(file)
    override fun read(): String? = try {
        atomic.openRead().bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (e: FileNotFoundException) {
        if (atomic.baseFile.exists()) throw e
        null
    }

    override fun write(value: String) {
        val output = atomic.startWrite()
        try {
            output.write(value.toByteArray(Charsets.UTF_8))
            atomic.finishWrite(output)
        } catch (e: Exception) {
            atomic.failWrite(output)
            throw e
        }
    }

    override fun clear() = atomic.delete()
}
