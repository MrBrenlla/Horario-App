package gal.horario.app

import android.content.Context

/** As [Rule] dun horario: xuntan festivos, cambios puntuais e tarefas. */
class Rules(c: Context, sid: String) {
    private val changes = Changes.all(c, sid)
    private val tasks = Tasks.all(c, sid)
    private val holiday = Holidays.checker(c)
    private val extras = Extras.all(c, sid)
    private val period = SchedulePeriod.get(c, sid)

    /** As sesións semanais máis as soltas dos próximos `horizon` días. */
    fun withExtras(items: List<Item>, horizon: Int = 120): List<Item> {
        val last = Holidays.dateIn(horizon)
        return items + extras.filter { it.date in Holidays.dateIn(0)..last }.map { it.toItem() }
    }

    /** Só cambios e sesións soltas (para as vistas semanais). */
    val changed: Rule = { k, i ->
        val date = Holidays.dateIn(k)
        if (occursOn(i, date, ALWAYS)) applyChanges(i, date, changes) else null
    }

    /** Festivos, inicio e fin e cambios, sen as notas. */
    val scheduled: Rule = { k, i -> if (holiday(k) || !occursOn(i, Holidays.dateIn(k), period)) null else changed(k, i) }

    /** O que vai pasar de verdade, coa primeira nota pendente. */
    val upcoming: Rule = { k, i -> scheduled(k, i)?.let { addTask(it, tasks) } }

    /** A semana que vén vista desde hoxe (`dow`), cos cambios aplicados. */
    fun week(items: List<Item>, dow: Int) = items.mapNotNull { changed((it.day - dow + 7) % 7, it) }
}
