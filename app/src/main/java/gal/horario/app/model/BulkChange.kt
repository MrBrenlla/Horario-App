package gal.horario.app

/**
 * Aplica un cambio a todas as sesións (`sessions`, dunha mesma materia) que caian nas datas dadas.
 * Substitúe o que houbese do mesmo tipo; anular e cambiar aula/exame exclúense. `type` null = quitar cambios.
 */
fun bulkChange(existing: List<Change>, sessions: List<Item>, dates: Collection<Int>, type: Int?, value: String = ""): List<Change> {
    val targets = dates.flatMap { d -> sessions.filter { it.day == weekdayOf(d) && occursOn(it, d, ALWAYS) }.map { Change(d, it.start, 0, it.name) } }
    fun replaced(c: Change) = targets.any { it.date == c.date && it.start == c.start && it.name == c.name } &&
        (type == null || c.type == type || c.type == Change.CANCEL || type == Change.CANCEL)
    val added = if (type == null) emptyList() else targets.map { it.copy(type = type, value = value) }
    return existing.filterNot { replaced(it) } + added
}
