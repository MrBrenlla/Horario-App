package gal.horario.app

import android.content.Context
import android.graphics.Color

/**
 * Estado visual compartido polos debuxantes (carpeta render): paleta do aspecto elixido e axustes.
 * `configure(ctx, sid)` énchese sempre antes de debuxar un widget.
 */
object Look {
    /** Linguaxe do horario que se está a debuxar. */
    var terms = Terms(false)
    /** Textos dos widgets (ver `str` en DrawKit). Énchese en `configure`. */
    lateinit var res: android.content.res.Resources
    var INK = Color.parseColor("#F4F0EA")
    var MUT = Color.parseColor("#A4AAC8")
    var LINE = Color.parseColor("#3B4268")
    var DARK = Color.parseColor("#1D2137")
    var lucent = false
    var nothing = false
    var system = false
    /** Alto contraste: debúxase como Sistema, con cores puras e bordos. */
    var contrast = false
    /** Esquinas estándar dos widgets do sistema, en dp (aspecto Sistema). */
    var systemRadius = 16f
    var NBG = Color.parseColor("#1D1D1F")
    var NCARD = Color.parseColor("#2C2C2F")
    var title = ""
    /** Píxeles por dp no bitmap actual (para que o deseño Nothing teña tamaños constantes en dp). */
    var px = 3f
    var days = listOf(0, 1, 2, 3, 4)
    var dark = true
    var HL = Color.argb(38, 255, 255, 255)
    var SH = Color.parseColor("#1D2137")
    var RED = Color.parseColor("#D71921")
    var radiusPct = -1
    var bgCustom = 0
    var bgAlpha = 100
    var cshape = 0
    var cmarks = 0
    var showNext = true
    var showRoom = true
    var showDetail = true
    var cellScale = 1f

    /** Escolle estilo (Lucent translúcido ou sólido) e claro/escuro segundo o sistema. */
    fun configure(ctx: Context, sid: String) {
        Fonts.init(ctx)
        res = ctx.resources
        val st = Settings.look(ctx)
        lucent = st == Style.LUCENT
        nothing = st == Style.NOTHING
        system = st == Style.SYSTEM || st == Style.CONTRAST
        contrast = st == Style.CONTRAST
        DARK = Color.parseColor("#1D2137")
        title = Profiles.name(ctx, sid)
        terms = Terms.of(ctx, sid)
        RED = Settings.accent.get(ctx); radiusPct = Settings.radius.get(ctx); bgCustom = Settings.bgColor.get(ctx); bgAlpha = Settings.bgAlpha.get(ctx)
        cshape = Settings.clockShape.get(ctx); cmarks = Settings.clockMarks.get(ctx)
        showNext = Settings.showNext.get(ctx); showRoom = Settings.showRoom.get(ctx); showDetail = Settings.showDetail.get(ctx)
        cellScale = Settings.cellScale.get(ctx) / 100f
        days = Profiles.days(ctx, sid)
        val night = Settings.isNight(ctx)
        dark = if (nothing || system) night else (night || !lucent)
        if (contrast) {
            contrastColors(ctx)
        } else if (system) {
            systemColors(ctx)
        } else if (lucent) {
            INK = Color.parseColor(if (dark) "#F5F5F3" else "#131316")
            MUT = Color.parseColor(if (dark) "#B4B4BC" else "#55555D")
            LINE = if (dark) Color.argb(110, 255, 255, 255) else Color.argb(100, 0, 0, 0)
            HL = if (dark) Color.argb(40, 255, 255, 255) else Color.argb(32, 0, 0, 0)
            SH = if (dark) Color.argb(200, 0, 0, 0) else Color.argb(200, 255, 255, 255)
        } else if (nothing) {
            NBG = Color.parseColor(if (dark) "#1D1D1F" else "#EDEDEE")
            NCARD = Color.parseColor(if (dark) "#2C2C2F" else "#DDDDE0")
            INK = Color.parseColor(if (dark) "#F4F4F4" else "#111113")
            MUT = Color.parseColor(if (dark) "#8E8E93" else "#6D6D72")
            LINE = Color.parseColor(if (dark) "#55555A" else "#B3B3B9")
            HL = if (dark) Color.argb(34, 255, 255, 255) else Color.argb(28, 0, 0, 0)
            if (bgCustom != 0) {
                NBG = bgCustom
                INK = Colors.textOn(NBG)
                NCARD = mix(NBG, INK, 0.1f); MUT = mix(INK, NBG, 0.45f); LINE = mix(INK, NBG, 0.65f)
                HL = Color.argb(34, Color.red(INK), Color.green(INK), Color.blue(INK))
                dark = (0.299 * Color.red(NBG) + 0.587 * Color.green(NBG) + 0.114 * Color.blue(NBG)) < 140
            }
            SH = NBG
        } else {
            INK = Color.parseColor("#F4F0EA"); MUT = Color.parseColor("#A4AAC8"); LINE = Color.parseColor("#3B4268")
            HL = Color.argb(38, 255, 255, 255); SH = DARK
        }
    }

    /** Android 12 ou superior: cores do fondo de pantalla (Material You). Antes: paleta neutra. */
    private fun systemColors(ctx: Context) {
        fun pick(light: String, night: String) = Color.parseColor(if (dark) night else light)
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            fun col(light: Int, night: Int) = ctx.getColor(if (dark) night else light)
            NBG = col(android.R.color.system_neutral1_50, android.R.color.system_neutral1_900)
            INK = col(android.R.color.system_neutral1_900, android.R.color.system_neutral1_50)
            MUT = col(android.R.color.system_neutral2_600, android.R.color.system_neutral2_300)
            LINE = col(android.R.color.system_neutral2_200, android.R.color.system_neutral2_700)
            if (!Prefs.sp(ctx).contains("accent")) RED = col(android.R.color.system_accent1_600, android.R.color.system_accent1_200)
            val res = ctx.resources
            systemRadius = res.getDimension(android.R.dimen.system_app_widget_background_radius) / res.displayMetrics.density
        } else {
            NBG = pick("#F7F7F9", "#1C1C1F"); INK = pick("#1B1B1F", "#F3F3F6")
            MUT = pick("#5F5F68", "#ABABB4"); LINE = pick("#DADAE0", "#45454D")
            if (!Prefs.sp(ctx).contains("accent")) RED = pick("#3B5BDB", "#AFC0FF")
            systemRadius = 16f
        }
        HL = Color.argb(34, Color.red(INK), Color.green(INK), Color.blue(INK))
        SH = NBG; DARK = NBG
    }

    private fun contrastColors(ctx: Context) {
        fun pick(light: String, night: String) = Color.parseColor(if (dark) night else light)
        NBG = pick("#FFFFFF", "#000000"); INK = pick("#000000", "#FFFFFF")
        MUT = pick("#1F1F1F", "#EBEBEB"); LINE = pick("#595959", "#B3B3B3")
        if (!Prefs.sp(ctx).contains("accent")) RED = pick("#B00000", "#FFD600")
        HL = Color.argb(60, Color.red(INK), Color.green(INK), Color.blue(INK))
        SH = NBG; DARK = NBG; systemRadius = 16f
    }

    fun iconTint(): Int = INK
    fun darkStyle(): Boolean = dark
}
