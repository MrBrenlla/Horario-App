package gal.horario.app

import android.view.View
import android.widget.*

/** Axustes da app: tema, aspecto dos widgets, icono, copia de seguridade. */
class SettingsScreen(app: MainActivity) : Screen(app) {
    override fun render() {
        val v = view
        v.removeAllViews()
        v.addView(back(act.getString(R.string.settings), Nav.HOME), lp(-1, -2, b = 18))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        col.addView(sectionHead(act.getString(R.string.appearance_section)), lp(-1, -2, b = 8))
        col.addView(pill(act.getString(R.string.customize_link)) { app.customize.cScroll = 0; go(Nav.CUSTOMIZE) }.apply { tag = "look" }, lp(-2, -2, b = 22))
        holidays.addTo(col)
        NotifySection(app, ::render).addTo(col)
        BatterySection(app, ::render).addTo(col)
        col.addView(View(act), lp(-1, dp(1), b = 20))
        col.addView(sectionHead(act.getString(R.string.theme_section)), lp(-1, -2, b = 8))
        col.addView(seg(listOf(act.getString(R.string.system), act.getString(R.string.theme_light), act.getString(R.string.theme_dark)), Settings.theme.get(act)) { i ->
            Settings.theme.set(act, i); MainActivity.reopen = Nav.SETTINGS; Refresh.all(act); act.recreate()
        }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.theme_note)), lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(R.string.icon_section)), lp(-1, -2, b = 8))
        col.addView(seg(listOf(act.getString(R.string.icon_fixed), act.getString(R.string.icon_theme)), if (Settings.iconAuto.get(act)) 1 else 0) { i ->
            Settings.iconAuto.set(act, i == 1); Icon.sync(act); render()
        }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.icon_note)))
        col.addView(sectionHead(act.getString(R.string.help_section)), lp(-1, -2, t = 24, b = 8))
        col.addView(pill(act.getString(R.string.help_open)) { app.guide.restart() }.apply { tag = "help" }, lp(-2, -2))
        col.addView(sectionHead(act.getString(R.string.backup_section)), lp(-1, -2, t = 24, b = 8))
        val bk = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        bk.addView(pill(act.getString(R.string.backup_export)) {
            app.files.startBackupExport()
        }, lp(-2, -2, r = 6))
        bk.addView(pill(act.getString(R.string.backup_import)) {
            app.files.startBackupImport()
        })
        col.addView(bk, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.backup_note)))
        val sv = ScrollView(act).apply { addView(col); isVerticalScrollBarEnabled = false }
        val y = scroll?.scrollY ?: 0
        scroll = sv; sv.post { sv.scrollTo(0, y) }
        v.addView(sv, lp(-1, 0, wt = 1f))
        applyFont(v)
    }

    private var scroll: ScrollView? = null
    private val holidays by lazy { HolidaysSection(app, ::render) }
}
