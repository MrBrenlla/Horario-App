package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ExamsTest {
    private fun exam(date: Int) = Change(date, 540, Change.EXAM, "A", "Exame")

    @Test fun ordenaDeTodosOsHorariosSenOPasado() {
        val list = upcomingExams(listOf(
            "1" to listOf(exam(20270120), exam(20261201), Change(20270105, 540, Change.CANCEL, "A")),
            "2" to listOf(exam(20270111))), 20261231)
        assertEquals(listOf("2", "1"), list.map { it.scheduleId })
    }

    @Test fun contaDiasCambiandoDeAno() {
        assertEquals(0, daysUntil(20261231, 20261231))
        assertEquals(4, daysUntil(20261231, 20270104))
    }
}
