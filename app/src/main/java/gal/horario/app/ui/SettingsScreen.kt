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

/** Axustes da app: tema, aspecto dos widgets, icono, copia de seguridade. */
class SettingsScreen(app: MainActivity) : Screen(app) {
    override fun render() {
        val v = view
        v.removeAllViews()
        v.addView(back("Axustes", Nav.HOME), lp(-1, -2, b = 18))
        v.addView(pill("Personalizar: letras, cores, formas do reloxo ›") { app.customize.cScroll = 0; go(Nav.CUSTOMIZE) }, lp(-2, -2, b = 22))
        v.addView(sectionHead("Tema da app e dos widgets"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Sistema", "Claro", "Escuro"), Settings.theme.get(act)) { i ->
            Settings.theme.set(act, i); MainActivity.reopen = 3; Refresh.all(act); act.recreate()
        }, lp(-1, -2, b = 6))
        v.addView(note("«Sistema» segue o modo claro ou escuro do teléfono."), lp(-1, -2, b = 24))
        v.addView(sectionHead("Aspecto dos widgets"), lp(-1, -2, b = 8))
        val styleIds = listOf(2, 0, 1)
        v.addView(seg(listOf("Nothing", "Lucent", "Cores"), styleIds.indexOf(Settings.style.get(act))) { i ->
            Settings.style.set(act, styleIds[i]); Refresh.all(act); render()
        }, lp(-1, -2, b = 6))
        v.addView(note("Nothing: fondo plano e letra de puntos, como os widgets de Nothing OS 5.0. Lucent: translúcido. Cores: opaco, con cores fortes por materia."), lp(-1, -2, b = 24))
        v.addView(sectionHead("Icono da app"), lp(-1, -2, b = 8))
        v.addView(seg(listOf("Fixo", "Segundo o tema"), if (Settings.iconAuto.get(act)) 1 else 0) { i ->
            Settings.iconAuto.set(act, i == 1); Icon.sync(act); render()
        }, lp(-1, -2, b = 6))
        v.addView(note("O icono pasa á versión clara ou escura segundo o tema. Nalgúns lanzadores, ao cambialo pode desaparecer o atallo da pantalla principal e hai que volver poñelo. Actualízase ao abrir a app ou cando se refresca un widget."))
        v.addView(sectionHead("Copia de seguridade"), lp(-1, -2, t = 24, b = 8))
        val bk = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
        bk.addView(pill("Exportar todos os horarios") {
            app.files.startBackupExport()
        }, lp(-2, -2, r = 6))
        bk.addView(pill("Importar copia") {
            app.files.startBackupImport()
        })
        v.addView(bk, lp(-1, -2, b = 6))
        v.addView(note("Garda todos os horarios, os días e as cores das materias nun só ficheiro."))
        applyFont(v)
    }
}
