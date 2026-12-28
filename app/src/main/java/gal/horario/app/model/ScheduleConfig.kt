package gal.horario.app

/** Opcións configurables dun horario (o nome vai aparte). Os valores por defecto son os dun horario novo. */
data class ScheduleConfig(
    val days: Set<Int> = (0..4).toSet(), val generic: Boolean = false,
    val period: Period = ALWAYS, val main: Boolean = false
)
