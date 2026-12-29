package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MusimTest {
    private fun permainan() = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("sriwijaya", Kendali.MANUSIA), Peserta("melayu", Kendali.PENJAGA)), 0))

    @Test fun musimBergantiTiapDuaHari() {
        assertEquals(Musim.KEMARAU, Musim.saat(0f))
        assertEquals(Musim.KEMARAU, Musim.saat(Musim.LAMA - 1f))
        assertEquals(Musim.HUJAN, Musim.saat(Musim.LAMA + 1f))
        assertEquals(Musim.KEMARAU, Musim.saat(2 * Musim.LAMA + 1f))
        // Hujan hanya turun di musimnya, langsung di awal, dan kadang reda.
        val lebat = (0 until (2 * Musim.LAMA).toInt()).map { Musim.lebat(it + 0.5f) }
        assertTrue(lebat.take(Musim.LAMA.toInt()).all { it == 0f })
        assertTrue(lebat[Musim.LAMA.toInt() + 20] == 1f)
        assertTrue(lebat.drop(Musim.LAMA.toInt()).any { it == 0f } && lebat.all { it in 0f..1f })
        for (i in 1 until lebat.size) assertTrue(kotlin.math.abs(lebat[i] - lebat[i - 1]) < 0.2f, "hujannya meloncat pada $i")
    }

    /** Peta kecil dengan sungai tegak di tengah dan satu jembatan jauh di bawahnya. */
    private fun bersungai(jembatan: Boolean): Peta {
        val peta = Peta(40, 40, Array(1600) { if (it % 40 in 19..20) Medan.SUNGAI else Medan.DATARAN }, emptyList())
        if (jembatan) for (x in 18..21) peta.jalanTanah[34 * 40 + x] = true
        return peta
    }

    @Test fun sungaiYangMeluapDihindari() {
        val peta = bersungai(jembatan = true)
        val jalur = Jalur(peta)
        fun basah() = jalur.cari(10 * 40 + 10, 10 * 40 + 30).count { peta.medan(it % 40, it / 40) == Medan.SUNGAI && !peta.jalanTanah[it] }
        assertTrue(basah() > 0, "di musim kemarau berenang saja")
        peta.sungaiMeluap = true
        assertEquals(0, basah(), "jembatannya tidak dipakai")
        // Tanpa jembatan tetap ada jalan, supaya tidak ada yang terkurung.
        assertTrue(Jalur(bersungai(jembatan = false).also { it.sungaiMeluap = true }).cari(10 * 40 + 10, 10 * 40 + 30).isNotEmpty())
    }

    @Test fun arusMelukaiYangBerenangTetapiTidakMenenggelamkan() {
        val p = permainan()
        p.waktu = Musim.LAMA
        val petak = (0 until p.peta.lebar * p.peta.tinggi).first { t ->
            val x = t % p.peta.lebar
            val y = t / p.peta.lebar
            p.peta.medan(x, y) == Medan.SUNGAI && p.peta.bisaDilalui(x, y) && p.pihak.all { hypot(it.candi.x - x + 0f, it.candi.y - y + 0f) > 40f }
        }
        fun taruh(jenis: JenisUnit) = Warga(petak % p.peta.lebar + 0.5f, petak / p.peta.lebar + 0.5f, jenis, 0).also { p.tambah(it) }
        val prajurit = taruh(JenisUnit.PRAJURIT)
        val puhawang = taruh(JenisUnit.PUHAWANG)
        repeat(100) { p.perbarui(0.1f); prajurit.x = petak % p.peta.lebar + 0.5f; prajurit.y = petak / p.peta.lebar + 0.5f; prajurit.jalur.clear() }
        assertTrue(p.peta.sungaiMeluap)
        assertTrue(prajurit.nyawa in prajurit.nyawaPenuh - 24..prajurit.nyawaPenuh - 14, "nyawanya ${prajurit.nyawa}")
        assertEquals(puhawang.nyawaPenuh, puhawang.nyawa)
        prajurit.nyawa = 2
        repeat(50) { p.perbarui(0.1f); prajurit.x = petak % p.peta.lebar + 0.5f; prajurit.y = petak / p.peta.lebar + 0.5f; prajurit.jalur.clear() }
        assertEquals(1, prajurit.nyawa)
    }

    @Test fun ladangLebihCepatDipanenSaatHujan() {
        fun hasil(mulai: Float): Int {
            val p = permainan()
            p.waktu = mulai
            p.bangunGratis = true
            val (x, y) = p.letakTerdekat(JenisBangunan.LADANG, p.candi.x + 5, p.candi.y)!!
            val w = p.warga(0).first { !it.prajurit }
            val b = p.suruhBangun(p.pihak[0], JenisBangunan.LADANG, x, y, listOf(w))!!
            b.kemajuan = b.jenis.lamaBangun
            p.suruhGarap(listOf(w), b)
            repeat(1000) { p.perbarui(0.1f) }
            return b.isiPenuh - b.isi
        }
        val kemarau = hasil(1f)
        val hujan = hasil(Musim.LAMA + 1f)
        assertTrue(hujan > kemarau * 1.1f, "kemarau $kemarau, hujan $hujan")
    }

    @Test fun pergantianMusimDikabarkan() {
        val p = permainan()
        p.waktu = Musim.LAMA - 0.5f
        val kabar = (1..20).flatMap { p.perbarui(0.1f); p.kejadian.map { it.bunyi } }
        assertEquals(1, kabar.count { it == Bunyi.MUSIM })
        val q = permainan()
        assertTrue(q.pulihkan(p.simpan()))
        assertTrue(q.peta.sungaiMeluap)
        q.perbarui(0.1f)
        assertTrue(q.kejadian.none { it.bunyi == Bunyi.MUSIM }, "dikabarkan lagi sesudah dibuka")
    }
}
