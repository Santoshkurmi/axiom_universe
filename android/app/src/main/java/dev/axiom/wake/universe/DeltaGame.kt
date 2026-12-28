package dev.axiom.wake.universe

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.axiom.wake.R
import kotlin.math.*

internal fun letter(i: Int): String = ('A' + i).toString()
internal fun shadeLabel(first: Int, width: Int): String =
    if (width == 2) "${letter(first)} + ${letter(first + 1)}"
    else "${letter(first)}–${letter(first + width - 1)}"

internal fun Scene.Delta.startFor(x: Float, index: Int): Int {
    val gap = (x - .14f) / .72f * gaps
    return (gap - widths[index] / 2f).roundToInt().coerceIn(0, gaps - widths[index])
}

internal fun Scene.Delta.explain(i: Int): String {
    val cause = when {
        shade[i] == 0 -> "in sunlight"
        i in trees && shade[i] > 1 -> "tree and canopy shade"
        i in trees -> "tree shade"
        shade[i] > 1 -> "overlapping canopies"
        else -> "canopy shade"
    }
    val state = when {
        raised[i] -> "Shell raised."
        shade[i] > 0 -> "Needs one more layer of shade."
        need[i] == 2 -> "Needs two layers of shade."
        else -> "Needs shade to rise."
    }
    return "${letter(i)} · $cause. $state"
}

internal fun Scene.Delta.shadeBrief(): String {
    val fixed = trees.sorted().joinToString(", ") { letter(it) }
    val deep = need.indices.filter { need[it] == 2 }.joinToString(", ") { letter(it) }
    val natural = if (fixed.isEmpty()) "No tree shade." else "Trees shade $fixed."
    return natural + if (deep.isNotEmpty()) " $deep needs two layers." else " Cover the other gaps."
}

internal fun Scene.Delta.walker(beat: Float): Float {
    val stops = listOf(.087f) + (0 until gaps).map { .14f + .72f * (it + .5f) / gaps } + .913f
    val gap = raised.indexOfFirst { !it }
    // Stay on the last safe shell on a miss. There is never a fall into the river.
    val limit = if (gap < 0) gaps + 1 else gap
    val time = beat.coerceIn(0f, limit.toFloat())
    val i = time.toInt()
    return stops[i] + (stops.getOrElse(i + 1) { stops[i] } - stops[i]) * (time - i)
}

@Composable
internal fun DeltaGame(play: Play) {
    val game = play.view
    val board = game.scene as Scene.Delta
    val pick = game.pick as Pick.Shade
    val sample = game.hint as Pick.Shade
    val count = board.raised.count { it }
    val gap = board.raised.indexOfFirst { !it }
    var inspecting by remember(game.stage, game.phase, pick) { mutableStateOf<Int?>(null) }
    val position: (Int, Int) -> Unit = { index, left ->
        if (play.editing) play.choose(Pick.Shade(pick.starts.toMutableList().apply { set(index, left) }))
    }
    val guidance = when {
        game.stage != 1 -> board.shadeBrief()
        !game.ready -> "The tree shades C. Tap A + B to shade the other two turtles."
        gap < 0 -> "The shells now touch both banks. Tap Cross the river."
        else -> "C already has shade. Move the canopy left to cover A."
    }
    val hint = board.widths.indices.joinToString(". ") { i ->
        "Place canopy ${i+1} over ${shadeLabel(requireNotNull(sample.starts[i]), board.widths[i])}"
    }
    Puzzle(
        play,
        goal = "Shade every turtle. Their shells form a bridge for the child.",
        help = "Each turtle lives under a letter. Tree shade is permanent. Slide a canopy on its rope or choose a group of letters below. A shaded turtle rises to the path. A 2 means it needs two overlapping sources.\n\nTap any turtle to check its shade. Try different positions freely. Cross when every shell is up. If there’s a gap, the child waits safely.",
        hint = hint, confirm = "Cross the river", prompt = "Place the canopies",
        result = if (gap < 0) "All $count shells held. The child made it across!"
            else "The child waited before gap ${letter(gap)}. ${board.explain(gap)}",
        visual = { beat, modifier ->
            Garden(board, pick, beat, play, modifier, position) { inspecting = it }
            inspecting?.let { Caption(board.explain(it), Gold) }
        },
        controls = {
            Caption(guidance, Cream)
            Caption("$count of ${board.gaps} shells raised" + if (gap == -1) " · Path complete" else
                " · Gaps " + board.raised.indices.filter { !board.raised[it] }.joinToString(", ") { letter(it) },
                if (gap == -1) Sea else Fog)
            for (i in board.widths.indices) {
                val width = board.widths[i]
                val accent = if (i == 0) Sea else Gold
                val options = (0..board.gaps - width).toList()
                val name = if (board.widths.size == 1) "Canopy" else "Canopy ${i+1}"
                Text("$name · Covers $width gaps", Modifier.fillMaxWidth(), color = accent,
                    style = MaterialTheme.typography.labelLarge)
                val perRow = if (LocalDensity.current.fontScale > 1.25f) 2 else if (options.size > 4) 3 else 4
                for (row in options.chunked(perRow)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (start in row) {
                            Choice(shadeLabel(start,width), pick.starts[i] == start,
                                play.editing, accent, Modifier.weight(1f)) { position(i,start) }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun Garden(
    board: Scene.Delta, pick: Pick.Shade, beat: Float?, play: Play, modifier: Modifier,
    position: (Int, Int) -> Unit, inspect: (Int) -> Unit,
) {
    val measure = rememberTextMeasurer()
    val place by rememberUpdatedState(position)
    val onInspect by rememberUpdatedState(inspect)
    var draft by remember(board.need, board.widths) { mutableStateOf<Pair<Int,Int>?>(null) }
    val rises = board.raised.map { raised ->
        animateFloatAsState(if (raised) 1f else 0f, animationSpec = tween(if (play.reduced) 0 else 280),
            label = "Shell height")
    }
    val voices = board.need.indices.joinToString(" ") { board.explain(it) }
    Box(modifier.aspectRatio(1.5f)) {
        Image(painterResource(R.drawable.sky_delta), null, Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
        Canvas(Modifier.matchParentSize()
            .semantics { contentDescription = "Bridge from left to right. $voices" }
            .pointerInput(board.gaps) {
                detectTapGestures { tap ->
                    val i = floor((tap.x/size.width - .14f) / .72f * board.gaps).toInt()
                    if (i in board.need.indices) onInspect(i)
                }
            }
            .pointerInput(board.widths, board.gaps, play.editing) {
                if (play.editing) detectHorizontalDragGestures(
                    onDragStart = { p ->
                        val lane = if (board.widths.size == 2 && p.y > size.height*.23f) 1 else 0
                        draft = lane to board.startFor(p.x/size.width,lane)
                    },
                    onHorizontalDrag = { change, _ ->
                        val lane = draft?.first ?: 0
                        draft = lane to board.startFor(change.position.x/size.width,lane)
                        change.consume()
                    },
                    onDragEnd = { draft?.let { place(it.first,it.second) }; draft = null },
                    onDragCancel = { draft = null },
                )
            }) {
            val w = size.width
            val h = size.height
            val gap = w*.72f / board.gaps
            val river = w*.14f
            val base = h*.52f
            fun x(i: Int) = river + (i+.5f)*gap
            board.trees.forEach { i ->
                val top = Offset(x(i), h*.092f)
                drawRoundRect(Color(0x80245A39), top - Offset(.46f*gap,0f), Size(gap*.92f,h*.53f),
                    CornerRadius(gap*.22f))
                drawLine(Color(0xFFAB7440),top,top+Offset(0f,.047f*h),3.dp.toPx())
                for (d in -1..1) drawCircle(if (d == 0) Color(0xFFFFB48D) else Color(0xFFE16D7C),
                    h*.039f,top+Offset(h*.033f*d,if (d==0) -.023f*h else 0f))
            }
            for (i in board.widths.indices) {
                val y = h * (.19f + i*.115f)
                val color = if (i == 0) Sea else Gold
                drawLine(Midnight, Offset(w*.108f,y),Offset(w*.892f,y),2.3.dp.toPx())
                drawLine(Cream, Offset(w*.108f,y),Offset(w*.892f,y),1.dp.toPx())
                val start = draft?.takeIf { it.first == i }?.second ?: pick.starts[i]
                if (start != null) {
                    val width=board.widths[i]*gap
                    val left=river+start*gap
                    drawRect(Brush.verticalGradient(listOf(color.copy(alpha=.32f), Color(0x77041727)), y, h*.68f),
                        Offset(left,y), Size(width,h*.68f-y))
                    drawRoundRect(Midnight,Offset(left, y-.053f*h),Size(width,.106f*h),CornerRadius(.035f*h))
                    drawRoundRect(color,Offset(left+2,y-.044f*h),Size(width-4,.088f*h),CornerRadius(.032f*h))
                    for (j in 0 until board.widths[i]) {
                        val cx = x(start+j)
                        drawLine(Midnight.copy(alpha=.26f),Offset(cx-gap*.3f,y),Offset(cx+gap*.3f,y),2.dp.toPx(),StrokeCap.Round)
                    }
                }
                drawCircle(Midnight,h*.048f,Offset(w*.101f,y))
                centerLabel(measure,"${i+1}",Offset(w*.101f,y),color,h*.057f)
            }
            drawLine(Cream,Offset(.1f*w,base),Offset(.90f*w,base),2.dp.toPx(),
                pathEffect=PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(),4.dp.toPx())))
            for (i in 0 until board.gaps) {
                val raised = rises[i].value
                val pos = Offset(x(i),base+h*.16f*(1f-raised))
                val radius = min(gap*.35f,h*.105f)
                if (!board.raised[i]) {
                    drawCircle(Midnight,h*.047f,Offset(x(i),base))
                    centerLabel(measure,"×",Offset(x(i),base),Coral,h*.079f)
                }
                turtle(pos,radius,raised)
                val top=Offset(x(i),h*.39f)
                drawCircle(Midnight,h*.052f,top)
                centerLabel(measure,letter(i),top,if (board.raised[i]) Sea else Cream,h*.069f)
                val label=Offset(x(i),h*.855f)
                drawRoundRect(Midnight, label - Offset(gap*.40f,h*.06f), Size(gap*.8f,h*.12f), CornerRadius(.05f*h))
                val text = if (board.raised[i]) "✓" else "${board.shade[i]}/${board.need[i]}"
                centerLabel(measure,text,label,if (board.raised[i]) Sea else Cream,min(h*.062f,gap*.33f))
            }
            val instant = beat ?: 0f
            val foot = Offset(board.walker(instant)*w,base)
            val unit = min(h*.065f,gap*.24f)
            val stride = sin(instant*PI.toFloat()*2)*unit*.32f
            drawCircle(Midnight.copy(alpha=.55f),unit*.84f,foot)
            for (sign in listOf(-1f,1f))
                drawLine(Midnight,foot-Offset(0f,unit),foot+Offset(sign*(unit*.32f+stride),0f),unit*.33f,StrokeCap.Round)
            drawRoundRect(Color(0xFFEF6647),foot-Offset(.61f,1.72f)*unit,Size(unit*1.22f,unit*1.25f),CornerRadius(.42f*unit))
            val face=foot-Offset(0f,unit*2f)
            drawCircle(Midnight,unit*.65f,face)
            drawCircle(Color(0xFFFFDBAC),unit*.48f,face)
            drawCircle(Midnight,unit*.09f,face+Offset(.28f,0f)*unit)
            drawLine(Gold,face+Offset(-.6f,-.4f)*unit,face+Offset(.73f,-.4f)*unit,unit*.25f,StrokeCap.Round)
        }
    }
}

private fun DrawScope.turtle(p: Offset, r: Float, rise: Float) {
    val glow = Color(0xFF7CE4D2)
    val body = Color(0xFF3D987F)
    drawOval(Midnight.copy(alpha=.45f),p-Offset(r,r*.55f),Size(r*2.2f,r*1.7f))
    for (x in listOf(-1f,1f)) for (y in listOf(-1f,1f)) {
        val leg=p+Offset(x*.6f,y*.45f)*r
        drawLine(body,leg,leg+Offset(.25f*x,.4f*y)*r,r*.36f,StrokeCap.Round)
    }
    val head = p+Offset(r*1.07f,0f)
    drawCircle(glow,r*.35f,head)
    drawCircle(Midnight,r*.08f,head+Offset(r*.09f,-r*.13f))
    val scale = r * (.83f+.17f*rise)
    drawCircle(Midnight,scale,p)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFBD3BD),Color(0xFF789BCF),Color(0xFF17676D)),
        p-Offset(.24f,.29f)*scale,scale*1.3f),scale*.91f,p)
    drawCircle(Gold,scale*.91f,p,style=Stroke(scale*.09f))
    val crystal=Path()
    for (i in 0..5) {
        val angle=i*PI/3
        val unit=Offset(cos(angle).toFloat(),sin(angle).toFloat())
        val vertex=p+unit*(scale*.57f)
        if(i==0) crystal.moveTo(vertex.x,vertex.y) else crystal.lineTo(vertex.x,vertex.y)
        drawLine(Cream,vertex,p+unit*(scale*.9f),scale*.055f)
    }
    crystal.close()
    drawPath(crystal,Cream,style=Stroke(scale*.065f))
    if (rise < 1f) {
        drawCircle(Color(0xFF074254).copy(alpha=.63f*(1-rise)),r,p)
        drawOval(glow.copy(alpha=.6f*(1-rise)),p-Offset(1.26f,.84f)*r,Size(2.52f,1.68f)*r,style=Stroke(.07f*r))
    }
}
