package dev.axiom.wake.universe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.axiom.wake.R

internal val Midnight = Color(0xFF090D20)
internal val Panel = Color(0xFF161D35)
internal val Cream = Color(0xFFFFF5DE)
internal val Fog = Color(0xFFBFC9DF)
internal val Gold = Color(0xFFFFD994)
internal val Sea = Color(0xFF83EAD4)
internal val Coral = Color(0xFFFFA795)
internal val Outline = Color(0xFF424E6A)

internal val World.accent get() = when (this) {
    World.Orbit -> Color(0xFFFFB77F)
    World.Delta -> Sea
    World.Freight -> Gold
    World.Wake -> Color(0xFF9FCCFF)
}

internal fun World.number() = when (this) {
    World.Orbit -> "01"
    World.Delta -> "02"
    World.Freight -> "03"
    World.Wake -> "▲"
}

@Composable
internal fun Observatory(
    summary: DepartureMap,
    listOnly: Boolean,
    setList: (Boolean) -> Unit,
    settings: () -> Unit,
    open: (World) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Color(0xFF181F42), Midnight, Midnight)))
        .safeDrawingPadding(), contentAlignment = Alignment.Center) {
        val wide = maxWidth >= 740.dp && maxWidth > maxHeight && !listOnly
        val inset = if (maxWidth < 370.dp) 12.dp else 18.dp
        val brand: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.ic_universe), null, Modifier.size(42.dp).clip(CircleShape))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("AXIOM", color = Cream, fontWeight = FontWeight.Bold, letterSpacing = 2.8.sp, fontSize = 18.sp)
                    Text("UNIVERSE", color = Gold, letterSpacing = 2.6.sp, fontSize = 10.sp)
                }
                TextButton(onClick = { setList(!listOnly) }) { Text(if (listOnly) "Map" else "List", color = Gold) }
                TextButton(onClick = settings) { Text("Options", color = Fog) }
            }
        }
        val menu: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose a world", style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Serif, color = Cream, modifier = Modifier.semantics { heading() })
                destinations.forEach { world ->
                    WorldLink(world, summary, listOnly) { open(world) }
                }
                HorizontalDivider(color = Outline, modifier = Modifier.padding(vertical = 2.dp))
                WorldLink(World.Wake, summary, listOnly) { open(World.Wake) }
            }
        }
        if (wide) {
            Row(Modifier.widthIn(max = 1220.dp).fillMaxSize().padding(inset),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1.2f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    brand()
                    SkyMap(summary, open)
                }
                Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { menu() }
            }
        } else {
            Column(Modifier.widthIn(max = 608.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = inset, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                brand()
                if (!listOnly) SkyMap(summary, open)
                menu()
            }
        }
    }
}

@Composable
private fun SkyMap(summary: DepartureMap, open: (World) -> Unit) {
    // A 2:1 illustration, cropped at the left where the original poster reserved space for type.
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1.48f).clip(RoundedCornerShape(22.dp))) {
        Image(painterResource(R.drawable.departure), null, Modifier.matchParentSize(),
            alignment = Alignment.CenterEnd, contentScale = ContentScale.Crop)
        val w = maxWidth
        val h = maxHeight
        val points = listOf(.42f to .19f, .54f to .61f, .85f to .29f)
        destinations.forEachIndexed { i, world ->
            val (x, y) = points[i]
            val done = (summary.worlds[world]?.cleared ?: 0) > 0
            val centerX = w - h * (2f * (1f - x))
            val centerY = h * y
            Surface(onClick = { open(world) }, color = Color.Transparent, shape = CircleShape,
                modifier = Modifier.absoluteOffset(centerX - 30.dp, centerY - 30.dp).size(60.dp)
                    .semantics { contentDescription = "Open ${world.title}. ${world.invitation}" }) {
                Box(contentAlignment = Alignment.Center) {
                    if (done) Canvas(Modifier.fillMaxSize()) {
                        drawCircle(Brush.radialGradient(listOf(world.accent, Color.Transparent)))
                    }
                    Surface(shape = CircleShape, color = if (done) world.accent else Midnight.copy(alpha = .93f),
                        border = BorderStroke(1.5.dp, world.accent), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (done) "✓" else world.number(), color = if (done) Midnight else world.accent,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics {})
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldLink(world: World, summary: DepartureMap, detailed: Boolean, open: () -> Unit) {
    val accent = world.accent
    val progress = summary.worlds[world]
    val harbor = summary.harbor
    val description = when {
        world == World.Wake && harbor != null -> "Continue · $harbor"
        progress?.resumed == true -> "Resume puzzle ${progress.cleared + 1}"
        progress != null && progress.cleared > 0 -> "Replay or continue · ${world.game}"
        else -> world.invitation
    }
    Surface(onClick = open, color = Panel,
        border = BorderStroke(1.dp, accent.copy(alpha = .32f)), shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.background(Brush.horizontalGradient(listOf(accent.copy(alpha = .085f), Color.Transparent)))
            .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (LocalDensity.current.fontScale < 1.5f) {
                Surface(Modifier.size(40.dp), color = Midnight.copy(alpha = .6f), shape = CircleShape,
                    border = BorderStroke(1.dp, accent.copy(alpha = .65f))) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(world.number(), fontSize = 13.sp, color = accent, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clearAndSetSemantics {})
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (world == World.Wake) "Wake · My harbor" else world.title, fontFamily = FontFamily.Serif,
                    fontSize = 21.sp, lineHeight = 25.sp, color = Cream)
                Text(description, color = Fog, style = MaterialTheme.typography.bodyMedium)
                if (detailed && world != World.Wake) Text(world.game, color = accent, style = MaterialTheme.typography.labelMedium)
                if (progress != null && progress.cleared > 0) {
                    Text("${progress.cleared} cleared", color = accent, style = MaterialTheme.typography.labelMedium)
                }
            }
            Canvas(Modifier.size(18.dp)) {
                val dx = Offset(size.width * .32f, 0f)
                val dy = Offset(0f, size.height * .34f)
                drawLine(accent, center - dy - dx / 2f, center + dx / 2f, 2.dp.toPx())
                drawLine(accent, center + dx / 2f, center + dy - dx / 2f, 2.dp.toPx())
            }
        }
    }
}
