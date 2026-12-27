package gal.horario.app

import android.content.Context

/** Tarefas pendentes de cada horario. */
object Tasks {
    private fun pref(sid: String) = Pref("q_$sid", "")
    fun all(c: Context, sid: String) = pref(sid).get(c).lines().mapNotNull { Task.decode(it) }
    fun save(c: Context, sid: String, l: List<Task>) = pref(sid).set(c, l.joinToString("\n") { it.encode() })
}
