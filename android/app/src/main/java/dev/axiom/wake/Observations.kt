package dev.axiom.wake

fun Int.cell(): String = "${'A' + this % 5}${this / 5 + 1}"

internal val Direction.plain: String
    get() = when (this) {
        Direction.North -> "up"
        Direction.East -> "right"
        Direction.South -> "down"
        Direction.West -> "left"
    }

internal fun Board.movesLeft(turn: Int) =
    if (turn == limit - 1) "1 move left" else "${limit - turn} moves left"

internal fun Board.goal(): String = when {
    recording != null -> "Match both targets on move $limit."
    level == 1 -> "Light the station. Match both pairs at once."
    else -> "Get both pieces onto their targets at once."
}

internal fun Board.steeringRule(): String = when {
    recording != null -> "Your arrow moves the boat. The orange tug follows the next recorded arrow, even if a wall stops it."
    level == 5 || level == 9 -> "The ring turns your arrow either left or right for this whole puzzle. Watch its first moves to find out which."
    level == 12 -> "The ring waits on move one. Then it follows your previous arrow turned 90° clockwise."
    level == 14 -> "The ring turns your arrow clockwise twice, then counterclockwise twice."
    level == TOWER -> "The ring moves right on move ${journey?.surge}. On every other move it turns your arrow 90° clockwise."
    else -> "The ring turns your arrow 90° clockwise. Move up and it goes right. Move right and it goes down."
}

fun Board.describe(frame: Frame) = buildString {
    append("Five by five, north up. White boat ${frame.skiff.cell()}, square ${berth.cell()}. ")
    append("Orange $companionName ${frame.sentinel.cell()}, circle ${pad.cell()}. ")
    frame.projection?.let { append("Projected diamond ${it.cell()}. ") }
    frame.queued?.let { append("Last queued order ${it.wire}. ") }
    wall?.let { append(if (recording != null) "Pontoon ${it.cell()}. " else "Wall ${it.cell()}. ") }
    passenger?.let { append(if (frame.pickedUp) "Passenger aboard." else "Passenger ${it.cell()}.") }
}.trim()

fun Board.contents(cell: Int, frame: Frame): String = buildList {
    if (frame.skiff == cell) add("boat")
    if (frame.sentinel == cell) add(companionName)
    if (frame.projection == cell) add("projected diamond")
    if (berth == cell) add("square")
    if (pad == cell) add("circle")
    if (wall == cell) add(if (recording == null) "wall" else "pontoon")
    if (passenger == cell && !frame.pickedUp) add("passenger")
}.joinToString().ifEmpty { "water" }

/** Explain the selected piece or target without predicting any hidden response. */
internal fun Board.explainCell(cell: Int, frame: Frame): String = when {
    cell == frame.skiff && cell == frame.sentinel -> "The pieces collided here. They need separate paths."
    cell == frame.skiff && cell == berth -> "The boat is in its square. The $companionName also needs to be in the circle."
    cell == frame.sentinel && cell == pad -> "The $companionName is in its circle. The boat also needs to be in the square."
    cell == frame.skiff && cell == pad -> "The boat can cross this circle, but only the $companionName can light it."
    cell == frame.sentinel && cell == berth -> "The $companionName can cross this square. It belongs to the boat."
    cell == frame.skiff -> "This is your boat. Use the arrows to reach the white square."
    cell == frame.sentinel && recording != null -> "This tug follows the recording. Get it into the orange circle."
    cell == frame.sentinel -> "This ring moves when you steer the boat. Get it into the orange circle."
    cell == berth -> "This white square is the boat’s destination."
    cell == pad -> "This orange circle is the $companionName’s destination."
    cell == wall -> "This wall stops a piece. The other piece can keep moving."
    cell == passenger && !frame.pickedUp -> "Take your boat here to pick up the passenger."
    cell == frame.projection -> "This diamond is a projection. It can’t light the circle."
    else -> "Open water at ${cell.cell()}. Choose an arrow below to steer."
}

internal fun Board.outcomeReason(frame: Frame): String = when {
    frame.outcome == Outcome.Collision -> "The pieces met or swapped places. Keep them apart."
    frame.outcome == Outcome.Rescued -> "Both targets lit together. The train can leave!"
    frame.skiff == berth -> "The boat reached its square, but the $companionName missed the circle."
    frame.sentinel == pad -> "The $companionName reached its circle, but the boat missed the square."
    else -> "Both pieces still needed to reach their targets."
}

internal fun Frame.hitWall(wall: Int?): Boolean = blocked && wall != null && response != null &&
    sentinel % 5 + response.dx == wall % 5 && sentinel / 5 + response.dy == wall / 5

fun Board.event(turn: Int): String {
    val f = frames[turn]
    if (turn == 0) return when (level) {
        1 -> "Your boat follows the arrow. The ring turns that arrow 90° clockwise."
        2 -> "The circle moved up one row. Can the wall help keep the ring in place?"
        3 -> "Keep the boat and ring apart. They move together."
        4 -> "The wall can stop the ring while the boat keeps moving."
        5 -> "The ring turns left or right this trip. Watch its first step."
        6 -> "Optional rescue • Pick up the passenger at B4."
        7 -> "The ring turns clockwise. Use the wall to stop it."
        8, 20 -> "Place one pontoon before launch. A stopped tug still spends its order."
        9 -> "Left or right? The wall can hide the difference. Leave and return."
        10 -> "You can enter a cell as the ring leaves it, unless you swap places."
        11 -> "The diamond is a projection. Only the ring can light the circle."
        12 -> "The ring waits once, then follows your previous arrow turned right."
        13 -> "The boat can leave the square and return."
        14 -> "Your arrows turn right twice, then left twice for the ring."
        else -> "Bring both pieces home together."
    }
    val contact = when {
        f.blocked && f.response == null -> "stayed put. Both sides are blocked"
        f.response == null -> "waited for its first move"
        f.blocked -> "tried to go ${f.response.plain}, but hit " +
            if (f.hitWall(wall)) "the wall" else "the edge"
        else -> "moved ${f.response.plain}"
    }
    return "Boat moved ${f.direction?.plain}. ${companionName.replaceFirstChar { it.uppercase() }} $contact." +
        when {
            f.outcome == Outcome.Collision -> " Collision."
            f.pickedUp && !frames[turn - 1].pickedUp -> " Passenger aboard."
            else -> ""
        }
}
