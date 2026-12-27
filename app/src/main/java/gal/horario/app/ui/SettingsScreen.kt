package gal.horario.app

import android.Manifest
import android.app.DatePickerDialog
import android.app.NotificationManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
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
import java.util.Calendar

/** Axustes da app: tema, aspecto dos widgets, icono, copia de seguridade. */
class SettingsScreen(app: MainActivity) : Screen(app) {
    override fun render() {
        val v = view
        v.removeAllViews()
        v.addView(back(act.getString(R.string.settings), Nav.HOME), lp(-1, -2, b = 18))
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        col.addView(pill(act.getString(R.string.customize_link)) { app.customize.cScroll = 0; go(Nav.CUSTOMIZE) }, lp(-2, -2, b = 22))
        holidaysSection(col)
        notifySection(col)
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
        col.addView(styles(listOf(3, 2, 0), listOf(act.getString(R.string.system), "Nothing", "Lucent")), lp(-1, -2, b = 6))
        col.addView(styles(listOf(1, 4), listOf(act.getString(R.string.style_colors), act.getString(R.string.style_contrast))), lp(-1, -2, b = 6))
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

    private fun pickDate(title: Int, start: Calendar, ok: (Calendar) -> Unit) =
        DatePickerDialog(act, dlg, { _, y, m, d -> ok(Calendar.getInstance().apply { set(y, m, d) }) },
            start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH))
            .apply { setMessage(act.getString(title)) }.show()

    private fun saveHolidays(l: List<Period>) { Holidays.save(act, l); Refresh.all(act); render() }

    private fun holidaysSection(col: LinearLayout) {
        col.addView(sectionHead(act.getString(R.string.holidays_section)), lp(-1, -2, b = 8))
        val all = Holidays.all(act)
        all.forEach { p ->
            val dates = if (p.from == p.to) Holidays.format(p.from) else "${Holidays.format(p.from)} – ${Holidays.format(p.to)}"
            col.addView(pill("$dates   ✕") { saveHolidays(all - p) }, lp(-2, -2, b = 6))
        }
        col.addView(pill(act.getString(R.string.holidays_add)) {
            pickDate(R.string.holidays_from, Calendar.getInstance()) { a ->
                pickDate(R.string.holidays_to, a) { b ->
                    val x = Holidays.key(a); val y = Holidays.key(b)
                    saveHolidays(all + Period(minOf(x, y), maxOf(x, y)))
                }
            }
        }, lp(-2, -2, b = 6))
        col.addView(note(act.getString(R.string.holidays_note)), lp(-1, -2, b = 24))
    }

    private fun notifySection(col: LinearLayout) {
        col.addView(sectionHead(act.getString(R.string.notify_section)), lp(-1, -2, b = 6))
        val on = Settings.notify.get(act)
        col.addView(toggle(act.getString(R.string.notify_toggle), on) { v ->
            Settings.notify.set(act, v)
            if (v && Build.VERSION.SDK_INT >= 33 && act.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                act.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
            Refresh.all(act); render()
        })
        if (on) {
            val leads = listOf(5, 10, 15)
            col.addView(seg(leads.map { act.getString(R.string.notify_lead, it) }, leads.indexOf(Settings.notifyLead.get(act))) { i ->
                Settings.notifyLead.set(act, leads[i]); Refresh.all(act); render()
            }, lp(-1, -2, t = 6, b = 6))
            if (!(act.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).areNotificationsEnabled())
                col.addView(pill(act.getString(R.string.notify_blocked)) {
                    act.startActivity(Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, act.packageName))
                }, lp(-2, -2, b = 6))
        }
        val all = Profiles.all(act)
        if (all.size > 1) {
            col.addView(pill(act.getString(R.string.main_schedule, Profiles.name(act, Settings.mainId(act)))) {
                AlertDialog.Builder(act, dlg).setItems(all.map { it.second }.toTypedArray()) { _, i ->
                    Settings.mainSchedule.set(act, all[i].first); Refresh.all(act); render()
                }.show()
            }, lp(-2, -2, t = 4, b = 6))
        }
        // aforro de batería: só se o sistema pode frear a app e hai algo que frear
        val widgets = listOf(ClockWidget::class.java, ScheduleWidget::class.java, NextWidget::class.java)
            .any { AppWidgetManager.getInstance(act).getAppWidgetIds(ComponentName(act, it)).isNotEmpty() }
        val power = act.getSystemService(Context.POWER_SERVICE) as PowerManager
        if ((on || widgets) && !power.isIgnoringBatteryOptimizations(act.packageName)) {
            col.addView(note(act.getString(R.string.battery_note)), lp(-1, -2, t = 8, b = 6))
            col.addView(pill(act.getString(R.string.battery_button)) {
                try { act.startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                catch (e: Exception) { toast(act.getString(R.string.io_error)) }
            }, lp(-2, -2))
        }
        col.addView(View(act), lp(-1, dp(1), b = 20))
    }
}
