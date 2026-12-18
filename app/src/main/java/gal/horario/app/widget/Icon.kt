package gal.horario.app

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Cambia o icono do lanzador entre a versión escura e a clara (se está activado nos axustes). */
object Icon {
    fun sync(ctx: Context) {
        val want = if (Settings.iconAuto.get(ctx) && !Settings.isNight(ctx)) 1 else 0
        if (want == Settings.iconState.get(ctx)) return
        set(ctx, "IconDark", want == 0)
        set(ctx, "IconLight", want == 1)
        Settings.iconState.set(ctx, want)
    }

    private fun set(ctx: Context, alias: String, on: Boolean) {
        val st = if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        ctx.packageManager.setComponentEnabledSetting(ComponentName(ctx.packageName, "gal.horario.app.$alias"), st, PackageManager.DONT_KILL_APP)
    }
}
