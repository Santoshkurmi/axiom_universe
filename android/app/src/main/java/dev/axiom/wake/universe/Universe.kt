package dev.axiom.wake.universe

import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.axiom.wake.Confirm
import dev.axiom.wake.Wake

@Composable
internal fun Universe(prefs: SharedPreferences, model: UniverseModel = viewModel(), harborModel: dev.axiom.wake.WakeModel? = null) {
    val flight by model.state.collectAsStateWithLifecycle()
    var list by rememberSaveable { mutableStateOf(prefs.getBoolean("listHome", false)) }
    var resume by rememberSaveable { mutableStateOf(prefs.getBoolean("resumeWorld", false)) }
    var reduced by rememberSaveable { mutableStateOf(prefs.getBoolean("reduceMotion", false)) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var started by rememberSaveable { mutableStateOf(false) }
    val motion: (Boolean) -> Unit = {
        reduced = it
        prefs.edit().putBoolean("reduceMotion", it).apply()
    }
    val toggleList: (Boolean) -> Unit = {
        list = it
        prefs.edit().putBoolean("listHome", it).apply()
    }
    val enter: (World) -> Unit = {
        model.enter(it)
        prefs.edit().putString("lastWorld", it.ref).apply()
    }
    LaunchedEffect(flight.busy) {
        if (!started && !flight.busy) {
            started = true
            if (resume && flight.destination == null) {
                World.entries.find { it.ref == prefs.getString("lastWorld", null) }?.let(enter)
            }
        }
    }
    Surface(Modifier.fillMaxSize(), color = Midnight, contentColor = Cream) {
        val world = flight.destination
        val active = flight.game
        when {
            world == World.Wake -> Wake(
                model = harborModel ?: viewModel(),
                initialReduced = reduced,
                onMotionPref = motion,
                initialGuide = prefs.getBoolean("openingGuide", true),
                onGuidePref = { prefs.edit().putBoolean("openingGuide", it).apply() },
                onWorlds = { title -> model.home(title) },
            )
            flight.error && world != null -> Recovery(world, { model.home() }, model::recover)
            world == null && !flight.busy -> Observatory(flight.home, list, toggleList, { settings = true }, enter)
            active != null -> {
                val play = Play(active, flight.busy, flight.animate, reduced,
                    back = { model.home() },
                    switch = { next -> if (!flight.busy) { model.home(); enter(next) } },
                    send = { model.send(active, it) })
                when (active.world) {
                    World.Orbit -> OrbitGame(play)
                    World.Delta -> DeltaGame(play)
                    World.Freight -> FreightGame(play)
                    World.Wake -> error("Wake has a separate screen")
                }
            }
            else -> {
                BackHandler { /* Finish the atomic load before allowing navigation. */ }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(world?.let { "Opening ${it.title}…" } ?: "Opening the sky…")
                }
            }
        }
    }
    if (settings) {
        AlertDialog(onDismissRequest = { settings = false },
            title = { Text("Universe options") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Preference("Reduce motion", reduced, motion)
                    Preference("Use the list instead of the map", list, toggleList)
                    Preference("Open my last world on launch", resume) {
                        resume = it
                        prefs.edit().putBoolean("resumeWorld", it).apply()
                    }
                    HorizontalDivider()
                    Text("Every world saves on this device. Only Wake offers optional online play. Use Worlds or Back to return to this screen.")
                }
            },
            confirmButton = { TextButton(onClick = { settings = false }) { Text("Done") } })
    }
}

@Composable
private fun Preference(label: String, value: Boolean, set: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).toggleable(value, role = Role.Switch, onValueChange = set),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = null)
    }
}

@Composable
private fun Recovery(world: World, exit: () -> Unit, recover: (Boolean) -> Unit) {
    var reset by remember { mutableStateOf(false) }
    BackHandler(enabled = !reset, onBack = exit)
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 440.dp).padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Could not open ${world.title}", style = MaterialTheme.typography.headlineMedium)
            Text("Your other worlds are separate. Retry to read the last saved plan, or go back to the map.")
            ActionButton("Retry",true,world.accent) { recover(false) }
            TextButton(onClick = exit) { Text("Back to worlds") }
            TextButton(onClick = { reset = true }) { Text("Reset this game only", color = Coral) }
        }
    }
    if (reset) Confirm("Reset ${world.title}?", "This clears the plan, progress and replays for this game only.",
        { reset = false }) { recover(true) }
}
