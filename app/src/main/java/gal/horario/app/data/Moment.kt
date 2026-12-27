package gal.horario.app

import java.util.Calendar

/** Día da semana (0 = luns) e minuto do día. */
data class Moment(val dow: Int, val minute: Int) {
    companion object {
        fun dayOfWeek(cal: Calendar) = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        fun now(): Moment {
            val c = Calendar.getInstance()
            return Moment(dayOfWeek(c), c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE))
        }
    }
}
