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
import java.util.Calendar

/** Base con acceso ao estado compartido da app (horario aberto, sesións, día) e á navegación. */
open class AppUi(protected val app: MainActivity) : UiBase(app) {
    protected var sid: String
        get() = app.sid
        set(v) { app.sid = v }
    protected var items: MutableList<Item>
        get() = app.items
        set(v) { app.items = v }
    protected var day: Int
        get() = app.day
        set(v) { app.day = v }
    /** Días do horario aberto (5 ou 7). */
    protected val days: List<Int> get() = Profiles.days(act, sid)
    /** Texto segundo a linguaxe do horario aberto. */
    protected fun term(res: Int) = Terms.of(act, sid).id(res)
    protected fun go(s: Int) = app.go(s)
    protected fun openSchedule(id: String) = app.openSchedule(id)
    /** Garda `items` no horario aberto, actualiza widgets e redebuxa o editor. */
    protected fun commit() = app.commit()
}

/** Unha pantalla completa: ten a súa vista raíz e un `render()` que a enche. */
abstract class Screen(app: MainActivity) : AppUi(app) {
    val view: LinearLayout = screenView()
    abstract fun render()

    protected fun back(t: String, to: Int) = TextView(act).apply {
        text = "‹  $t"; textSize = 26f; setTextColor(INK); typeface = Fonts.title; setOnClickListener { go(to) }
    }
}
