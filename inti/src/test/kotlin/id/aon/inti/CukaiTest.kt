package id.aon.inti

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Cukai selat, kapal saudagar asing, dan pagar yang dibangun komputer. */
class CukaiTest {
    private fun permainan(vararg kode: String, kendali: Kendali = Kendali.MANUSIA) =
        Permainan(Nusantara.buat(), Susunan(kode.map { Peserta(it, kendali) }, 0, bantuOtomatis = false))

    private fun dermaga(p: Permainan, nomor: Int = 0): Bangunan {
        val (x, y) = p.letakDermaga(nomor, diSelat = true)!!
        return Bangunan(JenisBangunan.DERMAGA, x, y, nomor).also(p::dirikan)
    }

    private fun maju(p: Permainan, detik: Int) = repeat(detik * 10) { p.perbarui(0.1f) }
    private fun emas(p: Permainan, nomor: Int = 0) = p.pihak[nomor].stok[Sumber.EMAS.ordinal]

    @Test fun selatAdaDiLautDanDilewatiSaudagar() {
        val p = permainan("bali")
        assertTrue(p.peta.selat.size >= 25)
        val lewat = HashSet<Selat>()
        for (t in 0..1500) for (k in p.saudagar) {
            val l = k.letak(t.toFloat())
            assertEquals(Medan.LAUT, p.peta.medan(l.x.toInt(), l.y.toInt()), "kapal saudagar ${k.nomor} naik ke darat di ${l.x},${l.y}")
            assertTrue(l.arah in 0..7)
            p.peta.selat.filterTo(lewat) { hypot(it.x - l.x, it.y - l.y) <= 12f }
        }
        for (z in p.peta.selat) {
            assertEquals(Medan.LAUT, p.peta.medan(z.x, z.y), z.nama)
            assertTrue(z in lewat, "${z.nama} tidak dilewati kapal saudagar")
        }
    }

    /** Letaknya hanya bergantung pada waktu, dan ia berlayar tanpa melompat. */
    @Test fun saudagarBerlayarTanpaMelompat() {
        for (k in permainan("bali").saudagar) {
            var lama = k.letak(0f)
            for (i in 1..4000) {
                val l = k.letak(i * 0.5f)
                assertTrue(hypot(l.x - lama.x, l.y - lama.y) < 1f, "kapal ${k.nomor} melompat di detik ${i * 0.5f}")
                lama = l
            }
        }
    }

    @Test fun dermagaDiSelatMemungutCukai() {
        val p = permainan("bali")
        val b = dermaga(p)
        assertEquals("Selat Lombok", p.selatDi(b.x, b.y)!!.nama)
        val awal = emas(p)
        maju(p, 300)
        assertTrue(b.cukai in Cukai.SAUDAGAR * 2..Cukai.SAUDAGAR * 8, "cukai 5 menit: ${b.cukai}")
        assertEquals(b.cukai, emas(p) - awal)
    }

    @Test fun jauhDariSelatTanpaCukai() {
        val p = permainan("mataram")
        assertEquals(null, p.letakDermaga(0, diSelat = true))
        val (x, y) = p.letakDermaga()!!
        val b = Bangunan(JenisBangunan.DERMAGA, x, y, 0).also(p::dirikan)
        assertEquals(null, p.selatDi(x, y))
        maju(p, 200)
        assertEquals(0, b.cukai)
    }

    @Test fun kapalLawanMembayarSekaliTiapLewat() {
        val p = permainan("bali", "selaparang")
        val b = dermaga(p)
        maju(p, 2)
        val t = p.perairan.tujuanSekitar(b.x, b.y + 5, p.perairan.utama, 1).single()
        val kapal = Warga(t % p.peta.lebar + 0.5f, t / p.peta.lebar + 0.5f, JenisUnit.JUNG, 1).also(p::tambah)
        p.pihak[1].stok[Sumber.EMAS.ordinal] = 11
        // Saudagar yang kebetulan lewat tidak ikut dihitung.
        fun dariLawan(detik: Int): Int { val awal = emas(p, 1); maju(p, detik); return awal - emas(p, 1) }
        assertEquals(Cukai.KAPAL, dariLawan(3))
        assertEquals(0, dariLawan(20), "membayar lagi padahal belum pergi")
        val (x, y) = kapal.x to kapal.y
        kapal.x += Cukai.JARI + 20f
        maju(p, 2)
        kapal.x = x; kapal.y = y
        // Perbendaharaannya tinggal tiga keping.
        assertEquals(11 - Cukai.KAPAL, dariLawan(3))
        assertEquals(0, emas(p, 1))
    }

    @Test fun duaDermagaTidakMemungutGanda() {
        val p = permainan("bali", "selaparang")
        val a = dermaga(p)
        p.pihak[0].stok.fill(5000)
        val b = dermaga(p)
        assertTrue(abs(a.x - b.x) + abs(a.y - b.y) > 0)
        val t = p.perairan.tujuanSekitar(a.x, a.y + 5, p.perairan.utama, 1).single()
        Warga(t % p.peta.lebar + 0.5f, t / p.peta.lebar + 0.5f, JenisUnit.JUNG, 1).also(p::tambah)
        p.pihak[1].stok[Sumber.EMAS.ordinal] = 100
        maju(p, 5)
        assertEquals(100 - Cukai.KAPAL, emas(p, 1))
    }

    @Test fun komputerMendirikanDermagaDiSelat() {
        val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("bali", Kendali.KOMPUTER, Kesulitan.SULIT), Peserta("melayu", Kendali.PENJAGA)), 1))
        repeat(9000) { if (p.pihak[0].gedung.none { it.jenis.pesisir && it.selesai && it.cukai > 0 }) p.perbarui(0.1f) }
        val b = p.pihak[0].gedung.first { it.jenis.pesisir }
        assertTrue(p.selatDi(b.x, b.y) != null)
        assertTrue(b.cukai > 0)
    }

    // ---------- pagar komputer ----------

    @Test fun komputerMemagariKotanya() {
        val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("gowa", Kendali.KOMPUTER, Kesulitan.SULIT), Peserta("melayu", Kendali.PENJAGA)), 1))
        val s = p.pihak[0]
        for (i in 1..15000) {
            p.perbarui(0.1f)
            if (i % 10 == 0) p.pihak[1].candi.nyawa = p.pihak[1].candi.nyawaPenuh
        }
        val pagar = s.gedung.filter { it.jenis.dinding && it.selesai && !it.runtuh }
        assertTrue(pagar.size >= 20, "pagarnya hanya ${pagar.size}")
        assertTrue(pagar.any { it.jenis.gerbang }, "tidak bergerbang")
        // Tidak ada warganya yang terkurung atau terkunci di luar.
        val pusat = p.daratan(s.unit.first { !it.prajurit && !it.pegawai && it.didalam == null })
        for (w in s.unit) if (!w.prajurit && !w.pegawai && w.didalam == null) assertEquals(pusat, p.daratan(w))
    }

    @Test fun mudahTidakMemagari() {
        val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("gowa", Kendali.KOMPUTER, Kesulitan.MUDAH), Peserta("melayu", Kendali.PENJAGA)), 1))
        maju(p, 900)
        assertTrue(p.pihak[0].gedung.none { it.jenis.dinding })
    }
}
