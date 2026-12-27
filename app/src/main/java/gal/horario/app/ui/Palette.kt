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

    /** Os aspectos Sistema, Alto contraste e Cores cambian tamén as cores da app; Nothing e Lucent quedan coas de arriba. */
    private fun followStyle(c: Context) {
        val look = Settings.look(c)
        fun col(light: String, dark: String) = Color.parseColor(if (night) dark else light)
        if (look == Style.SYSTEM || look == Style.CONTRAST) {
            Look.configure(c, Profiles.defaultId(c))
            BG = Look.NBG; INK = Look.INK; MUT = Look.MUT; RED = Look.RED; DARK = BG
            CARD = mix(BG, INK, 0.07f); CARD2 = mix(BG, INK, 0.14f); ACT = mix(BG, INK, 0.22f)
        } else if (look == Style.COLORS) {
            BG = col("#EEF0FA", "#1D2137"); CARD = col("#FFFFFF", "#2A3052"); CARD2 = col("#DFE2F2", "#363C63"); ACT = col("#C9CEE8", "#49507D")
            INK = col("#1D2137", "#F4F0EA"); MUT = col("#5A6085", "#A4AAC8"); DARK = col("#FFFFFF", "#1D2137")
        }
    }

    fun init(c: Context) {
        night = Settings.isNight(c)
        RED = Settings.accent.get(c)
        if (night) {
            INK = Color.parseColor("#F5F5F3"); MUT = Color.parseColor("#9C9CA4"); CARD = Color.parseColor("#1E1E22")
            CARD2 = Color.parseColor("#2B2B31"); DARK = Color.parseColor("#0F0F11"); BG = Color.parseColor("#141416"); ACT = Color.parseColor("#3A3A42")
        } else {
            INK = Color.parseColor("#131316"); MUT = Color.parseColor("#66666E"); CARD = Color.parseColor("#FFFFFF")
            CARD2 = Color.parseColor("#E6E6E3"); DARK = Color.parseColor("#F5F5F3"); BG = Color.parseColor("#ECECEA"); ACT = Color.parseColor("#D3D3CF")
        }
        followStyle(c)
    }
}
