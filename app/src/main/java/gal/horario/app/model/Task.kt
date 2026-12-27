package gal.horario.app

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
