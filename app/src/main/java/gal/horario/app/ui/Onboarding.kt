package gal.horario.app

/** Guía do primeiro uso: crear, importar ou ver un exemplo. */
class Onboarding(app: MainActivity) : AppUi(app) {
    /** Só aparece unha vez, e nunca a quen xa ten algo gardado. */
    fun showIfFirstRun() {
        if (Settings.onboarded.get(act)) return
        Settings.onboarded.set(act, true)
        val empty = Profiles.all(act).singleOrNull()?.first ?: return
        if (Profiles.load(act, empty).isNotBlank()) return
        sheet(act.getString(R.string.welcome_title)) { col, close ->
            col.addView(note(act.getString(R.string.welcome_note)), lp(-1, -2, b = 14))
            fun option(title: Int, detail: Int, tap: () -> Unit) {
                val c = card { close(); tap() }
                c.addView(label(act.getString(title)))
                c.addView(note(act.getString(detail)))
                col.addView(c, lp(-1, -2, b = 10))
            }
            // o horario baleiro inicial substitúese polo que se cree
            option(R.string.welcome_create, R.string.welcome_create_note) { NewScheduleForm(app) { Profiles.delete(act, empty) }.show() }
            option(R.string.welcome_import, R.string.welcome_import_note) { openSchedule(empty); app.files.startImport() }
            option(R.string.welcome_example, R.string.welcome_example_note) { showExample(empty) }
            option(R.string.help_open, R.string.help_open_note) { Tutorial(app).show() }
        }
    }

    private fun showExample(id: String) {
        Profiles.rename(act, id, act.getString(R.string.example_name))
        Profiles.saveItems(act, id, SampleSchedule.items(act, Terms.of(act, id)))
        Refresh.all(act)
        openSchedule(id)
    }
}
