package gal.horario.app

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

/** Axustes da app: tema, aspecto dos widgets, icono, copia de seguridade. */
class SettingsScreen(app: MainActivity) : Screen(app) {
    override fun render() {
        val v = view
        v.removeAllViews()
        v.addView(back(act.getString(R.string.settings), Nav.HOME), lp(-1, -2, b = 18))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        col.addView(pill(act.getString(R.string.customize_link)) { app.customize.cScroll = 0; go(Nav.CUSTOMIZE) }, lp(-2, -2, b = 22))
        HolidaysSection(app, ::render).addTo(col)
        NotifySection(app, ::render).addTo(col)
        BatterySection(app, ::render).addTo(col)
        col.addView(View(act), lp(-1, dp(1), b = 20))
        col.addView(sectionHead(act.getString(R.string.theme_section)), lp(-1, -2, b = 8))
        col.addView(seg(listOf(act.getString(R.string.system), act.getString(R.string.theme_light), act.getString(R.string.theme_dark)), Settings.theme.get(act)) { i ->
            Settings.theme.set(act, i); MainActivity.reopen = 3; Refresh.all(act); act.recreate()
        }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.theme_note)), lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(R.string.style_section)), lp(-1, -2, b = 8))
        // dúas filas: cinco opcións nunha soa non caben
        fun styles(ids: List<Int>, names: List<String>) = seg(names, ids.indexOf(Settings.look(act))) { i ->
            Settings.style.set(act, ids[i]); Fonts.reload(act); Refresh.all(act); MainActivity.reopen = Nav.SETTINGS; act.recreate()
        }
        col.addView(styles(listOf(Style.SYSTEM, Style.NOTHING, Style.LUCENT), listOf(act.getString(R.string.system), "Nothing", "Lucent")), lp(-1, -2, b = 6))
        col.addView(styles(listOf(Style.COLORS, Style.CONTRAST), listOf(act.getString(R.string.style_colors), act.getString(R.string.style_contrast))), lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.style_note)), lp(-1, -2, b = 24))
        col.addView(sectionHead(act.getString(R.string.icon_section)), lp(-1, -2, b = 8))
        col.addView(seg(listOf(act.getString(R.string.icon_fixed), act.getString(R.string.icon_theme)), if (Settings.iconAuto.get(act)) 1 else 0) { i ->
            Settings.iconAuto.set(act, i == 1); Icon.sync(act); render()
        }, lp(-1, -2, b = 6))
        col.addView(note(act.getString(R.string.icon_note)))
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
}
