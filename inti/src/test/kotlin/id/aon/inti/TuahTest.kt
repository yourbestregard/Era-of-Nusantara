package id.aon.inti

import id.aon.inti.jaringan.Penyuruh
import id.aon.inti.jaringan.Perintah
import id.aon.inti.jaringan.jalankan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TuahTest {
    private val polos = Aturan.POLOS.dengan(Pilihan.TUAH, true)

    private fun permainan(vararg kode: String, kendali: Kendali = Kendali.MANUSIA, aturan: Aturan = polos) =
        Permainan(Nusantara.buat(), Susunan(kode.mapIndexed { i, k -> Peserta(k, if (i == 0) Kendali.MANUSIA else kendali, Kesulitan.SULIT) }, aturan = aturan))

    private fun Permainan.jalan(detik: Float) = apply { repeat((detik * 10 + 0.5f).toInt()) { perbarui(0.1f) } }

    /** Kerajaan [nomor] sudah Kemaharajaan dan tuahnya terisi penuh. */
    private fun Permainan.siap(nomor: Int = 0) = apply { pihak[nomor].zaman = Zaman.KEMAHARAJAAN; pihak[nomor].tuah = Tuah.LAMA_ISI; perbarui(0.1f) }

    private fun Permainan.taruh(jenis: JenisUnit, x: Float, y: Float, nomor: Int) =
        Warga(x, y, jenis, nomor).also { tambah(it); it.posX = x; it.posY = y }

    /** Tempat lapang di dekat kota [nomor], jauh dari bangunan. */
    private fun Permainan.lapang(nomor: Int = 0): Pair<Int, Int> {
        val c = pihak[nomor].candi
        for (r in 14..40) for (dy in -r..r) for (dx in -r..r) {
            if (maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) != r) continue
            val x = c.x + dx
            val y = c.y + dy
            if ((-3..3).all { b -> (-3..3).all { a -> peta.bisaDilalui(x + a, y + b, nomor) && peta.medan(x + a, y + b) == Medan.DATARAN } }) return x to y
        }
        error("Tidak ada tempat lapang")
    }

    private val sebutan = JenisTuah.values().associateWith { j -> Tuah.semua.first { it.jenis == j }.kode }

    @Test fun tiapKerajaanPunyaTuah() {
        assertEquals(DaftarKerajaan.semua.map { it.kode }.toSet(), Tuah.semua.map { it.kode }.toSet())
        assertEquals(Tuah.semua.size, Tuah.semua.map { it.nama }.toSet().size)
        for (j in JenisTuah.values()) assertTrue(Tuah.semua.count { it.jenis == j } >= 3, j.nama)
        assertEquals(JenisTuah.KUTUKAN, Tuah.dari("sriwijaya")!!.jenis)
        assertEquals(JenisTuah.AMUK, Tuah.dari("melayu")!!.jenis)
    }

    @Test fun terisiSejakKemaharajaan() {
        val p = permainan("sriwijaya", "melayu").jalan(5f)
        assertEquals(null, p.sisaTuah())
        assertTrue("Kemaharajaan" in p.alasanTidakBisaTuah()!!)
        p.pihak[0].zaman = Zaman.KEMAHARAJAAN
        p.jalan(10f)
        assertTrue(p.sisaTuah()!! in 349f..351f)
        assertEquals(null, p.sisaTuah(1))
        assertTrue("5:5" in p.alasanTidakBisaTuah()!!, p.alasanTidakBisaTuah()!!)
        p.pihak[0].tuah = Tuah.LAMA_ISI - 0.05f
        p.perbarui(0.1f)
        assertEquals(1, p.kejadian.count { it.bunyi == Bunyi.TUAH_SIAP && it.pihak == 0 })
        assertEquals(null, p.alasanTidakBisaTuah())
        assertEquals(0f, p.sisaTuah())
        p.perbarui(0.1f)
        assertTrue(p.kejadian.none { it.bunyi == Bunyi.TUAH_SIAP })
        // Dilepas, lalu mengisi lagi dari awal.
        val (x, y) = p.lapang()
        assertTrue(p.lepaskanTuah(x, y) && !p.lepaskanTuah(x, y))
        assertEquals(Tuah.LAMA_ISI, p.sisaTuah())
        assertEquals(1, p.tuahAktif.size)
        p.jalan(Tuah.ABA_ABA + JenisTuah.KUTUKAN.lama + 0.5f)
        assertTrue(p.tuahAktif.isEmpty())
    }

    @Test fun bisaDimatikan() {
        assertTrue(Pilihan.TUAH.bawaan && Aturan().tuah)
        val p = permainan("sriwijaya", "melayu", aturan = Aturan.POLOS).siap()
        assertTrue(p.tuah() == null && p.sisaTuah() == null && p.alasanTidakBisaTuah() != null)
        assertTrue(!p.lepaskanTuah(p.candi.x, p.candi.y) && p.tuahAktif.isEmpty())
    }

    @Test fun hanyaKeDaerahYangDikenal() {
        val p = permainan("melayu", "gowa", aturan = polos.dengan(Pilihan.KABUT, true)).siap()
        val jauh = p.pihak[1].candi
        assertTrue(p.alasanTidakBisaTuah(jauh.x, jauh.y) != null && !p.lepaskanTuah(jauh.x, jauh.y))
        assertTrue(p.alasanTidakBisaTuah(-1, 5) != null)
        assertEquals(null, p.alasanTidakBisaTuah(p.candi.x, p.candi.y))
        // Kawanan gajah tidak berlari di laut, tetapi badai boleh ke sana.
        val q = permainan("melayu", "gowa").siap()
        val laut = (0 until q.peta.lebar * q.peta.tinggi).first { q.peta.medan(it % q.peta.lebar, it / q.peta.lebar) == Medan.LAUT }
        assertTrue("laut" in q.alasanTidakBisaTuah(laut % q.peta.lebar, laut / q.peta.lebar)!!)
        assertEquals(null, permainan("ternate", "gowa").siap().alasanTidakBisaTuah(laut % q.peta.lebar, laut / q.peta.lebar))
    }

    @Test fun kutukanMelemahkanLawanSaja() {
        val p = permainan(sebutan.getValue(JenisTuah.KUTUKAN), "melayu").siap()
        val (x, y) = p.lapang()
        val lawan = p.taruh(JenisUnit.PRAJURIT, x + 1.5f, y + 0.5f, 1)
        val kawan = p.taruh(JenisUnit.PRAJURIT, x - 1.5f, y + 0.5f, 0)
        val luka = p.kerusakan(lawan, kawan)
        val balas = p.kerusakan(kawan, lawan)
        assertTrue(p.lepaskanTuah(x, y))
        // Selama aba-aba belum terasa.
        assertEquals(luka, p.kerusakan(lawan, kawan))
        assertEquals(null, p.pengaruhTuah(lawan))
        lawan.jalur.clear(); kawan.nyawa = 9999; lawan.nyawa = 9999
        p.jalan(Tuah.ABA_ABA + 0.2f)
        assertEquals(JenisTuah.KUTUKAN, p.pengaruhTuah(lawan))
        assertEquals(null, p.pengaruhTuah(kawan))
        assertTrue(p.kerusakan(lawan, kawan) in (luka * 0.55f).toInt()..(luka * 0.65f).toInt() + 1)
        assertEquals(balas, p.kerusakan(kawan, lawan))
    }

    @Test fun perisaiMelindungiOrangDanBangunan() {
        val p = permainan(sebutan.getValue(JenisTuah.PERISAI), "melayu").siap()
        val c = p.candi
        val kawan = p.taruh(JenisUnit.PRAJURIT, c.x + 4.5f, c.y + 0.5f, 0)
        val gajah = p.taruh(JenisUnit.GAJAH, c.x + 5.5f, c.y + 0.5f, 1)
        fun gempur(): Int { val n = c.nyawa; p.gempur(c, gajah); return (n - c.nyawa).also { c.nyawa = n } }
        val luka = p.kerusakan(gajah, kawan)
        val hancur = gempur()
        assertTrue(p.lepaskanTuah(c.x, c.y))
        gajah.nyawa = 9999; kawan.nyawa = 9999
        p.jalan(Tuah.ABA_ABA + 0.2f)
        assertTrue(p.kerusakan(gajah, kawan) in (luka * 0.35f).toInt()..(luka * 0.45f).toInt() + 1, "$luka ${p.kerusakan(gajah, kawan)}")
        assertTrue(gempur() in (hancur * 0.35f).toInt()..(hancur * 0.45f).toInt() + 1)
        p.jalan(JenisTuah.PERISAI.lama)
        assertEquals(hancur, gempur())
    }

    @Test fun pemulihanMenyembuhkanMilikSendiri() {
        val p = permainan(sebutan.getValue(JenisTuah.PEMULIHAN), "melayu").siap()
        val (x, y) = p.lapang()
        val kawan = p.taruh(JenisUnit.PRAJURIT, x + 0.5f, y + 0.5f, 0)
        val jauh = p.taruh(JenisUnit.PRAJURIT, x + 0.5f + JenisTuah.PEMULIHAN.jari + 2f, y + 0.5f, 0)
        for (w in listOf(kawan, jauh)) { w.nyawa = 1; w.racun = 0f }
        kawan.racun = 60f; kawan.dayaRacun = 0
        assertTrue(p.lepaskanTuah(x, y))
        kawan.racun = 0f
        p.jalan(Tuah.ABA_ABA + JenisTuah.PEMULIHAN.lama + 0.3f)
        assertTrue(kawan.nyawa >= kawan.nyawaPenuh * 0.68f, "${kawan.nyawa}/${kawan.nyawaPenuh}")
        assertTrue(jauh.nyawa < kawan.nyawa / 2, "${jauh.nyawa}")
    }

    /** Kawanan melukai berat yang di jalurnya, tetapi yang utuh tidak gugur; yang di sampingnya selamat. */
    @Test fun amukMenerjangSatuJalur() {
        val p = permainan("melayu", "sriwijaya").siap()
        val (x, y) = p.lapang()
        val t = p.rancanganTuah(x, y)!!
        val kena = p.taruh(JenisUnit.PRAJURIT, x + 0.5f, y + 0.5f, 1)
        val samping = p.taruh(JenisUnit.PRAJURIT, x + 0.5f - t.uy * 3.2f, y + 0.5f + t.ux * 3.2f, 1)
        val kawan = p.taruh(JenisUnit.PRAJURIT, x + 0.5f + t.ux, y + 0.5f + t.uy, 0)
        assertTrue(t.mencakup(kena.x, kena.y) && !t.mencakup(samping.x, samping.y))
        val sebelum = Triple(kena.nyawa, samping.nyawa, kawan.nyawa)
        assertTrue(p.lepaskanTuah(x, y))
        // Orang tidak saling memukul selama percobaan ini.
        repeat(((Tuah.ABA_ABA + JenisTuah.AMUK.lama) * 10).toInt() + 2) {
            for (w in listOf(kena, samping, kawan)) { w.incaran = null; w.jalur.clear() }
            p.kesaktian.majukan(0.1f)
        }
        assertTrue(kena.nyawa in 1..(sebelum.first * 0.45f).toInt(), "${kena.nyawa}/${sebelum.first}")
        assertEquals(sebelum.second, samping.nyawa)
        assertEquals(sebelum.third, kawan.nyawa)
        assertTrue(p.tuahAktif.isEmpty())
    }

    /** Bangunan pusat dan datu tidak pernah jatuh karena tuah, betapa pun lemahnya. */
    @Test fun tuahTidakMenjatuhkanKerajaan() {
        for (kode in listOf("melayu", "ternate")) {
            val p = permainan(kode, "sriwijaya", aturan = polos.dengan(Pilihan.DATU, true)).siap()
            val c = p.pihak[1].candi
            c.nyawa = 3
            val datu = p.datu(1)!!
            datu.x = c.x + 0.5f; datu.y = c.y + 2.5f; datu.nyawa = 2
            val rumah = p.pihak[1].gedung.first { it !== c && !it.runtuh && it.nyawa > 0 }
            assertTrue(p.lepaskanTuah(c.x, c.y))
            repeat(300) { p.kesaktian.majukan(0.1f) }
            assertEquals(1, c.nyawa)
            assertEquals(1, datu.nyawa)
            assertTrue(!p.kalah(1) && p.hasil == null)
            assertTrue(rumah.nyawa <= rumah.nyawaPenuh)
        }
    }

    @Test fun badaiMerusakKapal() {
        val p = permainan("ternate", "gowa").siap()
        val l = p.perairan.utama
        val petak = (0 until p.peta.lebar * p.peta.tinggi).first { p.perairan.nomorDaratan(it) == l && p.perairan.lepasPantai(it) }
        val (x, y) = petak % p.peta.lebar to petak / p.peta.lebar
        val kapal = p.taruh(JenisUnit.LANCARAN, x + 0.5f, y + 0.5f, 1)
        val penuh = kapal.nyawa
        assertTrue(p.lepaskanTuah(x, y))
        repeat(((Tuah.ABA_ABA + JenisTuah.BADAI.lama) * 10).toInt() + 2) { p.kesaktian.majukan(0.1f) }
        assertTrue(kapal.nyawa in 1..(penuh * 0.25f).toInt(), "${kapal.nyawa}/$penuh")
    }

    /** Perintahnya lewat jalan yang sama dengan main bersama. */
    @Test fun perintahTuah() {
        val p = permainan("sriwijaya", "melayu").siap().siap(1)
        val (x, y) = p.lapang()
        var kiriman = ""
        assertTrue(Penyuruh(p) { kiriman = it }.tuah(x, y))
        assertTrue(p.tuahAktif.isEmpty())
        assertEquals(1, Perintah.baca(kiriman)!!.jalankan(p, 0))
        assertEquals(0, p.tuahAktif.single().pihak)
        assertEquals(0, Perintah.baca(kiriman)!!.jalankan(p, 0))
        assertTrue(!Penyuruh(p).tuah(x, y))
        // Kerajaan lain juga bisa, dan petak di luar peta ditolak.
        assertEquals(0, Perintah.baca("tu;;-4,9")?.jalankan(p, 1) ?: 0)
        assertEquals(1, Perintah.baca("tu;;$x,$y")!!.jalankan(p, 1))
    }

    @Test fun tersimpanDanBerjalanSama() {
        val p = permainan("melayu", "sriwijaya", kendali = Kendali.KOMPUTER, aturan = Aturan()).siap().siap(1)
        p.pihak[1].tuah = 100f
        val (x, y) = p.lapang()
        repeat(6) { p.taruh(JenisUnit.PRAJURIT, x + it * 0.8f, y + 0.5f, 1) }
        assertTrue(p.lepaskanTuah(x, y))
        p.jalan(5f)
        val q = Permainan(Nusantara.buat(), p.susunan)
        assertTrue(q.pulihkan(p.simpan()))
        assertEquals(p.cap(), q.cap())
        assertEquals(1, q.tuahAktif.size)
        p.jalan(30f); q.jalan(30f)
        assertEquals(p.cap(), q.cap())
        assertTrue(q.pihak[1].tuah > 130f)
    }

    @Test fun komputerMelepasnyaKeGerombolan() {
        for (kode in sebutan.filterKeys { it != JenisTuah.PEMULIHAN && it != JenisTuah.PERISAI }.values) {
            val p = permainan("melayu".takeIf { it != kode } ?: "bali", kode, kendali = Kendali.KOMPUTER, aturan = polos).siap(1)
            val c = p.pihak[1].candi
            repeat(8) { p.taruh(JenisUnit.PRAJURIT, c.x + 4.5f + it % 3, c.y + 3.5f + it / 3, 0).nyawa = 9999 }
            var ada = false
            repeat(60) { p.perbarui(0.1f); ada = ada || p.tuahAktif.any { it.pihak == 1 } }
            assertTrue(ada, kode)
        }
    }

    @Test fun komputerMelindungiDanMemulihkan() {
        val p = permainan("melayu", sebutan.getValue(JenisTuah.PERISAI), kendali = Kendali.KOMPUTER).siap(1)
        val c = p.pihak[1].candi
        repeat(8) { p.taruh(JenisUnit.PRAJURIT, c.x + 4.5f + it % 3, c.y + 3.5f + it / 3, 0).nyawa = 9999 }
        c.nyawa -= 50
        var ada = false
        repeat(60) { p.perbarui(0.1f); ada = ada || p.tuahAktif.any { it.pihak == 1 } }
        assertTrue(ada, "perisai")
        val q = permainan("melayu", sebutan.getValue(JenisTuah.PEMULIHAN), kendali = Kendali.KOMPUTER).siap(1)
        val d = q.pihak[1].candi
        q.jalan(3f)
        assertTrue(q.tuahAktif.isEmpty(), "tidak dihamburkan")
        repeat(8) { q.taruh(JenisUnit.PRAJURIT, d.x + 4.5f + it % 3, d.y + 3.5f + it / 3, 1).nyawa = 10 }
        ada = false
        repeat(60) { q.perbarui(0.1f); ada = ada || q.tuahAktif.any { it.pihak == 1 } }
        assertTrue(ada, "pemulihan")
    }

    /** Tingkat Sulit menyingkir selama aba-aba; Mudah tidak. */
    @Test fun komputerMenyingkirDariTuahLawan() {
        fun tertinggal(tingkat: Kesulitan): Int {
            val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("ternate", Kendali.MANUSIA), Peserta("sriwijaya", Kendali.KOMPUTER, tingkat)), aturan = polos)).siap()
            val (x, y) = p.lapang(1)
            val regu = List(6) { p.taruh(JenisUnit.PRAJURIT, x - 1f + it % 3, y - 0.5f + it / 3, 1) }
            assertTrue(p.lepaskanTuah(x, y))
            val t = p.tuahAktif.single()
            p.jalan(Tuah.ABA_ABA + 6f)
            return regu.count { t.mencakup(it.x, it.y) }
        }
        assertEquals(0, tertinggal(Kesulitan.SULIT))
        assertEquals(6, tertinggal(Kesulitan.MUDAH))
    }
}
