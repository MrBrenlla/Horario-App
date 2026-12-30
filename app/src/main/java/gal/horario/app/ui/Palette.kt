package gal.horario.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.widget.*

/** Cores da app segundo o tema (claro/escuro). `init` chámase ao crear cada Activity. */
object Palette {
    var INK = 0
    var MUT = 0
    var CARD = 0
    var CARD2 = 0
    var DARK = 0
    var BG = 0
    var ACT = 0
    var RED = 0
    var night = true

    /** Tema dos diálogos (escuro ou claro). */
    val dlg: Int get() = if (night) AlertDialog.THEME_DEVICE_DEFAULT_DARK else AlertDialog.THEME_DEVICE_DEFAULT_LIGHT

    /** A app usa as mesmas cores ca os widgets. */
    fun init(c: Context) {
        Look.configure(c, Profiles.defaultId(c))
        night = Look.dark
        BG = Look.NBG; INK = Look.INK; MUT = Look.MUT; RED = Look.RED; DARK = BG
        CARD = mix(BG, INK, 0.06f); CARD2 = mix(BG, INK, 0.13f); ACT = mix(BG, INK, 0.2f)
    }
}
