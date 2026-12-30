package gal.horario.app

/** Unha sesión (day 0 = luns). Os tempos son minutos desde as 0:00. `other` = non é clase (garda, reunión...). */
data class Item(
    val day: Int, val start: Int, val end: Int, val name: String, val detail: String,
    val room: String = "", val other: Boolean = false,
    /** Exame ou tarefa pendente: engádeo unha [Rule] e non se garda no txt. */
    val note: String = "",
    /** 0 = sesión semanal; se non, só existe nesa data (aaaammdd). */
    val date: Int = 0,
    /** Repítese cada `every` semanas, contando desde a do luns `anchor` (aaaammdd). */
    val every: Int = 1, val anchor: Int = 0,
    /** Sesión solta que ven de mover unha clase. */
    val moved: Boolean = false
)

/** Nomes usados no formato txt: non se traducen. Os que se amosan están en `res/values/strings.xml`. */
object Days {
    val LONG = arrayOf("Luns", "Martes", "Mércores", "Xoves", "Venres", "Sábado", "Domingo")
    val SHORT = arrayOf("Lun", "Mar", "Mér", "Xov", "Ven", "Sáb", "Dom")
}

/** 545 -> "9:05" */
fun fmtTime(m: Int) = "%d:%02d".format(m / 60, m % 60)

/** "12" -> "Aula 12"; "Lab 2" -> "Lab 2"; "" -> "" */
fun roomLabel(r: String, format: String = "Aula %1\$s") = when { r.isBlank() -> ""; r.trim()[0].isDigit() -> format.format(r.trim()); else -> r.trim() }

/** Rango horario que se debuxa: da primeira clase ao final da última (8:00-15:00 se non hai nada). */
fun scheduleRange(l: List<Item>): Pair<Int, Int> {
    if (l.isEmpty()) return 480 to 900
    val s = l.minOf { it.start }
    return s to maxOf(l.maxOf { it.end }, s + 60)
}
