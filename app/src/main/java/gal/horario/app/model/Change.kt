package gal.horario.app

/** Cambio puntual dunha sesión nunha data (aaaammdd); a sesión identifícase por hora e materia. */
data class Change(val date: Int, val start: Int, val type: Int, val name: String, val value: String = "") {
    fun encode() = "$date;$start;$type;$name;$value"

    companion object {
        const val CANCEL = 0
        const val ROOM = 1
        const val EXAM = 2

        fun decode(l: String): Change? {
            val p = l.split(";", limit = 5)
            if (p.size < 5) return null
            return Change(p[0].toIntOrNull() ?: return null, p[1].toIntOrNull() ?: return null, p[2].toIntOrNull() ?: return null, p[3], p[4])
        }
    }
}

/** A sesión tal como queda nesa data; null se non hai clase. */
fun applyChanges(item: Item, date: Int, changes: List<Change>): Item? =
    changes.filter { it.date == date && it.start == item.start && it.name == item.name }.fold(item as Item?) { i, c ->
        when (c.type) {
            Change.CANCEL -> null
            Change.ROOM -> i?.copy(room = c.value)
            else -> i?.copy(note = c.value)
        }
    }

/** Tarefa pendente dunha materia. */
data class Task(val subject: String, val text: String) {
    fun encode() = "$subject;$text"

    companion object {
        fun decode(l: String) = l.split(";", limit = 2).let { if (it.size == 2) Task(it[0], it[1]) else null }
    }
}

/** Engade á nota a primeira tarefa pendente da materia. */
fun addTask(item: Item, tasks: List<Task>): Item {
    val t = tasks.firstOrNull { it.subject == item.name } ?: return item
    return item.copy(note = listOf(item.note, "• ${t.text}").filter { it.isNotEmpty() }.joinToString(" · "))
}
