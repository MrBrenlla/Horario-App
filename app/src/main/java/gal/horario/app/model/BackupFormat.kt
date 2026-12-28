package gal.horario.app

/** Un horario dentro dunha copia de seguridade. `colors` = materia a "#RRGGBB". */
data class SavedSchedule(
    val name: String, val days: Set<Int>, val items: List<Item>, val colors: Map<String, String> = emptyMap(),
    val changes: List<Change> = emptyList(), val tasks: List<Task> = emptyList(), val generic: Boolean = false,
    val extras: List<Extra> = emptyList(), val period: Period = ALWAYS
)
data class BackupData(val holidays: List<Period>, val schedules: List<SavedSchedule>)

/** Formato da copia: un txt normal no que as liñas `#@...` levan o resto dos datos. */
object BackupFormat {
    fun encode(d: BackupData): String {
        val out = mutableListOf("# Copia de seguridade de Puntual")
        d.holidays.forEach { out.add("#@festivo;${it.from};${it.to}") }
        d.schedules.forEach { s ->
            out.add("#@horario;${s.name.replace(";", ",")};d:${s.days.sorted().joinToString(",")}")
            if (s.generic) out.add("#@xeral")
            if (s.period != ALWAYS) out.add("#@periodo;${s.period.from};${s.period.to}")
            s.extras.forEach { out.add("#@extra;${it.encode()}") }
            s.colors.forEach { (subject, color) -> out.add("#@cor;$subject;$color") }
            s.changes.forEach { out.add("#@cambio;${it.encode()}") }
            s.tasks.forEach { out.add("#@tarefa;${it.encode()}") }
            out.add(TxtFormat.serialize(s.items))
        }
        return out.joinToString("\n", postfix = "\n")
    }

    fun decode(text: String): BackupData {
        val lines = text.lines().map { it.trim() }
        val holidays = parsePeriods(lines.filter { it.startsWith("#@festivo;") }.joinToString("\n") { it.substringAfter(';').replace(';', '-') })
        val starts = lines.indices.filter { lines[it].startsWith("#@horario;") }
        val schedules = starts.mapIndexed { n, from -> schedule(lines.subList(from, starts.getOrElse(n + 1) { lines.size })) }
        return BackupData(holidays, schedules)
    }

    private fun schedule(block: List<String>): SavedSchedule {
        val head = block.first().split(";")
        val saved = head.getOrElse(2) { "" }
        val items = TxtFormat.parse(block.joinToString("\n"))
        // "d:0,2,4" ou, en copias antigas, "5" ou "7"
        val days = if (saved.startsWith("d:")) saved.drop(2).split(",").mapNotNull { it.toIntOrNull() }.filter { it in 0..6 }.toSet()
            else (if (saved == "7") 0..6 else 0..4).toSet() + items.map { it.day }
        fun tagged(tag: String) = block.filter { it.startsWith(tag) }.map { it.removePrefix(tag) }
        val colors = tagged("#@cor;").map { it.split(";") }.filter { it.size >= 2 }.associate { it[0] to it[1] }
        return SavedSchedule(head.getOrElse(1) { "" }, days.ifEmpty { (0..4).toSet() }, items, colors,
            tagged("#@cambio;").mapNotNull { Change.decode(it) }, tagged("#@tarefa;").mapNotNull { Task.decode(it) }, "#@xeral" in block,
            tagged("#@extra;").mapNotNull { Extra.decode(it) },
            parsePeriods(tagged("#@periodo;").joinToString("\n") { it.replace(';', '-') }).firstOrNull() ?: ALWAYS)
    }
}
