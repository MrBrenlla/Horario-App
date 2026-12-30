package gal.horario.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

/** Axustes globais da app e dos widgets. Para engadir un: unha liña `val` aquí e usalo con `.get(ctx)` / `.set(ctx, v)`. */
object Settings {
    /** Aspecto dos widgets: 0 = Lucent (translúcido), 1 = Cores (opaco), 2 = Nothing (plano, letra de puntos),
     *  3 = Sistema (Material You), 4 = Alto contraste. Ler sempre con `look(ctx)`, que escolle o valor inicial. */
    val style = Pref("style2", Style.NOTHING)
    /** Tema: 0 = sistema, 1 = claro, 2 = escuro. */
    val theme = Pref("theme", 0)
    /** Xa se amosou a guía do primeiro uso. */
    val onboarded = Pref("onboarded", false)
    /** Pantallas coa guía xa rematada (índices de Nav separados por comas). */
    val seenTours = Pref("seenTours", "")
    val iconAuto = Pref("iconAuto", false)
    val iconState = Pref("iconState", 0)

    // ----- personalización (Axustes › Personalizar) -----
    val fontMain = Pref("fontMain", "geist")
    val fontNum = Pref("fontNum", "dot")
    val customFontName = Pref("fontCustomName", "")
    val accent = Pref("accent", 0) // 0 = automático (ver ThemeColors)
    /** Esquinas dos widgets en %, ou -1 para o valor de cada aspecto. */
    val radius = Pref("radius", -1)
    /** Cor de fondo do aspecto Nothing (0 = automática segundo o tema). */
    val bgColor = Pref("bgColor", 0)
    val bgAlpha = Pref("bgAlpha", 100)
    /** Forma do reloxo: 0 anel aberto, 1 círculo, 2 semicírculo, 3 liña (só aspecto Nothing). */
    val clockShape = Pref("clockShape", 0)
    /** Marcas do reloxo no aspecto Nothing: 0 puntos, 1 raias, 2 arcos. */
    val clockMarks = Pref("clockMarks", -1)
    val showNext = Pref("showNext", true)
    val showRoom = Pref("showRoom", true)
    val showDetail = Pref("showDetail", true)
    val showRefresh = Pref("showRefresh", true)
    val cellScale = Pref("cellScale", 100)

    // ----- avisos -----
    val notify = Pref("notify", false)
    val mute = Pref("mute", false)
    /** Se o silencio actual o puxo a app (para non quitar un que puxese a persoa). */
    val muted = Pref("muted", false)
    val notifyLead = Pref("notifyLead", 5)
    /** Último aviso amosado (horario, data e hora), para non repetilo nin perder un pendente. */
    val lastNotified = Pref("lastNotified", "")
    /** Horario dos avisos e da tarxeta de inicio ("" = o predeterminado). */
    val mainSchedule = Pref("mainSchedule", "")
    fun mainId(c: Context): String = mainSchedule.get(c).let { id -> if (Profiles.all(c).any { it.first == id }) id else Profiles.defaultId(c) }

    private val customizable: List<Pref<*>> = listOf(fontMain, fontNum, accent, radius, bgColor, bgAlpha,
        clockShape, clockMarks, showNext, showRoom, showDetail, showRefresh, cellScale)

    /** Aspecto actual. A primeira vez: Nothing en móbiles Nothing (e en instalacións que xa existían), Sistema no resto. */
    fun look(c: Context): Int {
        if (!Prefs.sp(c).contains("style2")) {
            val info = c.packageManager.getPackageInfo(c.packageName, 0)
            val keep = android.os.Build.MANUFACTURER.equals("Nothing", true) || info.lastUpdateTime > info.firstInstallTime
            style.set(c, if (keep) Style.NOTHING else Style.SYSTEM)
        }
        return style.get(c)
    }

    /** Letra en uso. Se non se escolleu ningunha: co aspecto Sistema a do teléfono; co Nothing, a oficial se está. */
    fun font(c: Context, pref: Pref<String>, key: String): String {
        val look = look(c)
        if (Prefs.sp(c).contains(key)) return pref.get(c)
        return when (look) {
            Style.SYSTEM, Style.CONTRAST -> "system"
            Style.NOTHING -> PhoneFonts.nothing(key == "fontNum") ?: pref.get(c)
            else -> pref.get(c)
        }
    }

    /** Marcas do reloxo: 0 puntos, 1 raias, 2 arcos; sen escoller, o propio do aspecto. */
    fun marks(c: Context) = clockMarks.get(c).takeIf { it >= 0 } ?: if (look(c) == Style.NOTHING) 0 else 2

    fun resetCustom(c: Context) { customizable.forEach { it.reset(c) } }

    fun isNight(c: Context): Boolean = when (theme.get(c)) {
        1 -> false
        2 -> true
        else -> (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }
}
