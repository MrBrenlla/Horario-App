package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PeriodsTest {
    @Test fun leOrdenaEIgnoraLinhasMalas() {
        val l = parsePeriods("20270110-20270108\nmal\n20261222-20270107")
        assertEquals(listOf(Period(20261222, 20270107), Period(20270108, 20270110)), l)
    }

    @Test fun incluaOsExtremos() {
        val p = Period(20261222, 20270107)
        assertTrue(20261222 in p); assertTrue(20270107 in p); assertFalse(20270108 in p)
    }

    @Test fun xuntaDiasSeguidosCambiandoDeAno() {
        val dates = datesBetween(20270102, 20261230) + 20270110
        assertEquals(listOf(Period(20261230, 20270102), Period(20270110, 20270110)), toPeriods(dates))
    }
}
