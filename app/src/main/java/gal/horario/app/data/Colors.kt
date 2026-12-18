package gal.horario.app

import android.content.Context
import android.graphics.Color

/**
 * Cores das materias. Cada horario ten as súas: unha cor da paleta por materia (única e estable)
 * ou unha cor libre elixida polo usuario (ten prioridade). Prefs: `c_<id>` paleta, `k_<id>` cores libres.
 */
object Colors {
    /** Cor escura de fondo/texto da app (para calcular contraste). */
    const val BG = "#1D2137"

    /** 12 cores moi separadas en tono e en luminosidade (as primeiras son as máis distintas entre si). */
    private val PALETTE = listOf("#FFD23F", "#2F6BFF", "#F2F2F2", "#FF7A1A", "#00B386", "#7A3FC0",
        "#7FD8FF", "#FF6FA0", "#A0522D", "#8A8F9E", "#E03C31", "#B7E34A")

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

    /** Contraste (1 a 21) entre dúas cores. */
    fun contrastWith(a: Int, b: Int): Double { val x = rl(a); val y = rl(b); return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05) }

    private var colorsFor = ""
    private var cmap: Map<String, Int> = emptyMap()
    private var customMap: Map<String, Int> = emptyMap()
    private fun key(n: String) = n.trim().lowercase()

    private fun readMap(c: Context, k: String): Map<String, Int> = (Prefs.sp(c).getString(k, "") ?: "").lines().mapNotNull {
        val p = it.split("\t"); if (p.size == 2) p[0] to (p[1].toIntOrNull() ?: return@mapNotNull null) else null
    }.toMap()

    private fun writeMap(c: Context, k: String, m: Map<String, Int>) {
        Prefs.sp(c).edit().putString(k, m.entries.joinToString("\n") { "${it.key}\t${it.value}" }).apply()
    }

    /** Carga as cores do horario dado se aínda non son as actuais. */
    fun useColors(c: Context, id: String) { if (colorsFor != id) load(c, id) }

    fun load(c: Context, id: String) {
        colorsFor = id
        customMap = readMap(c, "k_$id")
        cmap = readMap(c, "c_$id")
    }

    /** Cada materia recibe unha cor distinta (e unha forma igual de distinta) e mantense estable. */
    fun assign(c: Context, id: String, l: List<Item>) {
        val names = l.map { key(it.name) }.distinct()
        val kept = customMap.filterKeys { it in names }
        if (kept != customMap) { customMap = kept; writeMap(c, "k_$id", kept) }
        val out = mutableMapOf<String, Int>(); val used = mutableSetOf<Int>()
        names.forEach { n -> val e = cmap[n]; if (e != null && e in PALETTE.indices && e !in used) { out[n] = e; used.add(e) } }
        names.forEach { n ->
            if (n !in out) {
                val free = PALETTE.indices.firstOrNull { it !in used } ?: PALETTE.indices.minByOrNull { i -> out.values.count { it == i } }!!
                out[n] = free; used.add(free)
            }
        }
        if (out != cmap) { cmap = out; writeMap(c, "c_$id", out) }
    }

    /** Cor libre (calquera) para unha materia; ten prioridade sobre a paleta. */
    fun customColor(name: String): Int? = customMap[key(name)]

    fun setCustomColor(c: Context, id: String, name: String, col: Int) {
        load(c, id)
        val m = customMap.toMutableMap(); m[key(name)] = col; customMap = m; writeMap(c, "k_$id", m)
    }

    /** Fixa a cor da paleta dunha materia. Se outra materia xa a tiña, troca a súa cor pola anterior desta. */
    fun setColor(c: Context, id: String, name: String, idx: Int) {
        load(c, id)
        val m = cmap.toMutableMap(); val k = key(name); val old = m[k]
        val other = m.entries.firstOrNull { it.value == idx && it.key != k }?.key
        if (other != null) { if (old != null) m[other] = old else m.remove(other) }
        m[k] = idx; cmap = m; writeMap(c, "c_$id", m)
        if (customMap.containsKey(k)) { val cm = customMap.toMutableMap(); cm.remove(k); customMap = cm; writeMap(c, "k_$id", cm) }
    }

    /** Índice da paleta da materia (tamén serve de forma/etiqueta). */
    fun shape(n: String): Int = cmap[key(n)] ?: ((key(n).hashCode() and 0x7fffffff) % PALETTE.size)

    /** Cor final da materia: a libre se a hai, senón a da paleta. */
    fun color(n: String): Int = customMap[key(n)] ?: Color.parseColor(PALETTE[shape(n)])
}
