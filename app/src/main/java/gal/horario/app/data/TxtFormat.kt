package gal.horario.app

/** Formato txt de importación/exportación: `días;inicio;fin;materia;grupos;aula;tipo` (ver instrucciones_txt_horario.md). */
object TxtFormat {
    /** Agrupa os días que comparten hora, materia e detalle nunha soa liña. */
    fun serialize(l: List<Item>): String =
        l.groupBy { listOf(it.start, it.end, it.name, it.detail, it.room, it.other, it.every, it.anchor) }
            .values.sortedWith(compareBy({ it[0].name.lowercase() }, { it[0].start }))
            .joinToString("\n") { g ->
                val f = g[0]
                "${g.map { it.day }.distinct().sorted().joinToString(",") { Days.LONG[it] }};${fmtTime(f.start)};${fmtTime(f.end)};${f.name};${f.detail};${f.room}${tail(f)}"
            }

    /** Columnas opcionais: tipo e repetición (`semanas@luns de referencia`). */
    private fun tail(f: Item) = when {
        f.every > 1 -> ";${if (f.other) "outra" else ""};${f.every}@${f.anchor}"
        f.other -> ";outra"
        else -> ""
    }

    private fun repeated(item: Item, column: String): Item {
        val p = column.split("@")
        val every = p[0].toIntOrNull() ?: return item
        val anchor = p.getOrNull(1)?.toIntOrNull() ?: return item
        return if (every > 1) item.copy(every = every, anchor = anchor) else item
    }

    fun exportText(l: List<Item>) =
        "# Horario. Formato: días;inicio;fin;materia;grupos;aula\n# Varios días na mesma liña, separados por comas. Sétima columna opcional: outra (non é clase, sae raiada).\n" + serialize(l) + "\n"

    private fun mins(s: String): Int { val p = s.trim().split(":"); return p[0].trim().toInt() * 60 + p[1].trim().toInt() }

    private fun dayOf(s: String) = when (s.trim().lowercase().take(2)) {
        "lu" -> 0; "ma" -> 1; "mé", "me" -> 2; "xo" -> 3; "ve" -> 4; "sa", "sá" -> 5; "do" -> 6; else -> -1
    }

    /** Le un txt. As liñas inválidas (día descoñecido, fin antes de inicio, materia baleira) ignóranse. */
    fun parse(t: String): List<Item> = t.lines().flatMap { l ->
        try {
            if (l.trim().startsWith("#")) emptyList<Item>() else {
                val p = l.split(";").map { it.trim() }
                if (p.size < 4) emptyList<Item>() else {
                    val s = mins(p[1]); val e = mins(p[2])
                    val days = p[0].split(",").map { dayOf(it) }
                    if (days.any { it < 0 } || e <= s || p[3].isEmpty()) emptyList<Item>()
                    else days.map { repeated(Item(it, s, e, p[3], p.getOrElse(4) { "" }, p.getOrElse(5) { "" }, p.getOrElse(6) { "" }.lowercase().let { v -> v == "outra" || v == "outras" }), p.getOrElse(7) { "" }) }
                }
            }
        } catch (e: Exception) { emptyList<Item>() }
    }.distinct()
}
