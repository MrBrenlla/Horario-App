package gal.horario.app

/**
 * Aplica un cambio a todas as sesións (`sessions`, dunha mesma materia) que caian nas datas dadas.
 * Substitúe o que houbese do mesmo tipo; anular e cambiar de aula exclúense. `type` null = quitar cambios.
 * Os exames van á parte: os cambios de horario non os tocan.
 */
fun bulkChange(existing: List<Change>, sessions: List<Item>, dates: Collection<Int>, type: Int?, value: String = ""): List<Change> {
    val targets = dates.flatMap { d -> sessions.filter { it.day == weekdayOf(d) && occursOn(it, d, ALWAYS) }.map { Change(d, it.start, 0, it.name) } }
    fun replaced(c: Change) = targets.any { it.date == c.date && it.start == c.start && it.name == c.name } &&
        (c.type == Change.EXAM) == (type == Change.EXAM) &&
        (type == null || c.type == type || c.type == Change.CANCEL || type == Change.CANCEL)
    val added = if (type == null) emptyList() else targets.map { it.copy(type = type, value = value) }
    return existing.filterNot { replaced(it) } + added
}

/** Franxas (día e hora) da materia que caen nalgunha das datas; se hai máis dunha, hai que preguntar cal. */
fun slotsOn(sessions: List<Item>, dates: Collection<Int>): List<Item> =
    sessions.filter { s -> dates.any { d -> s.day == weekdayOf(d) && occursOn(s, d, ALWAYS) } }
        .distinctBy { it.day to it.start }.sortedWith(compareBy({ it.day }, { it.start }))
