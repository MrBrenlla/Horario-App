package gal.horario.app

object Timeline {
    /** Seguinte sesión a partir de agora: (sesión, días que faltan; 0 = hoxe). `days` = días que amosa o horario. */
    fun nextItem(items: List<Item>, dow: Int, now: Int, days: Collection<Int>, off: (Int) -> Boolean = { false }): Pair<Item, Int>? {
        for (k in 0..60) {
            if (off(k)) continue
            val d = (dow + k) % 7
            if (d !in days) continue
            val c = items.filter { it.day == d && (k > 0 || it.start > now) }.minByOrNull { it.start }
            if (c != null) return c to k
        }
        return null
    }
}
