package gal.horario.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

/** Axustes globais da app e dos widgets. Para engadir un: unha liña `val` aquí e usalo con `.get(ctx)` / `.set(ctx, v)`. */
object Settings {
    /** Aspecto dos widgets: 0 = Lucent (translúcido), 1 = Cores (opaco), 2 = Nothing (plano, letra de puntos). */
    val style = Pref("style2", 2)
    /** Tema: 0 = sistema, 1 = claro, 2 = escuro. */
    val theme = Pref("theme", 0)
    val iconAuto = Pref("iconAuto", false)
    val iconState = Pref("iconState", 0)

    // ----- personalización (Axustes › Personalizar) -----
    val fontMain = Pref("fontMain", "geist")
    val fontNum = Pref("fontNum", "dot")
    val customFontName = Pref("fontCustomName", "")
    val accent = Pref("accent", Color.parseColor("#D71921"))
    /** Esquinas dos widgets en %, ou -1 para o valor de cada aspecto. */
    val radius = Pref("radius", -1)
    /** Cor de fondo do aspecto Nothing (0 = automática segundo o tema). */
    val bgColor = Pref("bgColor", 0)
    val bgAlpha = Pref("bgAlpha", 100)
    /** Forma do reloxo: 0 anel aberto, 1 círculo, 2 semicírculo, 3 liña (só aspecto Nothing). */
    val clockShape = Pref("clockShape", 0)
    /** Marcas do reloxo no aspecto Nothing: 0 puntos, 1 raias, 2 arcos. */
    val clockMarks = Pref("clockMarks", 0)
    val showNext = Pref("showNext", true)
    val showRoom = Pref("showRoom", true)
    val showDetail = Pref("showDetail", true)
    val showRefresh = Pref("showRefresh", true)
    val cellScale = Pref("cellScale", 100)

    private val customizable: List<Pref<*>> = listOf(fontMain, fontNum, accent, radius, bgColor, bgAlpha,
        clockShape, clockMarks, showNext, showRoom, showDetail, showRefresh, cellScale)

    fun resetCustom(c: Context) { customizable.forEach { it.reset(c) } }

    fun isNight(c: Context): Boolean = when (theme.get(c)) {
        1 -> false
        2 -> true
        else -> (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }
}
