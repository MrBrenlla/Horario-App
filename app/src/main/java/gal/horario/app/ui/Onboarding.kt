package gal.horario.app

/** Primeiro arranque: que é a app, para que se vai usar e crear o primeiro horario. Non se pode saltar. */
class Onboarding(app: MainActivity) : AppUi(app) {
    /** `empty` é o horario baleiro inicial, que se substitúe ou enche. */
    fun showIfFirstRun() {
        if (Settings.onboarded.get(act)) return
        val empty = Profiles.all(act).singleOrNull()?.first
        // quen xa ten datos non pasa polo arranque, só polas guías de cada pantalla
        if (empty == null || Profiles.load(act, empty).isNotBlank()) { Settings.onboarded.set(act, true); go(Nav.HOME); return }
        welcome(empty)
    }

    private fun welcome(empty: String) {
        sheet(act.getString(R.string.welcome_title), cancelable = false) { col, close ->
            col.addView(note(act.getString(R.string.welcome_note)).apply { textSize = 15f }, lp(-1, -2, b = 16))
            col.option(act.getString(R.string.welcome_start)) { close(); purpose(empty) }
        }
    }

    private fun purpose(empty: String) {
        sheet(act.getString(R.string.purpose_title), cancelable = false) { col, close ->
            fun choose(generic: Boolean) { close(); Profiles.setGeneric(act, empty, generic); start(empty) }
            col.option(act.getString(R.string.purpose_study), act.getString(R.string.purpose_study_note)) { choose(false) }
            col.option(act.getString(R.string.purpose_other), act.getString(R.string.purpose_other_note)) { choose(true) }
        }
    }

    private fun start(empty: String) {
        val words = Terms.of(act, empty)
        sheet(act.getString(R.string.start_title), cancelable = false) { col, close ->
            fun done() = Settings.onboarded.set(act, true)
            col.option(act.getString(R.string.welcome_create), act.getString(words.id(R.string.welcome_create_note))) {
                close()
                NewScheduleForm(app, generic = Profiles.isGeneric(act, empty), onCancel = { start(empty) },
                    onCreated = { Profiles.delete(act, empty); done() }).show()
            }
            col.option(act.getString(R.string.welcome_import), act.getString(R.string.welcome_import_note)) {
                close(); done(); openSchedule(empty); app.files.startImport()
            }
            col.option(act.getString(R.string.welcome_example), act.getString(R.string.welcome_example_note)) {
                close(); done(); showExample(empty)
            }
        }
    }

    private fun showExample(id: String) {
        Profiles.rename(act, id, act.getString(R.string.example_name))
        Profiles.saveItems(act, id, SampleSchedule.items(act, Terms.of(act, id)))
        Refresh.all(act)
        openSchedule(id)
    }
}
