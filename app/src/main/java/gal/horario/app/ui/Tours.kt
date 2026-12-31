package gal.horario.app

/**
 * Un paso da guía: resalta a vista con `tag`. Se `tap`, avánzase tocándoa (aprender facendo).
 * `teaches` é a pantalla que ensina a abrir: se xa se coñece, o paso sáltase.
 */
data class Step(val tag: String, val title: Int, val body: Int, val tap: Boolean = false, val teaches: Int? = null)

/** Guías de cada pantalla. Para engadir un paso: poñer o `tag` na vista e unha liña aquí. */
object Tours {
    fun of(screen: Int): List<Step> = when (screen) {
        Nav.HOME -> listOf(
            Step("new", R.string.tour_new_title, R.string.tour_new),
            Step("widget", R.string.tour_widget_title, R.string.tour_widget),
            Step("settings", R.string.tour_settings_title, R.string.tour_settings),
            Step("exams", R.string.sec_exams, R.string.tour_exams),
            Step("schedule", R.string.tour_schedule_title, R.string.tour_schedule, tap = true, teaches = Nav.EDITOR)
        )
        Nav.EDITOR -> listOf(
            Step("add", R.string.tour_add_title, R.string.tour_add),
            Step("session", R.string.tour_session_title, R.string.tour_session),
            Step("days", R.string.tour_days_title, R.string.tour_days),
            Step("mode", R.string.tour_mode_title, R.string.tour_mode),
            Step("pending", R.string.tour_pending_title, R.string.tour_pending),
            Step("options", R.string.tour_options_title, R.string.tour_options),
            Step("title", R.string.tour_back_title, R.string.tour_back)
        )
        Nav.OPTIONS -> listOf(
            Step("config", R.string.tour_config_title, R.string.tour_config),
            Step("files", R.string.tour_files_title, R.string.tour_files)
        )
        Nav.SETTINGS -> listOf(
            Step("look", R.string.tour_look_title, R.string.tour_look),
            Step("holidays", R.string.tour_holidays_title, R.string.tour_holidays),
            Step("notify", R.string.tour_notify_title, R.string.tour_notify),
            Step("help", R.string.tour_help_title, R.string.tour_help)
        )
        else -> emptyList()
    }
}
