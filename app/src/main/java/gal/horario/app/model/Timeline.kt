package gal.horario.app

object Timeline {
    /** Seguinte sesión a partir de agora: (sesión, días que faltan; 0 = hoxe). `nd` = días do horario (5 ou 7). */
    fun nextItem(items: List<Item>, dow: Int, now: Int, nd: Int): Pair<Item, Int>? {
        for (k in 0..7) {
            val d = (dow + k) % 7
            if (d >= nd) continue
            val c = items.filter { it.day == d && (k > 0 || it.start > now) }.minByOrNull { it.start }
            if (c != null) return c to k
        }
        return null
    }
}
