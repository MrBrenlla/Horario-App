package gal.horario.app

/** Cando ten que actuar a app: avisos, silencio e redebuxo dos widgets. */

/** Seguinte clase da que hai que avisar: non empezada e aínda sen aviso. */
fun nextNotice(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, rule: Rule, notified: (Int, Int) -> Boolean) =
    Timeline.find(items, dow, days, rule) { k, i -> (k > 0 || i.start > now) && !notified(k, i.start) }

/** Se agora hai clase e cando cambia iso: (minuto do día, días que faltan). */
data class QuietState(val inClass: Boolean, val change: Pair<Int, Int>?)

fun quietState(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, rule: Rule): QuietState {
    val current = Timeline.current(items, dow, now, days, rule)
    if (current != null) return QuietState(true, current.end to 0)
    return QuietState(false, Timeline.nextItem(items, dow, now, days, rule)?.let { it.first.start to it.second })
}

/** Minutos ata o seguinte redebuxo: cambio de clase, 5 entre a primeira e a última (contas atrás) ou `max`. */
fun redrawWait(today: List<Item>, now: Int, max: Int = 30): Int {
    if (today.isEmpty()) return max
    val edge = today.flatMap { listOf(it.start, it.end) }.filter { it > now }.minOrNull()
    var wait = if (edge == null) max else minOf(max, edge - now)
    if (now >= today.minOf { it.start } && now < today.maxOf { it.end }) wait = minOf(wait, 5)
    return wait
}
