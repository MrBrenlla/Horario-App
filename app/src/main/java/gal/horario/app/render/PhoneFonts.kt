package gal.horario.app

import android.graphics.Typeface
import android.graphics.fonts.SystemFonts
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer

/** Letras instaladas no teléfono, unha por familia. As claves gardadas son "sys:<Familia>". */
object PhoneFonts {
    const val PREFIX = "sys:"

    private val styles = Regex("(?i)[-_ ]?(Regular|Italic|Thin|ExtraLight|Light|Book|Medium|SemiBold|DemiBold|ExtraBold|Bold|Black|Heavy|VF|Variable|Static)(?![a-z])")
    /** Iconas, emojis, reloxos, e as que xa están na lista co seu nome xenérico (Sistema, Serif, Manuscrita...). */
    private val skip = Regex("(?i)emoji|symbol|icon|math|music|clock|fallback|number|^(Roboto(Condensed|Static|Flex)?|DroidSans.*|NotoSerif|DancingScript|ComingSoon|Geist.*|Doto)$")
    /** Das Noto só interesan as latinas xerais: o resto son para outros alfabetos. */
    private val noto = Regex("^Noto(?!Sans$|SansMono$)")
    private val nothingFonts = Regex("(?i)^(ndot|ntype|lettera)")

    private val families: Map<String, List<File>> by lazy {
        val dirs = listOf("/system/fonts", "/product/fonts", "/system_ext/fonts").flatMap { File(it).listFiles()?.toList() ?: emptyList() }
        val listed = try { SystemFonts.getAvailableFonts().mapNotNull { it.file } } catch (e: Exception) { emptyList<File>() }
        (dirs + listed).filter { it.extension.lowercase() in listOf("ttf", "otf") }.distinctBy { it.name }
            .groupBy { it.nameWithoutExtension.replace(styles, "").trim('-', '_', ' ') }
            .filterKeys { it.isNotEmpty() && !skip.containsMatchIn(it) && !noto.containsMatchIn(it) }
    }

    /** Só as que teñen de seu as letras, números e acentos (as de Nothing admítense sempre que teñan o básico). */
    val keys: List<String> by lazy {
        families.keys.filter { name ->
            val need = if (nothingFonts.containsMatchIn(name)) "AZaz09" else "AZaz09ÁÉÍÓÚÑáéíóúñ"
            covers(regular(families.getValue(name)), need)
        }.sortedBy { it.lowercase() }.map { PREFIX + it }
    }

    fun label(key: String) = key.removePrefix(PREFIX).replace(Regex("[-_]"), " ").replace(Regex("(?<=[a-z])(?=[A-Z])"), " ")

    /** A letra oficial de Nothing OS, se o teléfono a ten: de puntos para números, NType para textos. */
    fun nothing(numbers: Boolean): String? {
        val (prefix, versions) = if (numbers) "ndot" to listOf("57", "55") else "ntype" to listOf("82")
        // os nomes dos ficheiros cambian entre móbiles (NDot57, NDot-57, Ndot_57...): compáranse só letras e números
        val found = families.keys
            .map { it to it.lowercase().filter { ch -> ch.isLetterOrDigit() } }
            .filter { (_, plain) -> plain.startsWith(prefix) && "mono" !in plain }
            .minWithOrNull(compareBy({ (_, plain) ->
                versions.indexOfFirst { it in plain }.let { i -> if (i < 0) versions.size else i }
            }, { (_, plain) -> plain.length }))
        return found?.let { PREFIX + it.first }
    }

    fun typeface(key: String, bold: Boolean): Typeface? {
        val files = families[key.removePrefix(PREFIX)] ?: return null
        val normal = regular(files)
        if (!bold) return Typeface.createFromFile(normal)
        val heavy = files.firstOrNull { it.name.contains("bold", true) && !Regex("(?i)italic|semi|demi|extra").containsMatchIn(it.name) }
        return when {
            heavy != null -> Typeface.createFromFile(heavy)
            "fvar" in tables(normal) -> Typeface.Builder(normal).setFontVariationSettings("'wght' 700").setWeight(700).build()
            else -> Typeface.create(Typeface.createFromFile(normal), Typeface.BOLD)
        }
    }

    private fun regular(files: List<File>): File =
        files.firstOrNull { it.name.contains("regular", true) && !it.name.contains("italic", true) }
            ?: files.filter { !it.name.contains("italic", true) }.minByOrNull { it.name.length } ?: files.first()

    /** Táboas do ficheiro de letra: nome -> (posición, lonxitude). */
    private fun tables(f: File): Map<String, Pair<Long, Int>> = try {
        RandomAccessFile(f, "r").use { r ->
            r.seek(4); val n = r.readUnsignedShort(); r.seek(12)
            (0 until n).associate {
                val tag = ByteArray(4); r.readFully(tag); r.readInt()
                val off = r.readInt().toLong(); val len = r.readInt()
                String(tag) to (off to len)
            }
        }
    } catch (e: Exception) { emptyMap() }

    /** Mira a táboa `cmap` da propia letra (Paint.hasGlyph non vale: conta tamén as letras de reserva). */
    private fun covers(f: File, chars: String): Boolean = try {
        val (off, len) = tables(f).getValue("cmap")
        val data = ByteArray(len)
        RandomAccessFile(f, "r").use { it.seek(off); it.readFully(data) }
        val b = ByteBuffer.wrap(data)
        fun u16(p: Int) = b.getShort(p).toInt() and 0xFFFF
        val ranges = mutableListOf<IntRange>()
        for (i in 0 until u16(2)) {
            val s = b.getInt(4 + i * 8 + 4)
            when (u16(s)) {
                4 -> { val x2 = u16(s + 6); for (k in 0 until x2 / 2) ranges.add(u16(s + 16 + x2 + k * 2)..u16(s + 14 + k * 2)) }
                12 -> for (k in 0 until b.getInt(s + 12)) ranges.add(b.getInt(s + 16 + k * 12)..b.getInt(s + 20 + k * 12))
            }
        }
        chars.all { ch -> ranges.any { ch.code in it } }
    } catch (e: Exception) { false }
}
