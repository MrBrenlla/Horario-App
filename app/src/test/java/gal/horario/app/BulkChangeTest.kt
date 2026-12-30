package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Test

class BulkChangeTest {
    // 20270111 é luns, 20270113 mércores e 20270112 martes
    private val sessions = listOf(Item(0, 540, 590, "A", ""), Item(2, 600, 650, "A", ""))
    private val dates = listOf(20270111, 20270112, 20270113)

    @Test fun aplicaSoNosDiasDaMateria() {
        val r = bulkChange(emptyList(), sessions, dates, Change.CANCEL)
        assertEquals(listOf(20270111, 20270113), r.map { it.date })
    }

    @Test fun substitueEQuita() {
        val cancelled = bulkChange(emptyList(), sessions, dates, Change.CANCEL)
        val room = bulkChange(cancelled, sessions, dates, Change.ROOM, "2")
        assertEquals(listOf(Change.ROOM, Change.ROOM), room.map { it.type })
        assertEquals(0, bulkChange(room, sessions, dates, null).size)
    }

    @Test fun osCambiosNonTocanOsExames() {
        val exam = bulkChange(emptyList(), sessions, dates, Change.EXAM, "E")
        val cancelled = bulkChange(exam, sessions, dates, Change.CANCEL)
        assertEquals(2, bulkChange(cancelled, sessions, dates, null).count { it.type == Change.EXAM })
    }

    @Test fun variasHorasNoMesmoDia() {
        val twice = listOf(Item(0, 540, 590, "A", ""), Item(0, 700, 750, "A", ""))
        assertEquals(listOf(540, 700), slotsOn(twice, listOf(20270111)).map { it.start })
        assertEquals(1, bulkChange(emptyList(), twice.drop(1), listOf(20270111), Change.CANCEL).size)
    }
}
