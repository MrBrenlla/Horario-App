package gal.horario.app

import android.content.Context
import android.graphics.Color

/** Copia de seguridade: todos os horarios nun só txt. As liñas `#@...` son comentarios para o lector normal de txt. */
object Backup {
    private fun uniqueName(c: Context, name: String): String {
        var n = name; var k = 2
        while (Profiles.all(c).any { it.second == n }) { n = "$name ($k)"; k++ }
        return n
    }

    fun exportAll(c: Context): String {
        val sb = StringBuilder("# Copia de seguridade de Horario\n")
        Holidays.all(c).forEach { sb.append("#@festivo;").append(it.from).append(';').append(it.to).append('\n') }
        Profiles.all(c).forEach { (id, name) ->
            val l = Profiles.items(c, id)
            sb.append("#@horario;").append(name.replace(";", ",")).append(';').append("d:").append(Profiles.days(c, id).joinToString(",")).append('\n')
            l.map { it.name }.distinct().forEach { n ->
                sb.append("#@cor;").append(n).append(';').append(String.format("#%06X", Colors.color(n) and 0xFFFFFF)).append('\n')
            }
            Changes.all(c, id).forEach { sb.append("#@cambio;").append(it.encode()).append('\n') }
            Tasks.all(c, id).forEach { sb.append("#@tarefa;").append(it.encode()).append('\n') }
            sb.append(TxtFormat.serialize(l)).append('\n')
        }
        return sb.toString()
    }

    /** Importa unha copia: crea un horario novo por cada bloque. Devolve cantos creou. */
    fun importAll(c: Context, text: String): Int {
        val blocks = mutableListOf<Triple<String, String, MutableList<String>>>()
        text.lines().forEach { ln ->
            val t = ln.trim()
            if (t.startsWith("#@horario;")) {
                val p = t.split(";")
                blocks.add(Triple(p.getOrElse(1) { "" }.ifBlank { c.getString(R.string.default_schedule) }, p.getOrElse(2) { "" }, mutableListOf()))
            } else if (blocks.isNotEmpty()) blocks.last().third.add(ln)
        }
        val free = parsePeriods(text.lines().filter { it.startsWith("#@festivo;") }.joinToString("\n") { it.substringAfter(';').replace(';', '-') })
        if (free.isNotEmpty()) Holidays.save(c, Holidays.all(c) + free)
        blocks.forEach { (name, saved, lines) ->
            val its = TxtFormat.parse(lines.joinToString("\n"))
            val id = Profiles.add(c, uniqueName(c, name), null)
            // "d:0,2,4" ou, en copias antigas, "5" ou "7"
            val days = if (saved.startsWith("d:")) saved.drop(2).split(",").mapNotNull { it.toIntOrNull() }.filter { it in 0..6 }
                else (if (saved.trim() == "7") 0..6 else 0..4) + its.map { it.day }
            Profiles.setDays(c, id, days.ifEmpty { (0..4).toList() }.toSet())
            Profiles.saveItems(c, id, its)
            fun tagged(tag: String) = lines.map { it.trim() }.filter { it.startsWith(tag) }.map { it.removePrefix(tag) }
            Changes.save(c, id, tagged("#@cambio;").mapNotNull { Change.decode(it) })
            Tasks.save(c, id, tagged("#@tarefa;").mapNotNull { Task.decode(it) })
            lines.forEach { ln ->
                val t = ln.trim()
                if (t.startsWith("#@cor;")) {
                    val p = t.split(";")
                    if (p.size >= 3) try { Colors.setCustomColor(c, id, p[1], Color.parseColor(p[2].trim())) } catch (e: Exception) { }
                }
            }
        }
        return blocks.size
    }
}
