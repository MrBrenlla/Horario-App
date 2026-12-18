package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TxtFormatTest {
    @Test fun variosDiasNunhaLinha() {
        val l = TxtFormat.parse("Luns,Mércores;9:15;10:05;Materia;Grupo;12")
        assertEquals(2, l.size)
        assertEquals(0, l[0].day); assertEquals(2, l[1].day)
        assertEquals(555, l[0].start); assertEquals(605, l[0].end)
        assertEquals("Grupo", l[0].detail); assertEquals("12", l[0].room)
    }

    @Test fun ignoraLinhasInvalidas() {
        val txt = listOf("# comentario", "Foo;9:00;10:00;X", "Luns;10:00;9:00;X", "Luns;9:00;10:00;", "", "so texto").joinToString("\n")
        assertTrue(TxtFormat.parse(txt).isEmpty())
    }

    @Test fun columnaOutra() {
        val l = TxtFormat.parse("Martes;12:25;13:15;XD;;;outra")
        assertEquals(1, l.size)
        assertTrue(l[0].other)
        assertFalse(TxtFormat.parse("Martes;12:25;13:15;XD").first().other)
    }

    @Test fun fimDeSemana() {
        assertEquals(5, TxtFormat.parse("Sábado;10:00;11:00;X").first().day)
        assertEquals(6, TxtFormat.parse("Domingo;10:00;11:00;X").first().day)
    }

    @Test fun serializaXuntandoDias() {
        val items = listOf(Item(0, 555, 605, "A", "G", "1"), Item(2, 555, 605, "A", "G", "1"))
        assertEquals("Luns,Mércores;9:15;10:05;A;G;1", TxtFormat.serialize(items))
    }

    @Test fun exportarEImportarDaOMesmo() {
        val txt = "Luns;9:15;10:05;A;G;1\nMartes;9:15;10:05;B;;;outra\nXoves;8:25;9:15;A;G;1"
        val a = TxtFormat.parse(txt)
        val b = TxtFormat.parse(TxtFormat.serialize(a))
        assertEquals(a.toSet(), b.toSet())
    }

    @Test fun rangoSenClases() { assertEquals(480 to 900, scheduleRange(emptyList())) }

    @Test fun rangoComClases() {
        val r = scheduleRange(listOf(Item(0, 505, 555, "A", ""), Item(1, 795, 845, "B", "")))
        assertEquals(505 to 845, r)
    }

    @Test fun etiquetaDeAula() {
        assertEquals("Aula 12", roomLabel("12"))
        assertEquals("Lab 2", roomLabel("Lab 2"))
        assertEquals("", roomLabel(""))
    }

    @Test fun formatoDeHora() {
        assertEquals("9:05", fmtTime(545))
        assertEquals("13:15", fmtTime(795))
    }
}
