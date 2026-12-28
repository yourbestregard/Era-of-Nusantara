package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DatuTest {
    private val nyala = Aturan().dengan(Pilihan.DATU, true)

    private fun permainan(vararg kode: String = arrayOf("sriwijaya", "melayu"), kendali: Kendali = Kendali.MANUSIA, tingkat: Kesulitan = Kesulitan.SEDANG, aturan: Aturan = nyala) =
        Permainan(Nusantara.buat(), Susunan(kode.map { Peserta(it, kendali, tingkat) }, if (kendali == Kendali.KOMPUTER) -1 else 0, aturan = aturan))

    private fun Permainan.jalan(detik: Float) = apply { repeat((detik * 10).toInt()) { perbarui(0.1f) } }

    private fun Permainan.taruh(jenis: JenisUnit, x: Float, y: Float, nomor: Int) =
        Warga(x, y, jenis, nomor).also { tambah(it); it.posX = x; it.posY = y }

    @Test fun tiapKerajaanMendapatSatuDatu() {
        val p = permainan("sriwijaya", "melayu", "gowa")
        for (n in 0..2) {
            assertEquals(1, p.warga(n).count { it.jenis == JenisUnit.DATU })
            // Tidak memakan tempat tinggal, dan warganya tetap sebanyak biasanya.
            assertEquals(p.warga(n).size - 1, p.penduduk(n))
        }
        val biasa = permainan(aturan = Aturan())
        assertEquals(null, biasa.datu())
        assertEquals(biasa.penduduk(0), p.penduduk(0))
        assertEquals("Dapunta Hyang Sriwijaya", p.sebutanDatu(0))
        assertEquals(DaftarKerajaan.semua.size, DaftarKerajaan.semua.count { it.penguasa.isNotBlank() })
    }

    @Test fun kerajaanRuntuhBilaDatunyaGugur() {
        val p = permainan("sriwijaya", "melayu", "gowa").jalan(1f)
        p.datu(1)!!.nyawa = 0
        p.jalan(0.2f)
        assertTrue(p.kalah(1) && p.datuGugur(1) && p.hasil == null)
        assertTrue(p.warga(1).isEmpty() && p.catatan(1).runtuh > 0f)
        assertEquals(0, p.kekuatan(1))
        p.datu(2)!!.nyawa = 0
        p.jalan(0.2f)
        assertEquals(0, p.hasil)
    }

    /** Pemenangnya tetap satu walaupun kedua datu gugur di langkah yang sama. */
    @Test fun keduaDatuGugurBersamaan() {
        val p = permainan().jalan(1f)
        for (n in 0..1) p.datu(n)!!.nyawa = 0
        p.jalan(0.2f)
        assertEquals(1, p.hasil)
        assertTrue(!p.kalah(1))
    }

    @Test fun candiRobohTetapBerartiKalah() {
        val p = permainan().jalan(1f)
        val c = p.pihak[1].candi
        val gajah = p.taruh(JenisUnit.GAJAH, c.x + 3.5f, c.y + 0.5f, 0)
        c.nyawa = 1
        p.gempur(c, gajah)
        assertTrue(p.kalah(1) && !p.datuGugur(1))
        assertEquals(1, p.catatan(0).merobohkan)
    }

    @Test fun pasukanDiDekatDatuLebihKuat() {
        val p = permainan().jalan(1f)
        val d = p.datu()!!
        val prajurit = p.taruh(JenisUnit.PRAJURIT, d.x + 2f, d.y, 0)
        val lawan = p.taruh(JenisUnit.PRAJURIT, d.x + 3f, d.y, 1)
        val dekat = p.kerusakan(prajurit, lawan)
        assertTrue(p.disemangati(prajurit) && !p.disemangati(d) && !p.disemangati(lawan))
        d.x += Datu.JARI + 4f
        assertTrue(!p.disemangati(prajurit))
        assertEquals(11, dekat)
        assertEquals(9, p.kerusakan(prajurit, lawan))
    }

    @Test fun komputerMenjagaDatunya() {
        val p = permainan("sriwijaya", "melayu", tingkat = Kesulitan.SULIT).jalan(1f)
        p.ubahKendali(1, Kendali.KOMPUTER, Kesulitan.SULIT)
        val d = p.datu(1)!!
        val c = p.pihak[1].candi
        // Terpancing jauh dari kotanya: ia pulang.
        val (x, y) = generateSequence(18) { it + 1 }.flatMap { r -> sequenceOf(c.x + r to c.y, c.x - r to c.y, c.x to c.y + r, c.x to c.y - r) }
            .first { (x, y) -> p.peta.bisaDilalui(x, y) && p.sekota(p.pihak[1], x, y) }
        d.x = x + 0.5f
        d.y = y + 0.5f
        p.jalan(40f)
        assertTrue(hypot(d.x - c.x, d.y - c.y) < 10f, "datu masih di luar kota")
        // Terluka dan dikepung: berlindung di menara atau candinya, lalu keluar sesudah aman.
        val m = p.pihak[1].let { s ->
            s.bangunGratis = true
            val (mx, my) = (4..12).flatMap { r -> (-r..r).flatMap { dy -> (-r..r).map { dx -> c.x + dx to c.y + dy } } }
                .first { (mx, my) -> p.bisaBangun(JenisBangunan.MENARA, mx, my, 1) }
            p.suruhBangun(s, JenisBangunan.MENARA, mx, my, emptyList())
            s.gedung.last().also { it.kemajuan = it.jenis.lamaBangun }
        }
        assertTrue(m.selesai)
        d.nyawa = d.nyawaPenuh / 3
        val pengepung = List(4) { p.taruh(JenisUnit.PRAJURIT, d.x + 5f, d.y + it * 0.5f, 0).also { w -> w.nyawa = 100000 } }
        var berlindung = false
        repeat(150) { p.jalan(0.1f); if (d.didalam === m || d.didalam === p.pihak[1].candi) berlindung = true }
        assertTrue(berlindung, "datu tidak berlindung")
        for (w in pengepung) w.nyawa = 0
        for (w in p.warga(0)) if (w.tempur && w.jenis != JenisUnit.DATU) w.nyawa = 0
        p.jalan(25f)
        assertTrue(d.didalam == null && d.nyawa > 0)
    }

    @Test fun komputerMengincarDatuYangTerlihat() {
        val p = permainan("sriwijaya", "melayu").jalan(1f)
        p.ubahKendali(1, Kendali.KOMPUTER, Kesulitan.SULIT)
        val s = p.pihak[1]
        s.komputer!!.incaran = 0
        val d = p.datu(0)!!
        val penyerbu = p.taruh(JenisUnit.PRAJURIT, d.x + 8f, d.y, 1).also { it.menyerbu = true }
        penyerbu.incaranGedung = p.candi
        p.jalan(1.5f)
        assertTrue(penyerbu.incaran === d || penyerbu.incaran?.tempur == true)
    }

    @Test fun tersimpanBesertaCatatannya() {
        val p = permainan("sriwijaya", "melayu", kendali = Kendali.KOMPUTER).jalan(200f)
        val q = permainan("sriwijaya", "melayu", kendali = Kendali.KOMPUTER)
        assertTrue(q.pulihkan(p.simpan()))
        assertEquals(p.cap(), q.cap())
        for (n in 0..1) {
            assertEquals(p.catatan(n).kekuatan, q.catatan(n).kekuatan)
            assertEquals(p.catatan(n).jumlahTerkumpul, q.catatan(n).jumlahTerkumpul)
            assertTrue(p.catatan(n).jumlahTerkumpul > 100 && p.catatan(n).dilatih > 0)
            assertEquals(p.datu(n)!!.id, q.datu(n)!!.id)
        }
        p.jalan(30f)
        q.jalan(30f)
        assertEquals(p.cap(), q.cap())
    }

    @Test fun riwayatPanjangDirapatkan() {
        val p = permainan(aturan = Aturan())
        repeat(5000) { p.riwayat.majukan(1f) }
        val titik = p.catatan(0).kekuatan
        assertTrue(titik.size in 60..Riwayat.TITIK_MAKS)
        assertEquals(80f, p.selangRiwayat)
        // Rentangnya tetap seluruh permainan.
        assertTrue(kotlin.math.abs((titik.size - 1) * p.selangRiwayat - 5000f) <= p.selangRiwayat)
    }

    @Test fun gelarMenurutYangPalingMenonjol() {
        val p = permainan("sriwijaya", "melayu").jalan(1f)
        assertEquals("Tetua Wanua", Gelar.dari(p, 0).nama)
        p.catatan(0).niaga = 900
        p.catatan(0).mengalahkan = 31
        p.catatan(1).mengalahkan = 60
        assertEquals("Saudagar Agung", Gelar.dari(p, 0).nama)
        assertEquals("Senapati Agung", Gelar.dari(p, 1).nama)
        val besar = permainan("sriwijaya", "melayu", "gowa", "bali", "bima").jalan(1f)
        for (n in 1..4) besar.datu(n)!!.nyawa = 0
        besar.jalan(0.2f)
        assertEquals("Pemersatu Nusantara", Gelar.dari(besar, 0).nama)
    }

    /** Perang antar komputer dengan pilihan ini tetap selesai, dan tidak langsung karena datunya nekat. */
    @Test fun perangKomputerSelesai() {
        val p = permainan("sriwijaya", "melayu", kendali = Kendali.KOMPUTER, tingkat = Kesulitan.SULIT)
        while (p.hasil == null && p.waktu < 5400f) p.perbarui(0.1f)
        val kalah = (0..1).firstOrNull { p.kalah(it) }
        println("perang datu: ${lamaMain(p.waktu)}, kalah $kalah, datu gugur ${kalah?.let(p::datuGugur)}, dikalahkan ${(0..1).map { p.catatan(it).mengalahkan }}, gelar ${(0..1).map { Gelar.dari(p, it).nama }}")
        assertTrue(p.hasil != null, "perang tidak selesai")
        assertTrue(p.waktu > 330f)
    }
}
