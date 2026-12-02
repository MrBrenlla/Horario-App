package gal.horario.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.*

/** Pantalla que sae ao colocar (ou reconfigurar) un widget: escolle que horario mostra. */
class ConfigActivity : Activity() {
    override fun onCreate(s: Bundle?) {
        val night = Data.isNight(this)
        setTheme(if (night) android.R.style.Theme_DeviceDefault_NoActionBar else android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        super.onCreate(s)
        setResult(RESULT_CANCELED)
        val wid = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (wid == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        Fonts.init(this)
        val ink = Color.parseColor(if (night) "#F5F5F3" else "#131316")
        val mut = Color.parseColor(if (night) "#9C9CA4" else "#66666E")
        val card = Color.parseColor(if (night) "#1E1E22" else "#FFFFFF")
        val bg = Color.parseColor(if (night) "#141416" else "#ECECEA")
        if (!night) window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = bg; window.navigationBarColor = bg
        val d = resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()
        fun lp(b: Int) = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(b)) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; fitsSystemWindows = true; setBackgroundColor(bg)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        root.addView(TextView(this).apply { text = "Que horario mostra este widget?"; textSize = 26f; setTextColor(ink); typeface = Fonts.bold }, lp(6))
        root.addView(TextView(this).apply {
            text = "Toca un horario. En Android 12 ou superior podes cambialo despois mantendo premido o widget."
            textSize = 13f; setTextColor(mut); typeface = Fonts.regular
        }, lp(16))
        val current = Data.widgetSchedule(this, wid)
        Data.profiles(this).forEach { (id, name) ->
            val c = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply { setColor(card); cornerRadius = dp(24).toFloat() }
                setPadding(dp(20), dp(18), dp(20), dp(18))
                setOnClickListener { pick(wid, id) }
            }
            c.addView(TextView(this).apply {
                text = if (id == current) "✓  $name" else name; textSize = 20f; setTextColor(ink); typeface = Fonts.bold
            })
            c.addView(TextView(this).apply { text = Data.summary(this@ConfigActivity, id); textSize = 13f; setTextColor(mut); typeface = Fonts.regular })
            root.addView(c, lp(10))
        }
        setContentView(ScrollView(this).apply { setBackgroundColor(bg); addView(root); isFillViewport = true })
    }

    private fun pick(wid: Int, id: String) {
        Data.setWidgetSchedule(this, wid, id)
        val m = AppWidgetManager.getInstance(this)
        val kind = if (m.getAppWidgetInfo(wid)?.provider?.className == ScheduleWidget::class.java.name) 1 else 0
        Refresh.update(this, m, wid, kind)
        Refresh.schedule(this)
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid))
        finish()
    }
}
