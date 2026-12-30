package gal.horario.app

/** Algo puntual que está por vir. */
sealed class AgendaEntry(val date: Int, val start: Int) {
    class Changed(val change: Change) : AgendaEntry(change.date, change.start)
    class Added(val extra: Extra) : AgendaEntry(extra.date, extra.start)
}

/** Cambios e sesións soltas desde `today`, por orde. */
fun agenda(changes: List<Change>, extras: List<Extra>, today: Int): List<AgendaEntry> =
    // o oco que deixa unha clase movida xa se ve na propia sesión movida
    (changes.filterNot { c -> extras.any { it.moved && it.cancellation() == c } }.map { AgendaEntry.Changed(it) } +
        extras.map { AgendaEntry.Added(it) })
        .filter { it.date >= today }.sortedWith(compareBy({ it.date }, { it.start }))
