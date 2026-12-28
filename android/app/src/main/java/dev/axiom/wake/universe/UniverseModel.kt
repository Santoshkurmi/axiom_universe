package dev.axiom.wake.universe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.axiom.wake.DeviceFile
import dev.axiom.wake.Storage
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class Flight(
    val home: DepartureMap = DepartureMap(),
    val destination: World? = null,
    val game: Challenge? = null,
    val busy: Boolean = false,
    val error: Boolean = false,
    val animate: Boolean = false,
) {
    fun accepts(displayed: Challenge, command: Command): Boolean {
        if (displayed !== game || destination != displayed.world || busy || error) return false
        if (displayed.reviewing) return command == Command.Open || command is Command.Review
        return when (command) {
            is Command.Plan, Command.Clear -> displayed.phase == Phase.Planning
            Command.Submit -> displayed.phase == Phase.Planning && displayed.ready
            Command.Retry -> displayed.phase == Phase.Miss
            Command.Next -> displayed.phase == Phase.Won
            is Command.Review -> command.stage in displayed.archive
            Command.Open -> true
        }
    }
}

internal class UniverseModel internal constructor(
    app: Application, private val store: DiscoveryStore, private val harbor: Storage,
) : AndroidViewModel(app) {
    constructor(app: Application) : this(
        app, DiscoveryStore(file = { DeviceFile(File(app.noBackupFilesDir, it.filename)) }),
        DeviceFile(File(app.noBackupFilesDir, "logbook.json")),
    )

    private val current = MutableStateFlow(Flight(busy = true))
    val state = current.asStateFlow()

    init {
        viewModelScope.launch {
            val map = withContext(Dispatchers.IO) {
                val history = buildMap {
                    for (world in destinations) {
                        try {
                            store.summary(world)?.let { put(world, it) }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            // Only the affected card will need recovery when opened.
                        } catch (_: LinkageError) {
                            // The map still works and can explain the missing library.
                        }
                    }
                }
                DepartureMap(harborTitle(harbor), history)
            }
            current.value = Flight(home = map)
        }
    }

    fun enter(world: World) {
        val before = current.value
        if (before.busy || before.destination != null) return
        if (world == World.Wake) current.value = Flight(home = before.home, destination = world)
        else perform(world, Command.Open)
    }

    fun home(wakeTitle: String? = null) {
        val before = current.value
        if (before.busy) return
        current.value = Flight(home = before.home.copy(harbor = wakeTitle ?: before.home.harbor))
    }

    fun send(displayed: Challenge, command: Command) {
        if (current.value.accepts(displayed, command)) perform(displayed.world, command)
    }

    fun recover(reset: Boolean) {
        val state = current.value
        val world = state.destination ?: return
        if (state.error && !state.busy && world != World.Wake) perform(world, Command.Open, reset)
    }

    private fun perform(world: World, command: Command, reset: Boolean = false) {
        val previous = current.value
        current.value = previous.copy(destination = world, busy = true, error = false, animate = false)
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    if (reset) store.reset(world) else store.apply(world, command)
                }
                val home = if (result.reviewing) previous.home else
                    previous.home.copy(worlds = previous.home.worlds + (world to result.summary))
                current.value = Flight(home, world, result, animate = command == Command.Submit)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.value = Flight(home = previous.home, destination = world, error = true)
            } catch (_: LinkageError) {
                current.value = Flight(home = previous.home, destination = world, error = true)
            }
        }
    }
}
