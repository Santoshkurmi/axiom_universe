package dev.axiom.wake.universe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.axiom.wake.R
import kotlin.math.*

private val names = listOf("Local", "Express", "Market", "Mail")
private val paints = listOf(Gold, Color(0xFF93DBFF), Sea, Color(0xFFFFA7C1))

/** Editing a ticket removes it and the following suffix. The final ticket is forced. */
internal fun Pick.Dispatch.choose(id: Int, total: Int): Pick.Dispatch {
    require(total in 2..4 && id in 0 until total)
    if (total == 2) return Pick.Dispatch(listOf(id, 1-id))
    val rank = order.indexOf(id)
    if (rank >= 0) return Pick.Dispatch(order.take(min(rank, total - 2)))
    val partial = order + id
    val remaining = (0 until total).filterNot { it in partial }
    return Pick.Dispatch(if (remaining.size == 1) partial + remaining else partial)
}

internal fun Scene.Freight.route(order: List<Int>) = order.joinToString(" → ") { names[it] }
internal fun Scene.Freight.timetable() = slots.joinToString(". ") { s ->
    val due = trains[s.train].due
    "${names[s.train]} ${s.start}–${s.end}, due $due" + if (s.end > due) " (late)" else ""
}

internal fun Scene.Freight.explainOrder(): String {
    val late = slots.firstOrNull { it.end > trains[it.train].due }
    if (late != null) {
        return "${names[late.train]} clears at ${late.end}, after its deadline of ${trains[late.train].due}. Try a different order."
    }
    return if (slots.firstOrNull()?.start == 1 && trains.size == 2)
        "You left the track empty for one beat. Both trains arrived on time!"
    else "Every train made its deadline. The station lights are on!"
}

internal fun Scene.Freight.trainAt(beat: Float): Slot? =
    slots.firstOrNull { beat >= it.start && beat < it.end }

@Composable
internal fun FreightGame(play: Play) {
    val scene = play.view.scene as Scene.Freight
    val pick = play.view.pick as Pick.Dispatch
    val answer = play.view.hint as Pick.Dispatch
    val two = scene.trains.size == 2
    val first = pick.order.firstOrNull()
    val instruction = when {
        play.view.stage == 1 && first == null -> "Try Local first. Check whether the express can still finish by beat 2."
        play.view.stage == 1 && first == 0 -> "The express would arrive late. Tap its ticket to send it first."
        play.view.stage == 1 -> "Leaving the track empty until beat 1 saves both trains. Tap Dispatch trains."
        two -> "Choose which train goes first. The other follows."
        else -> "Tap tickets in order. The last one is automatic. Tap a chosen ticket to edit."
    }
    Puzzle(
        play, goal = "One track. Get every train across by its deadline.",
        help = "Ready is the earliest start. Travel takes the printed number of beats. A train must leave the track by its due time.\n\nOnly one train fits at once. A train may start the moment another clears. Choosing a later train first leaves the track empty until it is ready.\n\nA striped column means the track is closed for one beat. A train waits if it cannot clear before the closure.",
        hint = "Try ${scene.route(answer.order)}. " + if (scene.trains[answer.order.first()].ready > 0)
            "It’s worth waiting for the first departure." else "Start as soon as the first train is ready.",
        confirm = "Dispatch trains", prompt = if (two) "Choose a train" else "Finish the order",
        result = scene.explainOrder(),
        visual = { beat, modifier ->
            Viaduct(scene, first, beat, modifier)
            Timetable(scene, beat, Modifier.fillMaxWidth().widthIn(max = 520.dp))
            scene.closure?.let { Caption("Track closed from beat $it to ${it+1}. Departures wait automatically.", Coral) }
            if (scene.slots.isNotEmpty()) Caption(scene.timetable())
        },
        controls = {
            Caption(instruction, Cream)
            scene.trains.forEachIndexed { id, train ->
                val rank = pick.order.indexOf(id)
                val color = paints[id]
                val timing = "Ready ${train.ready}   ·   ${train.duration} ${if (train.duration==1) "beat" else "beats"}   ·   Due ${train.due}"
                Surface(
                    onClick = { play.choose(pick.choose(id, scene.trains.size)) }, enabled = play.editing,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 55.dp).semantics {
                        if (rank >= 0) stateDescription = "Departure ${rank+1}"
                        selected = rank == 0 || (!two && rank >= 0)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (rank >= 0) color.copy(alpha = .13f) else Panel,
                    border = BorderStroke(1.dp, if (rank >= 0) color else Outline),
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(if (rank < 0) "+" else "${rank+1}", color = color,
                            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Column(Modifier.weight(1f)) {
                            Text(if (two && rank < 0) "${names[id]} first" else names[id],
                                color = color, fontWeight = FontWeight.Bold)
                            Text(timing, color = Cream, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun Timetable(scene: Scene.Freight, beat: Float?, modifier: Modifier) {
    val measure = rememberTextMeasurer()
    val legend = if (scene.slots.isEmpty()) "Dots show readiness. Vertical marks show deadlines." else scene.timetable()
    Canvas(modifier.height((24+scene.trains.size*24).dp).semantics { contentDescription = legend }) {
        val margin = 66.dp.toPx()
        val length = max(scene.frames,scene.trains.maxOf { it.due })
        val span = (size.width-margin-11.dp.toPx())/length
        fun x(time: Float)=margin+span*time
        val row = 24.dp.toPx()
        drawRoundRect(Panel,size=size,cornerRadius=CornerRadius(12.dp.toPx()))
        for (i in 0..length) {
            val pos = x(i.toFloat())
            drawLine(Outline, Offset(pos,row*.92f), Offset(pos,size.height-row*.16f),1f)
            if (span >= 17.dp.toPx() || i%2==0 || i==length) {
                centerLabel(measure,i.toString(),Offset(pos,row*.5f),Fog,11.dp.toPx())
            }
        }
        scene.closure?.let {
            val left=x(it.toFloat())
            drawRect(Coral.copy(alpha=.22f),Offset(left,row),Size(span,size.height-row))
            clipRect(left,row,left+span,size.height) {
                for(i in 0..24) {
                    val y=row+i*7.dp.toPx()
                    drawLine(Coral.copy(alpha=.65f), Offset(left,y),Offset(left+span,y-span),1.dp.toPx())
                }
            }
        }
        for ((id, train) in scene.trains.withIndex()) {
            val y = row*(id+1.45f)
            val color=paints[id]
            val due=x(train.due.toFloat())
            centerLabel(measure,names[id],Offset(margin*.46f,y),color,11.dp.toPx())
            val slot=scene.slots.find { it.train == id }
            if(slot!=null) {
                val late = slot.end > train.due
                val left=x(slot.start.toFloat())
                val width = (slot.end-slot.start)*span
                drawRoundRect(if (late) Coral else color,Offset(left,y-row*.31f),Size(width,row*.62f),CornerRadius(3.dp.toPx()))
                if (width >= 13.dp.toPx()) centerLabel(measure, if(late)"!" else "✓",
                    Offset(left+width/2,y),Midnight,12.dp.toPx())
            }
            drawCircle(Midnight,4.dp.toPx(),Offset(x(train.ready.toFloat()),y))
            drawCircle(color,3.dp.toPx(),Offset(x(train.ready.toFloat()),y))
            drawLine(Cream,Offset(due,y-row*.39f),Offset(due,y+row*.39f),2.dp.toPx())
        }
        if(beat!=null) drawLine(Sea,Offset(x(beat),row*.93f),Offset(x(beat),size.height),3.dp.toPx())
    }
}

@Composable
private fun Viaduct(scene: Scene.Freight, first: Int?, beat: Float?, modifier: Modifier) {
    val slot = beat?.let { scene.trainAt(it) }
    val id = if (beat == null) first ?: 0 else slot?.train
    val description = when {
        beat == null -> "Mountain railway"
        beat >= scene.frames -> "Track clear"
        id == null -> "Waiting at beat ${beat.toInt()}"
        else -> "${names[id]} crossing at beat ${beat.toInt()}"
    }
    Box(modifier.aspectRatio(2f)) {
        Image(painterResource(R.drawable.sky_freight), null, Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds)
        Canvas(Modifier.matchParentSize().semantics { contentDescription = description }) {
            val w=size.width
            val h=size.height
            if (id!=null) {
                val progress = if (slot==null) 0f else (beat-slot.start)/(slot.end-slot.start)
                val front = if (beat==null) .39f*w else w*(-.02f+progress*1.45f)
                clipRect {
                    trainSprite(Offset(front,h*.615f),paints[id],w*.127f,progress)
                }
            }
            val lamp = when {
                beat==null -> Gold
                slot==null -> if (beat >= scene.frames) Sea else Coral
                else -> paints[slot.train]
            }
            val bulb = Offset(.93f*w,.53f*h)
            drawLine(Midnight,bulb,bulb+Offset(0f,.087f*h),.01f*w)
            drawCircle(Midnight,.024f*w,bulb)
            drawCircle(Brush.radialGradient(listOf(lamp,Color.Transparent),bulb,.041f*w),.041f*w,bulb)
            drawCircle(lamp,.015f*w,bulb)
        }
    }
}

private fun DrawScope.trainSprite(front: Offset, color: Color, u: Float, t: Float) {
    fun p(x:Float,y:Float)=front+Offset(x,y)*u
    fun rect(x:Float,y:Float,w:Float,h:Float,c:Color) =
        drawRoundRect(c,p(x,y),Size(w,h)*u,CornerRadius(.035f*u))
    for (i in 1..2) {
        val x=-1f-i*.98f
        rect(x,-.53f,.94f,.41f,Midnight)
        rect(x+.02f,-.48f,.90f,.30f,color)
        rect(x+.03f,-.445f,.88f,.19f,Midnight)
        for(j in 0..4) rect(x+.065f+j*.17f,-.42f,.12f,.14f,Cream)
        rect(x,-.16f,.99f,.045f,Midnight)
        for (dx in listOf(.17f,.72f)) drawCircle(Midnight,u*.105f,p(x+dx,-.107f))
    }
    rect(-1f,-.22f,.98f,.10f,Midnight)
    rect(-.98f,-.62f,.4f,.46f,color)
    rect(-1.02f,-.68f,.48f,.09f,Midnight)
    rect(-.9f,-.55f,.23f,.22f,Midnight)
    rect(-.86f,-.53f,.15f,.16f,Cream)
    rect(-.63f,-.46f,.56f,.30f,Midnight)
    rect(-.61f,-.41f,.54f,.14f,color)
    rect(-.32f,-.73f,.15f,.32f,Midnight)
    rect(-.36f,-.77f,.23f,.08f,color)
    drawCircle(Gold,u*.069f,p(-.045f,-.34f))
    for (i in 0..2) {
        val c=p(-.8f+i*.30f,-.127f)
        drawCircle(Midnight,.13f*u,c)
        drawCircle(color,.08f*u,c,style=Stroke(.033f*u))
        val a = t*16f
        drawLine(Cream,c,c+Offset(sin(a),cos(a))*(u*.063f),u*.024f)
    }
    for(i in 0..5) {
        val phase=(i/6f+t*3f)%1f
        drawCircle(Cream.copy(alpha=.62f*(1f-phase)), u*(.06f+phase*.13f),
            p(-.25f-phase*.72f,-.84f-phase*.48f))
    }
}
