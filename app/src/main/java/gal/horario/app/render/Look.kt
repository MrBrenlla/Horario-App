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
        title = Profiles.name(ctx, sid)
        terms = Terms.of(ctx, sid)
        radiusPct = Settings.radius.get(ctx); bgAlpha = Settings.bgAlpha.get(ctx)
        cshape = Settings.clockShape.get(ctx); cmarks = Settings.marks(ctx)
        showNext = Settings.showNext.get(ctx); showRoom = Settings.showRoom.get(ctx); showDetail = Settings.showDetail.get(ctx)
        cellScale = Settings.cellScale.get(ctx) / 100f
        days = Profiles.days(ctx, sid)
        NBG = ThemeColors.background(ctx, st, Settings.isNight(ctx))
        dark = ThemeColors.isDark(NBG)
        // contraste puro só co aspecto que o pide
        INK = if (contrast) (if (dark) Color.WHITE else Color.BLACK) else Color.parseColor(if (dark) "#F4F4F4" else "#111113")
        MUT = mix(INK, NBG, if (contrast) 0.1f else 0.42f)
        LINE = mix(INK, NBG, if (contrast) 0.3f else 0.65f)
        NCARD = mix(NBG, INK, 0.1f)
        HL = Color.argb(if (contrast) 60 else 34, Color.red(INK), Color.green(INK), Color.blue(INK))
        SH = NBG; DARK = NBG
        RED = ThemeColors.accent(ctx, st, dark)
        systemRadius = if (!contrast && android.os.Build.VERSION.SDK_INT >= 31)
            ctx.resources.getDimension(android.R.dimen.system_app_widget_background_radius) / ctx.resources.displayMetrics.density
            else 16f
    }

    fun iconTint(): Int = INK
}
