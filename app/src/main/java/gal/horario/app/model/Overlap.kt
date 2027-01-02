package gal.horario.app

/** Sesións que se solapan no tempo, repartidas en carrís que non se pisan. */
data class OverlapGroup(val start: Int, val end: Int, val lanes: List<List<Item>>)

fun overlapGroups(day: List<Item>): List<OverlapGroup> {
    val out = mutableListOf<OverlapGroup>()
    var lanes = mutableListOf<MutableList<Item>>()
    var start = 0
    var end = -1
    fun close() { if (lanes.isNotEmpty()) out.add(OverlapGroup(start, end, lanes)) }
    day.sortedWith(compareBy({ it.start }, { it.end })).forEach { item ->
        if (item.start >= end) { close(); lanes = mutableListOf(); start = item.start }
        val free = lanes.firstOrNull { it.last().end <= item.start }
        if (free != null) free.add(item) else lanes.add(mutableListOf(item))
        end = maxOf(end, item.end)
    }
    close()
    return out
}

/** Onde vai unha sesión dentro da súa columna: carril `lane` de `lanes`. */
data class Placed(val item: Item, val lane: Int, val lanes: Int)

fun placements(day: List<Item>): List<Placed> = overlapGroups(day).flatMap { group ->
    group.lanes.flatMapIndexed { lane, list -> list.map { Placed(it, lane, group.lanes.size) } }
}
