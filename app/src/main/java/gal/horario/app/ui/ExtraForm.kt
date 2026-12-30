package gal.horario.app

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.widget.*

/**
 * Crear, editar ou mover unha sesión solta, coa mesma configuración ca unha materia.
 * `existing` edita; `movedFrom` (data e clase orixinais) move unha clase a outro momento.
 */
class ExtraForm(
    app: MainActivity, private val existing: Extra? = null, private val movedFrom: Pair<Int, Item>? = null,
    private val onSaved: () -> Unit
) : AppUi(app) {
    private val source = movedFrom?.second
    private val movedDate = existing?.movedDate ?: movedFrom?.first ?: 0
    private val movedStart = existing?.movedStart ?: source?.start ?: 0
    private var date = existing?.date ?: 0
    private var start = existing?.start ?: source?.start ?: 9 * 60
    private var end = existing?.end ?: source?.end ?: 10 * 60
    private var other = existing?.other ?: source?.other ?: false

    private fun field(hint: Int, value: String) = EditText(act).apply {
        this.hint = act.getString(hint); setSingleLine(); setTextColor(INK); setHintTextColor(MUT); setText(value)
    }

    private fun time(title: Int, current: () -> Int, set: (Int) -> Unit): Pair<TextView, () -> Unit> {
        lateinit var view: TextView
        val paint = { view.text = "${act.getString(title)}: ${fmtTime(current())}" }
        view = pill("") {
            TimePickerDialog(act, dlg, { _, h, m -> set(h * 60 + m); paint() }, current() / 60, current() % 60, true).show()
        }
        paint()
        return view to paint
    }

    private fun dateText() = if (date == 0) act.getString(R.string.pick_date) else Holidays.format(date)

    private fun dateButton(): TextView {
        lateinit var view: TextView
        view = pill(dateText()) {
            val holidays = Holidays.all(act)
            // só datas futuras, lectivas e de días que amosa o horario
            val usable = { d: Int -> d >= Holidays.dateIn(0) && weekdayOf(d) in days && holidays.none { d in it } }
            DateCalendar(app, listOfNotNull(date.takeIf { it != 0 }), R.string.ok, enabled = usable, single = true) { chosen ->
                date = chosen.firstOrNull() ?: 0
                view.text = dateText()
            }.show()
        }
        return view
    }

    fun show() {
        Colors.useColors(act, sid)
        val name = field(term(R.string.subject), existing?.name ?: source?.name ?: "")
        // unha clase movida conserva o nome: é o que permite devolvela ao seu sitio
        name.isEnabled = movedDate == 0
        val detail = field(term(R.string.details_hint), existing?.detail ?: source?.detail ?: "")
        val room = field(term(R.string.session_room_hint), existing?.room ?: source?.room ?: "")
        val colors = SubjectColorPicker(app)
        if (name.text.isNotEmpty()) colors.select(name.text.toString())
        val type = FrameLayout(act)
        fun drawType() {
            type.removeAllViews()
            val options = listOf(act.getString(term(R.string.type_class)), act.getString(term(R.string.type_other)))
            type.addView(seg(options, if (other) 1 else 0) { other = it == 1; drawType() })
        }
        drawType()
        val (startView, paintStart) = time(R.string.start, { start }) { start = it }
        val (endView, paintEnd) = time(R.string.end, { end }) { end = it }

        val box = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val subjects = items.distinctBy { it.name to it.detail }.sortedBy { it.name.lowercase() }
        if (existing == null && movedFrom == null && subjects.isNotEmpty()) {
            box.addView(note(act.getString(term(R.string.based_on))), lp(-1, -2, b = 4))
            val chips = LinearLayout(act)
            subjects.forEach { s ->
                chips.addView(pill(if (s.detail.isEmpty()) s.name else "${s.name} · ${s.detail}") {
                    name.setText(s.name); detail.setText(s.detail); room.setText(s.room); other = s.other
                    end = start + (s.end - s.start)
                    colors.select(s.name); drawType(); paintStart(); paintEnd()
                }, lp(-2, -2, r = 6))
            }
            box.addView(HorizontalScrollView(act).apply { addView(chips); isHorizontalScrollBarEnabled = false }, lp(-1, -2, b = 8))
        }
        box.addView(name); box.addView(detail); box.addView(room)
        box.addView(dateButton(), lp(-2, -2, t = 8, b = 8))
        box.addView(startView, lp(-2, -2, b = 8))
        box.addView(endView, lp(-2, -2, b = 8))
        box.addView(type, lp(-1, -2, b = 8))
        box.addView(colors.view)
        applyFont(box)

        val title = when {
            movedFrom != null -> R.string.move_title
            existing != null -> R.string.edit_extra
            else -> R.string.extra_title
        }
        val builder = AlertDialog.Builder(act, dlg).setTitle(act.getString(title)).setView(ScrollView(act).apply { addView(box) })
            .setPositiveButton(act.getString(R.string.save), null).setNegativeButton(act.getString(R.string.cancel), null)
        if (existing != null) builder.setNeutralButton(act.getString(R.string.delete)) { _, _ ->
            confirm(R.string.confirm_delete, existing.name, R.string.delete, {}) { Extras.remove(act, sid, existing); done() }
        }
        val dialog = builder.create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            fun clean(e: EditText) = e.text.toString().trim().replace(";", ",")
            when {
                clean(name).isEmpty() -> toast(act.getString(term(R.string.need_name)))
                date == 0 -> toast(act.getString(R.string.no_date_selected))
                end <= start -> toast(act.getString(R.string.end_before_start))
                else -> {
                    Extras.put(act, sid, existing,
                        Extra(date, start, end, clean(name), clean(room), clean(detail), other, movedDate, movedStart))
                    colors.save(clean(name))
                    dialog.dismiss(); done()
                }
            }
        }
    }

    private fun done() { Refresh.all(act); onSaved() }
}
