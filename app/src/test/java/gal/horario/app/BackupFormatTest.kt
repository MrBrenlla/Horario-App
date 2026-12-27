package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatTest {
    @Test fun gardaERecupera() {
        val s = SavedSchedule("H", setOf(0, 2), listOf(Item(0, 540, 590, "A", "")), mapOf("A" to "#FF0000"),
            listOf(Change(20270111, 540, Change.ROOM, "A", "2")), listOf(Task("A", "Ler")), generic = true)
        val data = BackupData(listOf(Period(20261222, 20270107)), listOf(s))
        assertEquals(data, BackupFormat.decode(BackupFormat.encode(data)))
    }

    @Test fun leCopiasAntigas() {
        assertEquals((0..6).toSet(), BackupFormat.decode("#@horario;H;7").schedules[0].days)
    }
}
