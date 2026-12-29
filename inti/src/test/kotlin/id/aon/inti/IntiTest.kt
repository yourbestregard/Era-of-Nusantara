package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class IntiTest {
    private val peta = Peta.nusantara()

    private fun medanDi(bujur: Float, lintang: Float) =
        peta.medan(Peta.keX(bujur).toInt(), Peta.keY(lintang).toInt())

    @Test fun pulauBesarAdaDiTempatnya() {
        for ((b, l) in listOf(102f to -2f, 110f to -7.3f, 114f to -1f, 120f to -2.5f, 138f to -4f))
            assertNotEquals(Medan.LAUT, medanDi(b, l), "harus daratan: $b,$l")
    }

    @Test fun lautTetapLaut() {
        for ((b, l) in listOf(110f to -4f, 123f to -6.5f, 108f to 3f, 95f to -8f))
            assertTrue(medanDi(b, l) == Medan.LAUT, "harus laut: $b,$l")
    }

    @Test fun ibuKotaDiDataran() {
        for (k in Peta.KERAJAAN)
            assertTrue(peta.medan(k.x.toInt(), k.y.toInt()) == Medan.DATARAN, k.nama)
    }
}
