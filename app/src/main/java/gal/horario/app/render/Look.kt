package gal.horario.app

import android.content.Context
import android.graphics.Color

/**
 * Estado visual compartido polos debuxantes (carpeta render): paleta do aspecto elixido e axustes.
 * `configure(ctx, sid)` énchese sempre antes de debuxar un widget.
 */
object Look {
    /** Textos dos widgets (ver `str` en DrawKit). Énchese en `configure`. */
    lateinit var res: android.content.res.Resources
    var INK = Color.parseColor("#F4F0EA")
    var MUT = Color.parseColor("#A4AAC8")
    var LINE = Color.parseColor("#3B4268")
    val DARK = Color.parseColor("#1D2137")
    var lucent = false
    var nothing = false
    var NBG = Color.parseColor("#1D1D1F")
    var NCARD = Color.parseColor("#2C2C2F")
    var title = ""
    /** Píxeles por dp no bitmap actual (para que o deseño Nothing teña tamaños constantes en dp). */
    var px = 3f
    var nd = 5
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
        val st = Settings.style.get(ctx)
        lucent = st == 0
        nothing = st == 2
        title = Profiles.name(ctx, sid)
        RED = Settings.accent.get(ctx); radiusPct = Settings.radius.get(ctx); bgCustom = Settings.bgColor.get(ctx); bgAlpha = Settings.bgAlpha.get(ctx)
        cshape = Settings.clockShape.get(ctx); cmarks = Settings.clockMarks.get(ctx)
        showNext = Settings.showNext.get(ctx); showRoom = Settings.showRoom.get(ctx); showDetail = Settings.showDetail.get(ctx)
        cellScale = Settings.cellScale.get(ctx) / 100f
        nd = Profiles.days(ctx, sid)
        val night = Settings.isNight(ctx)
        dark = if (nothing) night else (night || !lucent)
        if (lucent) {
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

    fun iconTint(): Int = INK
    fun darkStyle(): Boolean = dark
}
