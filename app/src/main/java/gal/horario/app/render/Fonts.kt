package gal.horario.app

import android.content.Context
import android.graphics.Typeface
import java.io.File

/** Tipografías: Geist e Doto van dentro da app (licenza OFL); o resto son as do sistema ou unha importada. */
object Fonts {
    var regular: Typeface = Typeface.SANS_SERIF
    var bold: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    var boldItalic: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
    /** Títulos da app: letra de puntos no aspecto Nothing. */
    var title: Typeface = Typeface.DEFAULT_BOLD
    var dot: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    private var done = false

    /** Primeiro as da app, despois as xenéricas, as do teléfono e a importada. */
    fun keys(): List<String> = listOf("geist", "dot", "system", "condensed", "serif", "mono", "cursive", "casual") + PhoneFonts.keys + "custom"

    fun label(c: Context, k: String): String = when (k) {
        "geist" -> "Geist"
        "system" -> c.getString(R.string.system)
        "condensed" -> c.getString(R.string.font_condensed)
        "serif" -> "Serif"
        "mono" -> c.getString(R.string.font_mono)
        "cursive" -> c.getString(R.string.font_cursive)
        "casual" -> c.getString(R.string.font_casual)
        "dot" -> c.getString(R.string.font_dots)
        else -> if (k.startsWith(PhoneFonts.PREFIX)) PhoneFonts.label(k) else c.getString(R.string.font_imported_name) + Settings.customFontName.get(c).let { if (it.isBlank()) "" else ": $it" }
    }

    fun customFile(c: Context) = File(c.filesDir, "custom_font")

    fun init(c: Context) { if (done) return; apply(c) }
    fun reload(c: Context) { apply(c) }

    private fun apply(c: Context) {
        done = true
        regular = make(c, Settings.font(c, Settings.fontMain, "fontMain"), false)
        bold = make(c, Settings.font(c, Settings.fontMain, "fontMain"), true)
        boldItalic = Typeface.create(bold, Typeface.ITALIC)
        dot = make(c, Settings.font(c, Settings.fontNum, "fontNum"), false) // sen negra: os puntos emborránanse
        title = if (Settings.look(c) == Style.NOTHING) dot else bold
    }

    /** Versión normal dunha tipografía (para amosala nas listas). */
    fun preview(c: Context, k: String): Typeface = make(c, k, false)

    private fun make(c: Context, k: String, bold: Boolean): Typeface {
        val st = if (bold) Typeface.BOLD else Typeface.NORMAL
        return try {
            when (k) {
                "geist" -> Typeface.createFromAsset(c.assets, if (bold) "fonts/Geist-Bold.ttf" else "fonts/Geist-Regular.ttf")
                "dot" -> Typeface.Builder(c.assets, "fonts/Doto.ttf")
                    .setFontVariationSettings("'wght' ${if (bold) 700 else 400}, 'ROND' 100").build()
                    ?: Typeface.create(Typeface.SANS_SERIF, st)
                "system" -> Typeface.create("sans-serif", st)
                "condensed" -> Typeface.create("sans-serif-condensed", st)
                "serif" -> Typeface.create("serif", st)
                "mono" -> Typeface.create("monospace", st)
                "cursive" -> Typeface.create("cursive", st)
                "casual" -> Typeface.create("casual", st)
                "custom" -> Typeface.create(Typeface.Builder(customFile(c)).build()!!, st)
                // letra do teléfono; se xa non existe (actualización do sistema), a da app
                else -> PhoneFonts.typeface(k, bold) ?: make(c, "geist", bold)
            }
        } catch (e: Exception) { Typeface.create(Typeface.SANS_SERIF, st) }
    }
}
