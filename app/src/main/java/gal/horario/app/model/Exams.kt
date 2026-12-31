package gal.horario.app

/** Un exame (ou proba) dun horario. */
data class Exam(val scheduleId: String, val change: Change)

/** Exames de todos os horarios desde `today`, por orde. */
fun upcomingExams(bySchedule: List<Pair<String, List<Change>>>, today: Int): List<Exam> =
    bySchedule.flatMap { (id, changes) -> changes.filter { it.type == Change.EXAM && it.date >= today }.map { Exam(id, it) } }
        .sortedWith(compareBy({ it.change.date }, { it.change.start }))

fun daysUntil(today: Int, date: Int) = datesBetween(today, date).size - 1
