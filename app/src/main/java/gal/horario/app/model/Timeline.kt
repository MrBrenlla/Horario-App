package gal.horario.app

/** Como queda unha sesión dentro de `k` días (festivos, cambios, tarefas); null se non a hai. */
typealias Rule = (Int, Item) -> Item?

private val asIs: Rule = { _, i -> i }

/** Consultas sobre o que toca agora e despois. `days` = días que amosa o horario. */
object Timeline {
    private const val HORIZON = 120

    /** Sesións do día que cae dentro de `k` días, ordenadas. */
    fun on(items: List<Item>, dow: Int, k: Int, rule: Rule = asIs): List<Item> =
        items.filter { it.day == (dow + k) % 7 }.mapNotNull { rule(k, it) }.sortedBy { it.start }

    /** Primeira sesión que cumpra `accept`, buscando desde hoxe: (sesión, días que faltan). */
    fun find(items: List<Item>, dow: Int, days: Collection<Int>, rule: Rule = asIs, accept: (Int, Item) -> Boolean): Pair<Item, Int>? {
        for (k in 0..HORIZON) {
            if ((dow + k) % 7 !in days) continue
            val c = on(items, dow, k, rule).firstOrNull { accept(k, it) }
            if (c != null) return c to k
        }
        return null
    }

    /** Seguinte sesión a partir de agora (0 = hoxe). */
    fun nextItem(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, rule: Rule = asIs) =
        find(items, dow, days, rule) { k, i -> k > 0 || i.start > now }

    /** Sesión en curso, se a hai. */
    fun current(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, rule: Rule = asIs): Item? =
        if (dow !in days) null else on(items, dow, 0, rule).firstOrNull { now >= it.start && now < it.end }

    /** As sesións que coinciden con `item`: en curso en `now` ou, se é null, as que empezan á vez. */
    fun together(day: List<Item>, item: Item, now: Int? = null): List<Item> =
        day.filter { if (now != null) now >= it.start && now < it.end else it.start == item.start }

    fun names(day: List<Item>, item: Item, now: Int? = null): String =
        together(day, item, now).map { it.name }.distinct().joinToString(" / ")

    /** Oco libre en curso entre dúas sesións de hoxe: (minuto no que empezou, sesión que vén). */
    fun gap(today: List<Item>, now: Int): Pair<Int, Item>? {
        if (today.any { now >= it.start && now < it.end }) return null
        val from = today.filter { it.end <= now }.maxOfOrNull { it.end } ?: return null
        val next = today.filter { it.start > now }.minByOrNull { it.start } ?: return null
        return from to next
    }
}
