package gal.horario.app

import android.widget.*

/** Creación dun horario con todas as súas opcións; só o nome é obrigatorio. */
class NewScheduleForm(
    app: MainActivity, generic: Boolean = false, private val onCancel: () -> Unit = {},
    private val onCreated: (String) -> Unit = {}
) : AppUi(app) {
    private var draft = ScheduleConfig(generic = generic)

    fun show() {
        sheet(act.getString(R.string.new_schedule_title), onCancel = onCancel) { col, close ->
            val name = EditText(act).apply {
                hint = act.getString(R.string.name); setSingleLine(); setTextColor(INK); setHintTextColor(MUT)
                background = round(CARD, 16); setPadding(dp(16), dp(12), dp(16), dp(12))
            }
            val fields = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
            fun draw() {
                fields.removeAllViews()
                ScheduleFields(app, draft, isMain = false) { draft = it; draw() }.addTo(fields)
                applyFont(fields)
            }
            draw()
            col.addView(name, lp(-1, -2, b = 24))
            col.addView(fields)
            val save = card {
                val text = name.text.toString().trim()
                if (text.isEmpty()) toast(act.getString(R.string.need_schedule_name)) else { close(); create(text) }
            }
            save.addView(label(act.getString(R.string.create)).apply { setTextColor(RED) })
            col.addView(save, lp(-1, -2, b = 8))
        }
    }

    private fun create(name: String) {
        val id = Profiles.add(act, name, null)
        Profiles.configure(act, id, draft)
        onCreated(id)
        Refresh.all(act)
        openSchedule(id)
    }
}
