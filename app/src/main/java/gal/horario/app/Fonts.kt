package gal.horario.app

import android.content.Context
import android.graphics.Typeface

/** Geist (a tipografía de Nothing OS 5.0, licenza OFL). Se non carga, usa a letra do sistema. */
object Fonts {
    var regular: Typeface = Typeface.SANS_SERIF
    var bold: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    var boldItalic: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
    var dot: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    private var done = false

    fun init(c: Context) {
        if (done) return
        done = true
        try {
            regular = Typeface.createFromAsset(c.assets, "fonts/Geist-Regular.ttf")
            bold = Typeface.createFromAsset(c.assets, "fonts/Geist-Bold.ttf")
            boldItalic = Typeface.create(bold, Typeface.ITALIC)
            dot = try {
                Typeface.Builder(c.assets, "fonts/Doto.ttf").setFontVariationSettings("'wght' 700, 'ROND' 100").build() ?: bold
            } catch (e: Exception) { bold }
        } catch (e: Exception) { }
    }
}
