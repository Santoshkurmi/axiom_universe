package dev.axiom.wake

fun Int.cell(): String = "${'A' + this % 5}${this / 5 + 1}"

fun Board.describe(frame: Frame) = buildString {
    append("Five by five, north up. Skiff ${frame.skiff.cell()}, berth ${berth.cell()}. ")
    append("${companionName.replaceFirstChar { it.uppercase() }} ${frame.sentinel.cell()}, pad ${pad.cell()}. ")
    wall?.let { append(if (recording != null) "Pontoon ${it.cell()}. " else "Wall ${it.cell()}. ") }
    passenger?.let { append(if (frame.pickedUp) "Passenger aboard." else "Passenger ${it.cell()}.") }
}.trim()

fun Board.contents(cell: Int, frame: Frame): String = buildList {
    if (frame.skiff == cell) add("skiff")
    if (frame.sentinel == cell) add(companionName)
    if (berth == cell) add("berth")
    if (pad == cell) add("pad")
    if (wall == cell) add(if (recording == null) "wall" else "pontoon")
    if (passenger == cell && !frame.pickedUp) add("passenger")
}.joinToString().ifEmpty { "water" }

fun Board.event(turn: Int): String {
    val f = frames[turn]
    if (turn == 0) return when (level) {
        1 -> "One order steers both craft. Choose a direction, then confirm."
        2 -> "The pad moved up one row. Watch the pier."
        3 -> "Keep the two craft apart. They move together."
        4 -> "The pier blocks the sentinel too."
        5 -> "The sentinel turns left or right this trip. Observe its first step."
        6 -> "Optional rescue • Pick up the passenger at B4."
        7 -> "Clockwise practice • Use the pier to hold the sentinel."
        8 -> "Place one pontoon before launch. A stopped tug still spends its order."
        else -> "Bring both craft home together."
    }
    val contact = if (f.blocked) "blocked ${f.response?.wire}" else "${f.response?.wire} to ${f.sentinel.cell()}"
    return "Skiff ${f.direction?.wire} to ${f.skiff.cell()}. ${companionName.replaceFirstChar { it.uppercase() }} $contact." +
        when {
            f.outcome == Outcome.Collision -> " Collision."
            f.pickedUp && !frames[turn - 1].pickedUp -> " Passenger aboard."
            else -> ""
        }
}
