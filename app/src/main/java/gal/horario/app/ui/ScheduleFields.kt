package gal.horario.app

import android.view.Gravity
import android.widget.*

/**
 * Controis das opcións dun horario, compartidos por «Opcións» e polo horario novo.
 * Non garda nada: cada cambio devólvese en `onChange` e quen o chama volve debuxar.
 */
class ScheduleFields(
    app: MainActivity, private val config: ScheduleConfig, private val isMain: Boolean,
    private val onChange: (ScheduleConfig) -> Unit
) : AppUi(app) {
    private val words = Terms(config.generic)

    fun addTo(col: LinearLayout) {
        addDays(col)
        addPeriod(col)
        addVocabulary(col)
        addMain(col)
    }

    private fun LinearLayout.head(title: Int) = addView(sectionHead(act.getString(title)), lp(-1, -2, b = 8))
    private fun LinearLayout.hint(text: Int) = addView(note(act.getString(text)), lp(-1, -2, b = 24))

    private fun addDays(col: LinearLayout) {
        col.head(R.string.days_section)
        val chips = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        act.resources.getStringArray(R.array.days_short).forEachIndexed { d, n ->
            val on = d in config.days
            chips.addView(TextView(act).apply {
                text = n; gravity = Gravity.CENTER; textSize = 13f; typeface = Fonts.bold
                setTextColor(if (on) DARK else INK); background = round(if (on) INK else CARD, 20)
                setPadding(0, dp(11), 0, dp(11))
                setOnClickListener {
                    if (on && config.days.size == 1) toast(act.getString(R.string.need_day))
                    else onChange(config.copy(days = if (on) config.days - d else config.days + d))
                }
            }, lp(0, -2, l = if (d == 0) 0 else 4, wt = 1f))
        }
        col.addView(chips, lp(-1, -2, b = 6))
        col.hint(words.id(R.string.days_note))
    }

    private fun addPeriod(col: LinearLayout) {
        val p = config.period
        col.head(R.string.period_section)
        val row = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(bound(R.string.period_from, p.from, ALWAYS.from) { setPeriod(Period(it, maxOf(it, p.to))) }, lp(-2, -2, r = 6))
        row.addView(bound(R.string.period_to, p.to, ALWAYS.to) { setPeriod(Period(minOf(it, p.from), it)) })
        col.addView(row, lp(-1, -2, b = 6))
        if (p != ALWAYS) col.addView(pill(act.getString(R.string.period_clear)) { setPeriod(ALWAYS) }, lp(-2, -2, b = 6))
        col.hint(R.string.period_note)
    }

    private fun setPeriod(p: Period) = onChange(config.copy(period = p))

    private fun bound(label: Int, value: Int, unset: Int, pick: (Int) -> Unit) =
        pill(act.getString(label, if (value == unset) "—" else Holidays.format(value))) {
            DateCalendar(app, listOfNotNull(value.takeIf { it != unset }), R.string.ok, single = true) { chosen ->
                chosen.firstOrNull()?.let(pick)
            }.show()
        }

    private fun addVocabulary(col: LinearLayout) {
        col.head(R.string.vocabulary_section)
        val options = listOf(act.getString(R.string.vocabulary_education), act.getString(R.string.vocabulary_generic))
        col.addView(seg(options, if (config.generic) 1 else 0) { onChange(config.copy(generic = it == 1)) }, lp(-1, -2, b = 6))
        col.hint(R.string.vocabulary_note)
    }

    /** O principal só se pode cambiar marcando outro, así sempre hai un. */
    private fun addMain(col: LinearLayout) {
        if (isMain) { col.hint(R.string.main_is); return }
        col.addView(toggle(act.getString(R.string.main_toggle), config.main) { onChange(config.copy(main = it)) }, lp(-1, -2, b = 24))
    }
}
