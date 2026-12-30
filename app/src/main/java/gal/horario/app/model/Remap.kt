package gal.horario.app

/** Ao editar unha materia, os seus cambios puntuais e tarefas teñen que ir con ela. `moves` = (antes, despois). */
fun remapChanges(changes: List<Change>, moves: List<Pair<Item, Item>>): List<Change> = changes.mapNotNull { c ->
    val move = moves.firstOrNull { (old, _) -> old.start == c.start && old.name == c.name && old.day == weekdayOf(c.date) }
    when {
        move == null -> c
        move.second.day != move.first.day -> null // o cambio era para unha data dese día
        else -> c.copy(start = move.second.start, name = move.second.name)
    }
}

/** As tarefas seguen á materia renomeada, salvo que aínda queden sesións co nome anterior. */
fun renameTasks(tasks: List<Task>, from: String, to: String, stillUsed: Boolean): List<Task> =
    if (stillUsed) tasks else tasks.map { if (it.subject == from) it.copy(subject = to) else it }

/** As sesións soltas seguen á materia renomeada ou movida de hora. */
fun remapExtras(extras: List<Extra>, moves: List<Pair<Item, Item>>, from: String, to: String, stillUsed: Boolean): List<Extra> =
    extras.map { e ->
        val move = if (!e.moved) null else moves.firstOrNull { (old, _) ->
            old.start == e.movedStart && old.name == e.name && old.day == weekdayOf(e.movedDate) }
        e.copy(name = if (!stillUsed && e.name == from) to else e.name, movedStart = move?.second?.start ?: e.movedStart)
    }
