package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Test

class OverlapTest {
    private fun item(s: Int, e: Int) = Item(0, s, e, "$s-$e", "")

    @Test fun separaAsQueSePisan() {
        val g = overlapGroups(listOf(item(540, 600), item(570, 630), item(600, 660), item(700, 750)))
        assertEquals(2, g.size); assertEquals(2, g[0].lanes.size); assertEquals(2, g[0].lanes[0].size)
        assertEquals(540, g[0].start); assertEquals(660, g[0].end); assertEquals(1, g[1].lanes.size)
    }

    @Test fun seguidasNonContanComoSolapadas() {
        assertEquals(2, overlapGroups(listOf(item(540, 600), item(600, 660))).size)
    }

    @Test fun colocaEnCarrisAsCoincidentes() {
        val p = placements(listOf(item(540, 600), item(540, 600), item(700, 750)))
        assertEquals(listOf(2, 2, 1), p.map { it.lanes })
    }
}
