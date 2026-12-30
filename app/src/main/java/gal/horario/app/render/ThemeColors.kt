package gal.horario.app

import android.content.Context
import android.graphics.Color
import android.os.Build

/** Fondo e acento de calquera aspecto: os escollidos; se non, os do sistema; se non hai, os propios do aspecto. */
object ThemeColors {
    fun isDark(c: Int) = 0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c) < 140

    fun background(c: Context, style: Int, night: Boolean): Int {
        val custom = Settings.bgColor.get(c)
        if (custom != 0) return custom
        // o alto contraste usa sempre branco ou negro puros
        if (style == Style.CONTRAST) return if (night) Color.BLACK else Color.WHITE
        return system(c, night, android.R.color.system_neutral1_50, android.R.color.system_neutral1_900)
            ?: fallback(night, when (style) {
                Style.NOTHING -> "#EDEDEE" to "#1D1D1F"
                Style.LUCENT -> "#F6F6F4" to "#101014"
                Style.COLORS -> "#EEF0FA" to "#1F2339"
                else -> "#F7F7F9" to "#1C1C1F"
            })
    }

    fun accent(c: Context, style: Int, dark: Boolean): Int {
        val custom = Settings.accent.get(c)
        if (custom != 0) return custom
        return system(c, dark, android.R.color.system_accent1_600, android.R.color.system_accent1_200)
            ?: fallback(dark, when (style) {
                Style.NOTHING -> "#D71921" to "#D71921"
                Style.LUCENT -> "#0A7E8C" to "#5FD4E0"
                Style.COLORS -> "#5B4BC4" to "#B7A9FF"
                Style.CONTRAST -> "#B00000" to "#FFD600"
                else -> "#3B5BDB" to "#AFC0FF"
            })
    }

    private fun fallback(dark: Boolean, colors: Pair<String, String>) = Color.parseColor(if (dark) colors.second else colors.first)

    /** Cores dinámicas (Android 12 ou superior); null se non as hai. */
    private fun system(c: Context, dark: Boolean, light: Int, night: Int): Int? =
        if (Build.VERSION.SDK_INT < 31) null else try { c.getColor(if (dark) night else light) } catch (e: Exception) { null }
}
