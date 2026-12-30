package gal.horario.app

import android.Manifest
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.widget.*

/** Axustes › Avisos e horario principal. */
class NotifySection(app: MainActivity, private val render: () -> Unit) : AppUi(app) {
    fun addTo(col: LinearLayout) {
        col.addView(sectionHead(act.getString(R.string.notify_section)).apply { tag = "notify" }, lp(-1, -2, b = 6))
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
        col.addView(toggle(act.getString(R.string.mute_toggle), Settings.mute.get(act)) { v ->
            Settings.mute.set(act, v); Refresh.all(act); render()
        })
        if (Settings.mute.get(act) && !(act.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).isNotificationPolicyAccessGranted)
            col.addView(pill(act.getString(R.string.mute_permission)) {
                act.startActivity(Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }, lp(-2, -2, b = 6))
        val all = Profiles.all(act)
        if (all.size > 1) {
            col.addView(pill(act.getString(R.string.main_schedule, Profiles.name(act, Settings.mainId(act)))) {
                AlertDialog.Builder(act, dlg).setItems(all.map { it.second }.toTypedArray()) { _, i ->
                    Settings.mainSchedule.set(act, all[i].first); Refresh.all(act); render()
                }.show()
            }, lp(-2, -2, t = 4, b = 6))
        }
    }
}
