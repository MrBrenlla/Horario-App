package gal.horario.app

/** Consultas sobre o que toca agora e despois. `days` = días que amosa o horario; `off(k)` = festivo dentro de k días. */
object Timeline {
    private const val HORIZON = 60

    /** Primeira sesión que cumpra `accept`, buscando desde hoxe: (sesión, días que faltan). */
    fun find(items: List<Item>, dow: Int, days: Collection<Int>, off: (Int) -> Boolean = { false },
             accept: (Int, Item) -> Boolean): Pair<Item, Int>? {
        for (k in 0..HORIZON) {
            val d = (dow + k) % 7
            if (d !in days || off(k)) continue
            val c = items.filter { it.day == d && accept(k, it) }.minByOrNull { it.start }
            if (c != null) return c to k
        }
        return null
    }

    /** Seguinte sesión a partir de agora (0 = hoxe). */
    fun nextItem(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, off: (Int) -> Boolean = { false }) =
        find(items, dow, days, off) { k, i -> k > 0 || i.start > now }

    /** Sesión en curso, se a hai. */
    fun current(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, off: (Int) -> Boolean = { false }): Item? =
        if (dow !in days || off(0)) null else items.firstOrNull { it.day == dow && now >= it.start && now < it.end }
}
