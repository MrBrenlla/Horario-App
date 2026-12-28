package gal.horario.app

import android.content.Context
import android.graphics.Color

/** Copia de seguridade de todos os horarios (o formato está en [BackupFormat]). */
object Backup {
    private fun uniqueName(c: Context, name: String): String {
        var n = name; var k = 2
        while (Profiles.all(c).any { it.second == n }) { n = "$name ($k)"; k++ }
        return n
    }

    fun exportAll(c: Context): String {
        val schedules = Profiles.all(c).map { (id, name) ->
            val items = Profiles.items(c, id)
            val colors = items.map { it.name }.distinct().associateWith { String.format("#%06X", Colors.color(it) and 0xFFFFFF) }
            SavedSchedule(name, Profiles.days(c, id).toSet(), items, colors, Changes.all(c, id), Tasks.all(c, id), Profiles.isGeneric(c, id),
                Extras.all(c, id), SchedulePeriod.get(c, id))
        }
        return BackupFormat.encode(BackupData(Holidays.all(c), schedules))
    }

    /** Importa unha copia: crea un horario novo por cada bloque. Devolve cantos creou. */
    fun importAll(c: Context, text: String): Int {
        val data = BackupFormat.decode(text)
        if (data.holidays.isNotEmpty()) Holidays.save(c, Holidays.all(c) + data.holidays)
        data.schedules.forEach { s ->
            val id = Profiles.add(c, uniqueName(c, s.name.ifBlank { c.getString(R.string.default_schedule) }), null)
            Profiles.setDays(c, id, s.days)
            Profiles.saveItems(c, id, s.items)
            Changes.save(c, id, s.changes)
            Tasks.save(c, id, s.tasks)
            Profiles.setGeneric(c, id, s.generic)
            Extras.save(c, id, s.extras)
            SchedulePeriod.set(c, id, s.period)
            s.colors.forEach { (subject, color) ->
                try { Colors.setCustomColor(c, id, subject, Color.parseColor(color)) } catch (e: IllegalArgumentException) { }
            }
        }
        return data.schedules.size
    }
}
