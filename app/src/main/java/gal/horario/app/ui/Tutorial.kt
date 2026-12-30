package gal.horario.app

/** Guía curta por pasos, coa linguaxe do horario aberto (ou do principal). */
class Tutorial(app: MainActivity) : AppUi(app) {
    private val pages = listOf(
        R.string.help_add_title to R.string.help_add, R.string.help_changes_title to R.string.help_changes,
        R.string.help_notes_title to R.string.help_notes, R.string.help_look_title to R.string.help_look,
        R.string.help_holidays_title to R.string.help_holidays, R.string.help_notify_title to R.string.help_notify
    )

    fun show(page: Int = 0) {
        val words = Terms.of(act, sid.ifEmpty { Settings.mainId(act) })
        val (title, body) = pages[page]
        sheet(act.getString(words.id(title))) { col, close ->
            col.addView(note(act.getString(R.string.help_step, page + 1, pages.size)), lp(-1, -2, b = 8))
            col.addView(note(act.getString(words.id(body))).apply { textSize = 15f; setTextColor(INK) }, lp(-1, -2, b = 18))
            fun button(text: Int, tap: () -> Unit) {
                val c = card { close(); tap() }
                c.addView(label(act.getString(text)))
                col.addView(c, lp(-1, -2, b = 8))
            }
            if (page < pages.lastIndex) button(R.string.next) { show(page + 1) }
            if (page > 0) button(R.string.previous) { show(page - 1) }
            button(R.string.close) {}
        }
    }
}
