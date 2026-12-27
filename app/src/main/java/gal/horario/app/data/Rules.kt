package gal.horario.app

import android.content.Context

/** As [Rule] dun horario: xuntan festivos, cambios puntuais e tarefas. */
class Rules(c: Context, sid: String) {
    private val changes = Changes.all(c, sid)
    private val tasks = Tasks.all(c, sid)
    private val holiday = Holidays.checker(c)

    /** Só os cambios puntuais (para as vistas semanais). */
    val changed: Rule = { k, i -> applyChanges(i, Holidays.dateIn(k), changes) }

    /** Festivos e cambios, sen as notas. */
    val scheduled: Rule = { k, i -> if (holiday(k)) null else changed(k, i) }

    /** O que vai pasar de verdade, coa primeira nota pendente. */
    val upcoming: Rule = { k, i -> scheduled(k, i)?.let { addTask(it, tasks) } }

    /** A semana que vén vista desde hoxe (`dow`), cos cambios aplicados. */
    fun week(items: List<Item>, dow: Int) = items.mapNotNull { changed((it.day - dow + 7) % 7, it) }
}
