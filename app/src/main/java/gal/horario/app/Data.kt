package gal.horario.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color

data class Item(val day: Int, val start: Int, val end: Int, val name: String, val detail: String, val room: String = "", val other: Boolean = false)

object Data {
    val DAYS = arrayOf("Luns", "Martes", "Mércores", "Xoves", "Venres", "Sábado", "Domingo")
    val SHORT = arrayOf("Lun", "Mar", "Mér", "Xov", "Ven", "Sáb", "Dom")
    const val BG = "#1D2137"
    /** 12 cores moi separadas en tono e en luminosidade (as primeiras son as máis distintas entre si). */
    private val PALETTE = listOf("#FFD23F", "#2F6BFF", "#F2F2F2", "#FF7A1A", "#00B386", "#7A3FC0",
        "#7FD8FF", "#FF6FA0", "#A0522D", "#8A8F9E", "#E03C31", "#B7E34A")
    val GLYPHS = listOf("●", "■", "▲", "◆", "✚", "★", "▼", "○", "◐", "□", "✕", "►")
    fun paletteColor(i: Int) = Color.parseColor(PALETTE[i])

    private fun rl(c: Int): Double {
        fun f(v: Int): Double { val s = v / 255.0; return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4) }
        return 0.2126 * f(Color.red(c)) + 0.7152 * f(Color.green(c)) + 0.0722 * f(Color.blue(c))
    }
    /** Cor de texto (escuro ou branco) con máis contraste sobre o fondo dado. */
    fun textOn(c: Int): Int {
        val l = rl(c); val dark = rl(Color.parseColor(BG))
        return if ((l + 0.05) / (dark + 0.05) >= 1.05 / (l + 0.05)) Color.parseColor(BG) else Color.WHITE
    }

    private var cmap: Map<String, Int> = emptyMap()
    private fun key(n: String) = n.trim().lowercase()

    /** Rango horario que se debuxa: da primeira clase ao final da última (8:00-15:00 se non hai nada). */
    fun range(l: List<Item>): Pair<Int, Int> {
        if (l.isEmpty()) return 480 to 900
        val s = l.minOf { it.start }
        return s to maxOf(l.maxOf { it.end }, s + 60)
    }

    fun roomLabel(r: String) = when { r.isBlank() -> ""; r.trim()[0].isDigit() -> "Aula ${r.trim()}"; else -> r.trim() }

    fun fmt(m: Int) = "%d:%02d".format(m / 60, m % 60)

    private fun P(c: Context) = c.getSharedPreferences("h", 0)

    /** Primeira vez: o horario que xa había gardado pasa a ser o horario 1. */
    private fun ensure(c: Context) {
        val p = P(c)
        if (p.contains("ids")) return
        p.edit().putString("ids", "1").putString("active", "1").putString("n_1", "Horario 1")
            .putString("t_1", p.getString("t", "")).putString("c_1", p.getString("c", "")).apply()
    }
    private fun idList(c: Context): List<String> { ensure(c); return (P(c).getString("ids", "1") ?: "1").split(",").filter { it.isNotEmpty() } }
    /** Horario que mostran os widgets que non teñen unha escolla propia (por exemplo, os colocados en versións antigas). */
    fun defaultId(c: Context): String { val l = idList(c); val a = P(c).getString("active", "1") ?: "1"; return if (a in l) a else l.first() }
    fun profiles(c: Context): List<Pair<String, String>> = idList(c).map { it to (P(c).getString("n_$it", "Horario") ?: "Horario") }
    fun name(c: Context, id: String): String = P(c).getString("n_$id", "Horario") ?: "Horario"

    /** Cada widget lembra que horario mostra. Se non ten escolla ou o horario xa non existe, usa o predeterminado. */
    fun widgetSchedule(c: Context, wid: Int): String {
        val s = P(c).getString("w_$wid", null)
        return if (s != null && s in idList(c)) s else defaultId(c)
    }
    fun setWidgetSchedule(c: Context, wid: Int, id: String) { P(c).edit().putString("w_$wid", id).apply() }
    fun clearWidget(c: Context, wid: Int) { P(c).edit().remove("w_$wid").apply() }

    fun summary(c: Context, id: String): String {
        val l = parse(load(c, id)); val r = if (days(c, id) == 7) "L–D" else "L–V"
        return if (l.isEmpty()) "Baleiro · $r" else "${l.size} sesións · ${l.map { it.name.lowercase() }.distinct().size} materias · $r"
    }
    fun renameProfile(c: Context, id: String, name: String) { P(c).edit().putString("n_$id", name).apply() }

    fun addProfile(c: Context, name: String, copyFrom: String?): String {
        val l = idList(c); val p = P(c)
        val id = ((l.mapNotNull { it.toIntOrNull() }.maxOrNull() ?: 0) + 1).toString()
        p.edit().putString("ids", (l + id).joinToString(",")).putString("n_$id", name)
            .putString("t_$id", if (copyFrom != null) p.getString("t_$copyFrom", "") else "")
            .putString("c_$id", if (copyFrom != null) p.getString("c_$copyFrom", "") else "")
            .putInt("d_$id", if (copyFrom != null) p.getInt("d_$copyFrom", 5) else 5)
            .putString("k_$id", if (copyFrom != null) p.getString("k_$copyFrom", "") else "").apply()
        return id
    }

    fun deleteProfile(c: Context, id: String) {
        val l = idList(c); if (l.size <= 1) return
        val rest = l - id
        val e = P(c).edit().putString("ids", rest.joinToString(",")).remove("n_$id").remove("t_$id").remove("c_$id").remove("d_$id").remove("k_$id")
        if (defaultId(c) == id) e.putString("active", rest.first())
        e.apply()
    }

    /** Aspecto dos widgets: 0 = Lucent (translúcido), 1 = Cores (opaco), 2 = Nothing (plano, letra de puntos). */
    fun style(c: Context): Int = P(c).getInt("style2", 2)
    fun setStyle(c: Context, s: Int) { P(c).edit().putInt("style2", s).apply() }

    /** Contraste (1 a 21) entre dúas cores. */
    fun contrastWith(a: Int, b: Int): Double { val x = rl(a); val y = rl(b); return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05) }

    // ---------- copia de seguridade ----------
    private fun uniqueName(c: Context, name: String): String {
        var n = name; var k = 2
        while (profiles(c).any { it.second == n }) { n = "$name ($k)"; k++ }
        return n
    }

    /** Todos os horarios nun só txt. As liñas "#@..." son comentarios para o lector normal de txt. */
    fun exportAll(c: Context): String {
        val sb = StringBuilder("# Copia de seguridade de Horario\n")
        profiles(c).forEach { (id, name) ->
            val l = items(c, id)
            sb.append("#@horario;").append(name.replace(";", ",")).append(';').append(days(c, id)).append('\n')
            l.map { it.name }.distinct().forEach { n ->
                sb.append("#@cor;").append(n).append(';').append(String.format("#%06X", color(n) and 0xFFFFFF)).append('\n')
            }
            sb.append(serialize(l)).append('\n')
        }
        return sb.toString()
    }

    /** Importa unha copia: crea un horario novo por cada bloque. Devolve cantos creou. */
    fun importAll(c: Context, text: String): Int {
        val blocks = mutableListOf<Triple<String, Int, MutableList<String>>>()
        text.lines().forEach { ln ->
            val t = ln.trim()
            if (t.startsWith("#@horario;")) {
                val p = t.split(";")
                blocks.add(Triple(p.getOrElse(1) { "Horario" }.ifBlank { "Horario" }, p.getOrNull(2)?.toIntOrNull() ?: 5, mutableListOf()))
            } else if (blocks.isNotEmpty()) blocks.last().third.add(ln)
        }
        blocks.forEach { (name, nd, lines) ->
            val its = parse(lines.joinToString("\n"))
            val id = addProfile(c, uniqueName(c, name), null)
            setDays(c, id, if (nd == 7 || its.any { it.day > 4 }) 7 else 5)
            saveItems(c, id, its)
            lines.forEach { ln ->
                val t = ln.trim()
                if (t.startsWith("#@cor;")) {
                    val p = t.split(";")
                    if (p.size >= 3) try { setCustomColor(c, id, p[1], Color.parseColor(p[2].trim())) } catch (e: Exception) { }
                }
            }
        }
        return blocks.size
    }

    // ---------- personalización ----------
    fun fontMain(c: Context): String = P(c).getString("fontMain", "geist") ?: "geist"
    fun setFontMain(c: Context, k: String) { P(c).edit().putString("fontMain", k).apply() }
    fun fontNum(c: Context): String = P(c).getString("fontNum", "dot") ?: "dot"
    fun setFontNum(c: Context, k: String) { P(c).edit().putString("fontNum", k).apply() }
    fun customFontName(c: Context): String = P(c).getString("fontCustomName", "") ?: ""
    fun setCustomFontName(c: Context, n: String) { P(c).edit().putString("fontCustomName", n).apply() }
    fun accent(c: Context): Int = P(c).getInt("accent", Color.parseColor("#D71921"))
    fun setAccent(c: Context, v: Int) { P(c).edit().putInt("accent", v).apply() }
    /** Esquinas dos widgets en %, ou -1 para o valor de cada aspecto. */
    fun radius(c: Context): Int = P(c).getInt("radius", -1)
    fun setRadius(c: Context, v: Int) { P(c).edit().putInt("radius", v).apply() }
    /** Cor de fondo do aspecto Nothing (0 = automática segundo o tema). */
    fun bgColor(c: Context): Int = P(c).getInt("bgColor", 0)
    fun setBgColor(c: Context, v: Int) { P(c).edit().putInt("bgColor", v).apply() }
    fun bgAlpha(c: Context): Int = P(c).getInt("bgAlpha", 100)
    fun setBgAlpha(c: Context, v: Int) { P(c).edit().putInt("bgAlpha", v).apply() }
    /** Forma do reloxo: 0 anel aberto, 1 círculo, 2 semicírculo, 3 liña (só aspecto Nothing). */
    fun clockShape(c: Context): Int = P(c).getInt("clockShape", 0)
    fun setClockShape(c: Context, v: Int) { P(c).edit().putInt("clockShape", v).apply() }
    /** Marcas do reloxo no aspecto Nothing: 0 puntos, 1 raias, 2 arcos. */
    fun clockMarks(c: Context): Int = P(c).getInt("clockMarks", 0)
    fun setClockMarks(c: Context, v: Int) { P(c).edit().putInt("clockMarks", v).apply() }
    fun showNext(c: Context) = P(c).getBoolean("showNext", true)
    fun setShowNext(c: Context, v: Boolean) { P(c).edit().putBoolean("showNext", v).apply() }
    fun showRoom(c: Context) = P(c).getBoolean("showRoom", true)
    fun setShowRoom(c: Context, v: Boolean) { P(c).edit().putBoolean("showRoom", v).apply() }
    fun showDetail(c: Context) = P(c).getBoolean("showDetail", true)
    fun setShowDetail(c: Context, v: Boolean) { P(c).edit().putBoolean("showDetail", v).apply() }
    fun showRefresh(c: Context) = P(c).getBoolean("showRefresh", true)
    fun setShowRefresh(c: Context, v: Boolean) { P(c).edit().putBoolean("showRefresh", v).apply() }
    fun cellScale(c: Context): Int = P(c).getInt("cellScale", 100)
    fun setCellScale(c: Context, v: Int) { P(c).edit().putInt("cellScale", v).apply() }
    fun resetCustom(c: Context) {
        val e = P(c).edit()
        listOf("fontMain", "fontNum", "accent", "radius", "bgColor", "bgAlpha", "clockShape", "clockMarks",
            "showNext", "showRoom", "showDetail", "showRefresh", "cellScale").forEach { e.remove(it) }
        e.apply()
    }

    /** Días do horario activo: 5 (luns a venres) ou 7 (luns a domingo). */
    fun days(c: Context, id: String): Int = P(c).getInt("d_$id", 5)
    fun setDays(c: Context, id: String, n: Int) { P(c).edit().putInt("d_$id", n).apply() }

    /** Tema: 0 = sistema, 1 = claro, 2 = escuro. */
    fun theme(c: Context): Int = P(c).getInt("theme", 0)
    fun setTheme(c: Context, t: Int) { P(c).edit().putInt("theme", t).apply() }
    fun isNight(c: Context): Boolean = when (theme(c)) {
        1 -> false
        2 -> true
        else -> (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    fun iconAuto(c: Context): Boolean = P(c).getBoolean("iconAuto", false)
    fun setIconAuto(c: Context, v: Boolean) { P(c).edit().putBoolean("iconAuto", v).apply() }
    fun iconState(c: Context): Int = P(c).getInt("iconState", 0)
    fun setIconState(c: Context, v: Int) { P(c).edit().putInt("iconState", v).apply() }

    private var colorsFor = ""
    private var customMap: Map<String, Int> = emptyMap()
    fun load(c: Context, id: String): String { ensure(c); return P(c).getString("t_$id", "") ?: "" }
    fun save(c: Context, id: String, t: String) { ensure(c); P(c).edit().putString("t_$id", t).apply() }
    fun items(c: Context, id: String): List<Item> { loadColors(c, id); val l = parse(load(c, id)); assign(c, id, l); return l }
    fun saveItems(c: Context, id: String, l: List<Item>) { save(c, id, serialize(l)); loadColors(c, id); assign(c, id, l) }
    /** Carga as cores do horario dado (cada horario ten as súas). */
    fun useColors(c: Context, id: String) { if (colorsFor != id) loadColors(c, id) }

    private fun loadColors(c: Context, id: String) {
        colorsFor = id
        customMap = (P(c).getString("k_$id", "") ?: "").lines().mapNotNull {
            val p = it.split("\t"); if (p.size == 2) p[0] to (p[1].toIntOrNull() ?: return@mapNotNull null) else null
        }.toMap()
        cmap = (P(c).getString("c_$id", "") ?: "").lines().mapNotNull {
            val p = it.split("\t"); if (p.size == 2) p[0] to (p[1].toIntOrNull() ?: return@mapNotNull null) else null
        }.toMap()
    }

    /** Cada materia recibe unha cor distinta (e unha forma igual de distinta) e mantense estable. */
    private fun assign(c: Context, id: String, l: List<Item>) {
        val names = l.map { key(it.name) }.distinct()
        val kept = customMap.filterKeys { it in names }
        if (kept != customMap) { customMap = kept; persistCustom(c, id, kept) }
        val out = mutableMapOf<String, Int>(); val used = mutableSetOf<Int>()
        names.forEach { n -> val e = cmap[n]; if (e != null && e in PALETTE.indices && e !in used) { out[n] = e; used.add(e) } }
        names.forEach { n ->
            if (n !in out) {
                val free = PALETTE.indices.firstOrNull { it !in used } ?: PALETTE.indices.minByOrNull { i -> out.values.count { it == i } }!!
                out[n] = free; used.add(free)
            }
        }
        if (out != cmap) {
            cmap = out
            persist(c, id, out)
        }
    }

    private fun persistCustom(c: Context, id: String, m: Map<String, Int>) {
        P(c).edit().putString("k_$id", m.entries.joinToString("\n") { "${it.key}\t${it.value}" }).apply()
    }

    /** Cor libre (calquera) para unha materia; ten prioridade sobre a paleta. */
    fun customColor(name: String): Int? = customMap[key(name)]
    fun setCustomColor(c: Context, id: String, name: String, col: Int) {
        loadColors(c, id)
        val m = customMap.toMutableMap(); m[key(name)] = col; customMap = m; persistCustom(c, id, m)
    }

    private fun persist(c: Context, id: String, m: Map<String, Int>) {
        P(c).edit().putString("c_$id", m.entries.joinToString("\n") { "${it.key}\t${it.value}" }).apply()
    }

    /** Fixa a cor dunha materia. Se outra materia xa a tiña, troca a súa cor pola anterior desta. */
    fun setColor(c: Context, id: String, name: String, idx: Int) {
        loadColors(c, id)
        val m = cmap.toMutableMap(); val k = key(name); val old = m[k]
        val other = m.entries.firstOrNull { it.value == idx && it.key != k }?.key
        if (other != null) { if (old != null) m[other] = old else m.remove(other) }
        m[k] = idx; cmap = m; persist(c, id, m)
        if (customMap.containsKey(k)) { val cm = customMap.toMutableMap(); cm.remove(k); customMap = cm; persistCustom(c, id, cm) }
    }

    /** Agrupa os días que comparten hora, materia e detalle nunha soa liña. */
    fun serialize(l: List<Item>): String =
        l.groupBy { listOf(it.start, it.end, it.name, it.detail, it.room, it.other) }
            .values.sortedWith(compareBy({ it[0].name.lowercase() }, { it[0].start }))
            .joinToString("\n") { g ->
                val f = g[0]
                "${g.map { it.day }.distinct().sorted().joinToString(",") { Data.DAYS[it] }};${fmt(f.start)};${fmt(f.end)};${f.name};${f.detail};${f.room}${if (f.other) ";outra" else ""}"
            }

    fun exportText(l: List<Item>) =
        "# Horario. Formato: días;inicio;fin;materia;grupos;aula\n# Varios días na mesma liña, separados por comas. Sétima columna opcional: outra (non é clase, sae raiada).\n" + serialize(l) + "\n"

    private fun mins(s: String): Int { val p = s.trim().split(":"); return p[0].trim().toInt() * 60 + p[1].trim().toInt() }
    private fun dayOf(s: String) = when (s.trim().lowercase().take(2)) {
        "lu" -> 0; "ma" -> 1; "mé", "me" -> 2; "xo" -> 3; "ve" -> 4; "sa", "sá" -> 5; "do" -> 6; else -> -1
    }

    fun parse(t: String): List<Item> = t.lines().flatMap { l ->
        try {
            if (l.trim().startsWith("#")) emptyList<Item>() else {
                val p = l.split(";").map { it.trim() }
                if (p.size < 4) emptyList<Item>() else {
                    val s = mins(p[1]); val e = mins(p[2])
                    val days = p[0].split(",").map { dayOf(it) }
                    if (days.any { it < 0 } || e <= s || p[3].isEmpty()) emptyList<Item>()
                    else days.map { Item(it, s, e, p[3], p.getOrElse(4) { "" }, p.getOrElse(5) { "" }, p.getOrElse(6) { "" }.lowercase().let { v -> v == "outra" || v == "outras" }) }
                }
            }
        } catch (e: Exception) { emptyList<Item>() }
    }.distinct()

    fun shape(n: String): Int = cmap[key(n)] ?: ((key(n).hashCode() and 0x7fffffff) % PALETTE.size)
    fun color(n: String): Int = customMap[key(n)] ?: Color.parseColor(PALETTE[shape(n)])
}
