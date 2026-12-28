package id.aon.inti

import id.aon.inti.jaringan.Penyuruh
import id.aon.inti.jaringan.Perintah
import id.aon.inti.jaringan.jalankan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KabutTest {
    private fun permainan(vararg kode: String = arrayOf("sriwijaya", "melayu"), kabut: Boolean = true, saya: Int = 0) =
        Permainan(Nusantara.buat(), Susunan(kode.map { Peserta(it, Kendali.MANUSIA) }, saya, aturan = Aturan().dengan(Pilihan.KABUT, kabut)))

    private fun Permainan.jalan(detik: Float) = apply { repeat((detik * 10).toInt()) { perbarui(0.1f) } }

    private fun Permainan.sampai(saat: Float) = apply { while (waktu < saat) perbarui(0.1f) }

    /** Ujung kiri tanah kering sepanjang [jari] petak yang jauh dari kota mana pun. */
    private fun Permainan.lapangan(jari: Int): Pair<Int, Int> {
        for (y in jari until peta.tinggi - jari) for (x in jari until peta.lebar - jari) {
            if (pihak.any { hypot(it.candi.x - x + 0f, it.candi.y - y + 0f) < 45f } || kampung.any { hypot(it.x - x, it.y - y) < 14f }) continue
            if (satwa.any { hypot(it.badan.x - x, it.badan.y - y) < 14f }) continue
            if ((-2..2).all { dy -> (-1..jari).all { dx -> peta.bisaDilalui(x + dx, y + dy) && peta.medan(x + dx, y + dy) != Medan.SUNGAI } }) return x to y
        }
        error("tidak ada lapangan")
    }

    private fun Permainan.taruh(jenis: JenisUnit, x: Float, y: Float, nomor: Int) =
        Warga(x, y, jenis, nomor).also { tambah(it); it.posX = x; it.posY = y }

    @Test fun kotaLawanGelapSampaiDidatangi() {
        val p = permainan().jalan(1f)
        val lawan = p.pihak[1].candi
        assertTrue(p.dikenal(p.candi.x + 0f, p.candi.y + 0f) && p.terlihat(p.candi.x + 0f, p.candi.y + 0f))
        assertTrue(!p.dikenal(lawan.x + 0f, lawan.y + 0f) && !p.tampak(lawan))
        assertTrue(p.musuh.none { p.tampak(it) })
        // Didatangi seorang prajurit: terlihat. Sesudah ia pergi: tetap dikenal, tetapi orangnya tidak tampak lagi.
        val w = p.taruh(JenisUnit.PRAJURIT, lawan.x + 4.5f, lawan.y + 0.5f, 0)
        p.jalan(0.6f)
        assertTrue(p.tampak(lawan) && p.terlihat(lawan.x + 0f, lawan.y + 0f))
        assertTrue(p.musuh.any { p.tampak(it) })
        w.nyawa = 0
        p.jalan(1.2f)
        assertTrue(p.tampak(lawan) && p.dikenal(lawan.x + 0f, lawan.y + 0f) && !p.terlihat(lawan.x + 0f, lawan.y + 0f))
        assertTrue(p.musuh.none { p.tampak(it) })
    }

    @Test fun tanpaKabutDanPenontonMelihatSemua() {
        for (p in listOf(permainan(kabut = false), permainan(saya = -1))) {
            p.jalan(1f)
            assertTrue(p.musuh.all { p.tampak(it) } && p.bangunanMusuh.all { p.tampak(it) })
            assertTrue(p.terlihat(1f, 1f))
        }
    }

    @Test fun yangTidakTampakTidakBisaDiserang() {
        val p = permainan().jalan(1f)
        val prajurit = p.taruh(JenisUnit.PRAJURIT, p.candi.x + 4.5f, p.candi.y + 0.5f, 0).also { it.terpilih = true }
        assertEquals(0, Penyuruh(p).serang(p.musuh.first()))
        assertEquals(null, prajurit.incaran)
    }

    @Test fun malamMenyempitkanPandanganTetapiOborTampakDariJauh() {
        val p = permainan()
        val (x, y) = p.lapangan(9)
        p.taruh(JenisUnit.PRAJURIT, x + 0.5f, y + 0.5f, 0)
        p.jalan(1f)
        assertTrue(p.terlihat(x + 7f, y + 0f))
        p.sampai(Permainan.DETIK_SIANG + 2f)
        assertTrue(!p.terlihat(x + 7f, y + 0f) && p.terlihat(x + 4f, y + 0f))
        val o = p.taruh(JenisUnit.PRAJURIT, x + 7.5f, y + 0.5f, 1)
        p.jalan(0.6f)
        assertTrue(p.tampak(o), "obornya tidak terlihat")
    }

    @Test fun oborHanyaDipadamkanDiMalamHari() {
        val p = permainan()
        val (x, y) = p.lapangan(9)
        val w = p.taruh(JenisUnit.PRAJURIT, x + 0.5f, y + 0.5f, 0)
        val padam = Perintah(Perintah.Jenis.OBOR, listOf(w.id), 1)
        assertEquals(0, padam.jalankan(p, 0))
        p.sampai(Permainan.DETIK_SIANG + 1f)
        assertEquals(1, Perintah.baca(padam.tulis())!!.jalankan(p, 0))
        assertEquals(0, padam.jalankan(p, 0))
        assertTrue(w.padam)
        assertEquals(0, Perintah(Perintah.Jenis.OBOR, p.warga(0).filter { !it.prajurit }.map { it.id }, 1).jalankan(p, 0))
        // Pagi hari semuanya kembali seperti biasa.
        p.sampai(Permainan.DETIK_SIANG + Permainan.DETIK_MALAM + 1f)
        assertTrue(!w.padam)
    }

    @Test fun pasukanTanpaOborBaruKetahuanDariDekat() {
        val p = permainan()
        val (x, y) = p.lapangan(9)
        val penjaga = p.taruh(JenisUnit.PEMANAH, x + 0.5f, y + 0.5f, 0)
        p.sampai(Permainan.DETIK_SIANG + 1f)
        val penyergap = p.taruh(JenisUnit.PENDEKAR, x + 5.5f, y + 0.5f, 1)
        assertEquals(1, p.padamkan(listOf(penyergap), true))
        p.jalan(2f)
        assertTrue(!p.tampak(penyergap) && penjaga.incaran == null, "pemanah melihat dalam gelap")
        assertTrue(p.menyergap(penyergap))
        // Berjalan mendekat lebih pelan daripada biasa, dan ketahuan sekitar tiga petak dari penjaganya.
        p.suruhSerang(listOf(penyergap), penjaga, null)
        var jauh = 9f
        while (penjaga.incaran == null && penjaga.nyawa == penjaga.nyawaPenuh && p.waktu < Permainan.DETIK_SIANG + 30f) {
            p.perbarui(0.1f)
            jauh = hypot(penyergap.x - penjaga.x, penyergap.y - penjaga.y)
        }
        assertTrue(jauh <= Kabut.JARAK_PERGOK + 0.1f, "ketahuan sejauh $jauh")
    }

    @Test fun seranganPertamaDariGelapLebihKuat() {
        fun luka(padam: Boolean): Int {
            val p = permainan()
            val (x, y) = p.lapangan(9)
            val korban = p.taruh(JenisUnit.GAJAH, x + 0.5f, y + 0.5f, 0)
            p.sampai(Permainan.DETIK_SIANG + 1f)
            val penyergap = p.taruh(JenisUnit.PENDEKAR, x + 6.5f, y + 0.5f, 1)
            if (padam) p.padamkan(listOf(penyergap), true)
            p.jalan(1f)
            val utuh = korban.nyawa
            p.lukaiUntukUji(korban, penyergap)
            val pertama = utuh - korban.nyawa
            p.lukaiUntukUji(korban, penyergap)
            // Serangan kedua sudah diketahui lawannya.
            assertTrue(utuh - pertama - korban.nyawa <= pertama)
            assertTrue(p.tampak(penyergap))
            return pertama
        }
        assertTrue(luka(true) > luka(false), "${luka(true)} lawan ${luka(false)}")
    }

    @Test fun oborKotaDanMenaraMenerangiPenyergap() {
        val p = permainan()
        val (x, y) = p.lapangan(9)
        val menara = Bangunan(JenisBangunan.MENARA, x, y, 0).also { p.dirikan(it) }
        p.sampai(Permainan.DETIK_SIANG + 1f)
        val penyergap = p.taruh(JenisUnit.PRAJURIT, x + 7.5f, y + 0.5f, 1)
        p.padamkan(listOf(penyergap), true)
        p.jalan(1f)
        assertTrue(!p.tampak(penyergap), "menara melihat terlalu jauh")
        penyergap.x = menara.x + 5.5f
        p.jalan(0.6f)
        assertTrue(p.tampak(penyergap))
    }

    @Test fun simpananMengingatYangSudahDidatangi() {
        val p = permainan().jalan(5f)
        val q = permainan()
        assertTrue(q.pulihkan(p.simpan()))
        for (i in 0 until p.peta.lebar * p.peta.tinggi) for (n in 0..1) {
            val x = i % p.peta.lebar
            val y = i / p.peta.lebar
            assertEquals(p.kabut.pernah(x, y, n), q.kabut.pernah(x, y, n))
        }
        assertTrue(q.terlihat(q.candi.x + 0f, q.candi.y + 0f))
    }

    @Test fun komputerMengendapDiMalamHari() {
        val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("sriwijaya", Kendali.KOMPUTER, Kesulitan.SULIT), Peserta("melayu", Kendali.PENJAGA)), 1))
        p.sampai(Permainan.DETIK_SIANG - 20f)
        val c = p.pihak[0].candi
        val regu = List(4) { p.taruh(JenisUnit.PRAJURIT, c.x + 4.5f + it % 2, c.y + 4.5f + it / 2, 0) }
        regu.forEach { it.menyerbu = true }
        p.sampai(Permainan.DETIK_SIANG + 3f)
        assertTrue(regu.all { it.padam || it.incaran != null || it.incaranGedung != null })
    }
}
