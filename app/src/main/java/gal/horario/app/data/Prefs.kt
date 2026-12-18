package gal.horario.app

import android.content.Context
import android.content.SharedPreferences

/** Único sitio que abre as preferencias da app. */
object Prefs {
    fun sp(c: Context): SharedPreferences = c.getSharedPreferences("h", 0)
}

/** Unha preferencia con tipo (Int, Boolean ou String) e valor por defecto: `Settings.accent.get(ctx)`. */
class Pref<T : Any>(private val key: String, private val default: T) {
    @Suppress("UNCHECKED_CAST")
    fun get(c: Context): T {
        val sp = Prefs.sp(c)
        return when (default) {
            is Int -> sp.getInt(key, default) as T
            is Boolean -> sp.getBoolean(key, default) as T
            else -> (sp.getString(key, default as String) ?: default) as T
        }
    }

    fun set(c: Context, v: T) {
        val e = Prefs.sp(c).edit()
        when (v) {
            is Int -> e.putInt(key, v)
            is Boolean -> e.putBoolean(key, v)
            else -> e.putString(key, v as String)
        }
        e.apply()
    }

    fun reset(c: Context) { Prefs.sp(c).edit().remove(key).apply() }
}
