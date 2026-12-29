package id.aon.inti

import id.aon.inti.jaringan.Penyuruh
import id.aon.inti.jaringan.Perintah
import id.aon.inti.jaringan.jalankan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HubunganTest {
    private val jawa = listOf("mataram", "pajajaran", "majapahit")

    /** [tim] menurut urutan [kode]; semuanya dimainkan manusia kecuali [bot]. */
    private fun permainan(
        kode: List<String> = jawa, tim: List<Int> = emptyList(), ganti: Boolean = true, bot: Set<Int> = emptySet(),
        tingkat: Kesulitan = Kesulitan.SEDANG, saya: Int = 0, kabut: Boolean = true,
    ) = Permainan(
        Nusantara.buat(),
        Susunan(
            kode.mapIndexed { i, k -> Peserta(k, if (i in bot) Kendali.KOMPUTER else Kendali.MANUSIA, tingkat, tim.getOrElse(i) { 0 }) }, saya,
            aturan = Aturan().dengan(Pilihan.GANTI_TIM, ganti).dengan(Pilihan.KABUT, kabut),
        ),
    )

    private fun Permainan.jalan(detik: Float) = apply { repeat((detik * 10).toInt()) { perbarui(0.1f) } }

    private fun Permainan.taruh(jenis: JenisUnit, x: Float, y: Float, nomor: Int) =
        Warga(x, y, jenis, nomor).also { tambah(it); it.posX = x; it.posY = y }

    private fun Permainan.suruh(nomor: Int, jenis: Perintah.Jenis, vararg angka: Int) = Perintah(jenis, emptyList(), *angka).jalankan(this, nomor)

    private fun Permainan.damaikan(a: Int, b: Int) {
        assertEquals(1, suruh(a, Perintah.Jenis.DAMAI, b))
        assertEquals(1, suruh(b, Perintah.Jenis.JAWAB_DAMAI, a, 1))
    }

    private fun Permainan.robohkan(nomor: Int, oleh: Int) {
        val c = pihak[nomor].candi
        repeat(5000) { if (!c.runtuh) gempur(c, pihak[oleh].unit.first()) }
        assertTrue(c.runtuh)
    }

    /** Ujung kiri tanah kering yang jauh dari kota dan kampung mana pun. */
    private fun Permainan.lapangan(jari: Int): Pair<Int, Int> {
        for (y in jari until peta.tinggi - jari) for (x in jari until peta.lebar - jari) {
            if (pihak.any { hypot(it.candi.x - x + 0f, it.candi.y - y + 0f) < 45f } || kampung.any { hypot(it.x - x, it.y - y) < 14f }) continue
            if (satwa.any { hypot(it.badan.x - x, it.badan.y - y) < 14f }) continue
            if ((-3..3).all { dy -> (-1..jari).all { dx -> peta.bisaDilalui(x + dx, y + dy) && peta.medan(x + dx, y + dy) != Medan.SUNGAI } }) return x to y
        }
        error("tidak ada lapangan")
    }

    @Test fun timMenentukanSiapaYangBermusuhan() {
        val p = permainan(tim = listOf(1, 2, 1), ganti = false)
        assertTrue(p.bermusuhan(0, 1) && p.bermusuhan(1, 2) && !p.bermusuhan(0, 2) && !p.bermusuhan(1, 1))
        assertTrue(p.bermusuhan(0, ALAM) && p.bermusuhan(ALAM, 2))
        assertEquals(listOf("Tim A", "Tim B", "Tim A"), (0..2).map { Tim.nama(p.tim(it)) })
        assertEquals(listOf(1), p.lawanDari())
        assertEquals(listOf(1), p.lawanSedaratan())
        // Yang netral melawan semuanya, juga sesama netral.
        val q = permainan(ganti = false)
        assertTrue((0..2).all { a -> (0..2).all { b -> a == b || q.bermusuhan(a, b) } })
    }

    @Test fun sekutuTidakSalingMelukaiDanTidakBisaDiserang() {
        val p = permainan(tim = listOf(1, 2, 1), kabut = false)
        val (x, y) = p.lapangan(12)
        val a = p.taruh(JenisUnit.PRAJURIT, x + 0.5f, y + 0.5f, 0)
        val sekutu = p.taruh(JenisUnit.PRAJURIT, x + 2.5f, y + 0.5f, 2)
        p.jalan(6f)
        assertTrue(a.nyawa == a.nyawaPenuh && sekutu.nyawa == sekutu.nyawaPenuh && a.incaran == null)
        a.terpilih = true
        val s = Penyuruh(p)
        assertEquals(0, s.serang(sekutu))
        assertEquals(0, s.serang(p.pihak[2].candi))
        // Perintah dari HP lain pun diperiksa.
        assertEquals(0, Perintah(Perintah.Jenis.SERANG_UNIT, listOf(a.id), sekutu.id).jalankan(p, 0))
        assertEquals(0, Perintah(Perintah.Jenis.SERANG_GEDUNG, listOf(a.id), p.pihak[2].candi.id).jalankan(p, 0))
        // Lawan yang datang dihadapi berdua.
        val lawan = p.taruh(JenisUnit.PRAJURIT, x + 4.5f, y + 0.5f, 1)
        p.jalan(1f)
        assertTrue(a.incaran === lawan && sekutu.incaran === lawan)
        assertEquals(1, s.serang(lawan))
    }

    @Test fun gerbangTerbukaBagiSekutu() {
        val p = permainan(tim = listOf(1, 2, 1))
        val (x, y) = p.lapangan(12)
        val g = Bangunan(JenisBangunan.GERBANG_KAYU, x + 3, y, 0)
        p.dirikan(g)
        assertTrue(p.peta.bisaDilalui(x + 3, y, 0) && p.peta.bisaDilalui(x + 3, y, 2) && !p.peta.bisaDilalui(x + 3, y, 1))
        // Berdamai membukanya juga, bermusuhan menutupnya lagi.
        p.damaikan(1, 0)
        assertTrue(p.peta.bisaDilalui(x + 3, y, 1))
        assertEquals(1, p.suruh(0, Perintah.Jenis.MUSUH, 1))
        p.jalan(Hubungan.LAMA_RETAK - 1f)
        assertTrue(p.peta.bisaDilalui(x + 3, y, 1) && !p.bermusuhan(0, 1))
        p.jalan(2f)
        assertTrue(p.bermusuhan(0, 1) && !p.peta.bisaDilalui(x + 3, y, 1))
    }

    @Test fun sekutuBerbagiPandangan() {
        val p = permainan(tim = listOf(1, 2, 1)).jalan(1f)
        val sekutu = p.pihak[2].candi
        val lawan = p.pihak[1].candi
        assertTrue(p.tampak(sekutu) && p.terlihat(sekutu.x + 0f, sekutu.y + 0f))
        assertTrue(p.pihak[2].unit.filter { !it.tidur }.all { p.tampak(it) })
        assertTrue(!p.tampak(lawan) && !p.terlihat(lawan.x + 0f, lawan.y + 0f))
        // Pasukan sekutu yang melihat kota lawan memperlihatkannya kepada kita.
        p.taruh(JenisUnit.PRAJURIT, lawan.x + 4.5f, lawan.y + 0.5f, 2)
        p.jalan(0.6f)
        assertTrue(p.tampak(lawan) && p.musuh.any { it.pihak == 1 && p.tampak(it) })
    }

    @Test fun damaiPerluDisetujuiBermusuhanTidak() {
        val p = permainan().jalan(1f)
        assertEquals(0, p.suruh(1, Perintah.Jenis.JAWAB_DAMAI, 0, 1), "belum ada tawaran")
        assertEquals(1, p.suruh(0, Perintah.Jenis.DAMAI, 1))
        assertEquals(0, p.suruh(0, Perintah.Jenis.DAMAI, 1), "tawarannya belum dijawab")
        assertTrue(p.tawaranDamai(0, 1) > 0f && p.bermusuhan(0, 1))
        assertEquals(Bunyi.DAMAI_DIAJUKAN, p.kejadian.last().bunyi)
        assertEquals(0 to 1, p.kejadian.last().let { it.pihak to it.ke })
        assertEquals(1, p.suruh(1, Perintah.Jenis.JAWAB_DAMAI, 0, 0))
        assertTrue(p.bermusuhan(0, 1))
        assertTrue(p.alasanTidakBisaDamai(1) != null, "sesudah ditolak ada jedanya")
        p.jalan(Hubungan.JEDA_DITOLAK + 1f)
        p.damaikan(0, 1)
        assertTrue(!p.bermusuhan(0, 1) && !p.bermusuhan(1, 0) && p.bermusuhan(0, 2))
        assertEquals(1, p.tim(0)); assertEquals(1, p.tim(1)); assertEquals(0, p.tim(2))
        // Bermusuhan cukup dinyatakan satu pihak.
        assertEquals(1, p.suruh(1, Perintah.Jenis.MUSUH, 0))
        assertTrue(p.sisaDamai(0, 1) > 0f && !p.bermusuhan(0, 1))
        p.jalan(Hubungan.LAMA_RETAK + 0.5f)
        assertTrue(p.bermusuhan(0, 1))
        assertEquals(listOf(0, 0, 0), (0..2).map { p.tim(it) })
    }

    @Test fun tawaranYangDibiarkanHangusDanYangBerbalasLangsungBerlaku() {
        val p = permainan().jalan(1f)
        p.suruh(0, Perintah.Jenis.DAMAI, 1)
        p.jalan(Hubungan.LAMA_TAWARAN + 0.5f)
        assertEquals(0f, p.tawaranDamai(0, 1))
        assertTrue(p.bermusuhan(0, 1))
        p.suruh(1, Perintah.Jenis.DAMAI, 0)
        // Yang ditawari ikut mengajukan: artinya setuju, walau tawarannya sendiri barusan hangus.
        assertEquals(1, p.suruh(0, Perintah.Jenis.DAMAI, 1))
        assertTrue(!p.bermusuhan(0, 1))
        // Berdamai lagi sebelum permusuhan yang dinyatakan berlaku membatalkannya.
        p.suruh(0, Perintah.Jenis.MUSUH, 1)
        assertEquals(null, p.alasanTidakBisaDamai(0, 1))
        p.damaikan(1, 0)
        p.jalan(Hubungan.LAMA_RETAK + 1f)
        assertTrue(!p.bermusuhan(0, 1))
    }

    @Test fun tanpaPilihannyaTimTetap() {
        val p = permainan(tim = listOf(1, 1, 2), ganti = false).jalan(1f)
        assertEquals(Hubungan.TETAP, p.alasanTidakBisaDamai(2))
        assertEquals(Hubungan.TETAP, p.alasanTidakBisaMusuh(1))
        assertEquals(0, p.suruh(0, Perintah.Jenis.DAMAI, 2))
        assertEquals(0, p.suruh(0, Perintah.Jenis.MUSUH, 1))
        val s = Penyuruh(p)
        assertTrue(!s.damai(2) && !s.musuhi(1) && !s.jawabDamai(2, true))
        // Nomor kerajaan yang tidak ada diabaikan.
        val q = permainan()
        for (n in listOf(-1, 3, 99, 0)) for (j in listOf(Perintah.Jenis.DAMAI, Perintah.Jenis.MUSUH)) assertEquals(0, q.suruh(0, j, n))
        for (n in listOf(-1, 3, 0)) assertEquals(0, q.suruh(0, Perintah.Jenis.JAWAB_DAMAI, n, 1))
    }

    @Test fun timBergabungBilaSemuanyaSudahBerdamai() {
        val kode = jawa + listOf("bali")
        val p = permainan(kode, tim = listOf(1, 1, 2, 0)).jalan(1f)
        p.damaikan(0, 2)
        // Kerajaan 1 masih bermusuhan dengan 2, jadi timnya belum bergabung.
        assertEquals(listOf(1, 1, 2, 0), (0..3).map { p.tim(it) })
        p.damaikan(1, 2)
        assertEquals(listOf(1, 1, 1, 0), (0..3).map { p.tim(it) })
        p.suruh(2, Perintah.Jenis.MUSUH, 0)
        p.jalan(Hubungan.LAMA_RETAK + 0.5f)
        // Yang mengingkari keluar dari timnya; dengan kerajaan 1 ia masih berdamai.
        assertEquals(listOf(1, 1, 0, 0), (0..3).map { p.tim(it) })
        assertTrue(p.bermusuhan(0, 2) && !p.bermusuhan(1, 2))
        // Runtuhnya yang menghalangi membuat sisanya bersatu.
        p.robohkan(0, 2)
        assertEquals(listOf(1, 1), listOf(1, 2).map { p.tim(it) })
        assertEquals(null, p.hasil)
    }

    @Test fun timMenangBersama() {
        val p = permainan(tim = listOf(1, 2, 1), ganti = false).jalan(1f)
        p.robohkan(1, 0)
        assertTrue(p.hasil != null)
        assertTrue(p.menang(0) && p.menang(2) && !p.menang(1))
        assertTrue(p.kejadian.any { it.bunyi == Bunyi.MENANG })
        // Yang gugur lebih dulu ikut menang bersama timnya.
        val q = permainan(tim = listOf(1, 2, 1), ganti = false).jalan(1f)
        q.robohkan(0, 1)
        assertEquals(null, q.hasil)
        q.robohkan(1, 2)
        assertEquals(2, q.hasil)
        assertTrue(q.menang(0) && q.menang(2) && !q.menang(1))
    }

    @Test fun damaiDenganLawanTerakhirMengakhiriPerang() {
        val p = permainan(listOf("mataram", "pajajaran")).jalan(1f)
        assertTrue(p.damaiMengakhiri(1))
        assertTrue(!permainan().damaiMengakhiri(1))
        p.damaikan(0, 1)
        assertTrue(p.hasil != null)
        assertTrue(p.menang(0) && p.menang(1))
        // Semua setim sejak awal: tidak ada yang dimenangkan, permainannya terus berjalan.
        val q = permainan(listOf("mataram", "pajajaran"), tim = listOf(3, 3)).jalan(3f)
        assertEquals(null, q.hasil)
    }

    @Test fun berdamaiMenghentikanSeranganYangBerlangsung() {
        val p = permainan(kabut = false)
        val (x, y) = p.lapangan(12)
        val a = p.taruh(JenisUnit.PEMANAH, x + 0.5f, y + 0.5f, 0)
        val b = p.taruh(JenisUnit.PRAJURIT, x + 5.5f, y + 0.5f, 1)
        p.jalan(1.5f)
        assertTrue(a.incaran === b && b.incaran === a)
        p.damaikan(0, 1)
        val nyawa = b.nyawa
        assertTrue(a.incaran == null && b.incaran == null)
        // Panah yang masih melayang tidak melukai lagi.
        p.jalan(5f)
        assertTrue(b.nyawa >= nyawa && a.incaran == null && b.incaran == null)
    }

    @Test fun kampungTidakDiperebutkanSekutu() {
        val p = permainan(tim = listOf(1, 2, 1))
        val k = p.kampung.first { d -> p.pihak.all { hypot(it.candi.x - d.x, it.candi.y - d.y) > 30f } }
        fun datang(nomor: Int, n: Int) = List(n) { i -> p.taruh(JenisUnit.PRAJURIT, k.x + 2f + i * 0.4f, k.y + nomor * 0.4f, nomor) }
        val kita = datang(0, 3)
        val sekutu = datang(2, 1)
        p.jalan(2f)
        assertTrue(!k.bentrok && k.perebut == 0)
        var n = 0
        while (k.pemegang < 0 && n++ < 200) p.jalan(1f)
        assertEquals(0, k.pemegang)
        // Sekutu yang ditinggal berjaga tidak merebutnya.
        for (w in kita) w.nyawa = 0
        p.jalan(20f)
        assertTrue(k.pemegang == 0 && k.perebut < 0 && sekutu[0].nyawa > 0)
        datang(1, 1)
        p.jalan(0.6f)
        assertTrue(k.bentrok)
    }

    @Test fun tuahMembantuSekutuDanMerugikanLawan() {
        val p = permainan(tim = listOf(1, 2, 1))
        val (x, y) = p.lapangan(12)
        val w = (0..2).map { p.taruh(JenisUnit.PRAJURIT, x + 2f + it, y + 0.5f, it) }
        p.kesaktian.aktif.add(TuahAktif(0, JenisTuah.PERISAI, x + 3f, y + 0.5f, 0f, 0f).also { it.umur = 1f })
        assertEquals(listOf(JenisTuah.PERISAI, null, JenisTuah.PERISAI), w.map { p.pengaruhTuah(it) })
        p.kesaktian.aktif.clear()
        p.kesaktian.aktif.add(TuahAktif(0, JenisTuah.KUTUKAN, x + 3f, y + 0.5f, 0f, 0f).also { it.umur = 1f })
        assertEquals(listOf(null, JenisTuah.KUTUKAN, null), w.map { p.pengaruhTuah(it) })
    }

    @Test fun simpananMenyimpanHubungannya() {
        fun baru() = permainan(jawa + "bali", tim = listOf(0, 0, 3, 3), bot = setOf(1, 2, 3))
        val p = baru().jalan(30f)
        p.damaikan(0, 1)
        p.suruh(2, Perintah.Jenis.MUSUH, 3)
        p.suruh(0, Perintah.Jenis.DAMAI, 2)
        p.jalan(2f)
        val isi = Simpanan.baca(Simpanan.tulis(floatArrayOf(1f), p))!!
        assertEquals(listOf(0, 0, 3, 3), isi.susunan.peserta.map { it.tim })
        assertTrue(isi.susunan.aturan.gantiTim)
        val q = Permainan(Nusantara.buat(), isi.susunan)
        assertTrue(q.pulihkan(isi.data))
        assertTrue(!q.bermusuhan(0, 1) && q.tim(0) == 1 && q.sisaDamai(2, 3) > 0f && q.tawaranDamai(0, 2) > 0f)
        assertEquals(p.cap(), q.cap())
        p.jalan(60f); q.jalan(60f)
        assertEquals(p.cap(), q.cap())
        assertTrue(q.bermusuhan(2, 3))
    }

    @Test fun statistikMenyebutKeadaanTiapKerajaan() {
        val p = permainan(tim = listOf(1, 2, 1)).jalan(1f)
        val s = p.statistik(2)
        assertEquals(1, s.tim)
        assertEquals(Zaman.WANUA, s.zaman)
        assertTrue(s.penduduk in 1..s.kapasitas && s.warga > 0 && s.bangunan > 0 && s.kekuatan > 0 && !s.kalah)
        assertEquals(p.kapasitas(2), s.kapasitas)
        p.robohkan(1, 0)
        assertTrue(p.statistik(1).let { it.kalah && it.warga == 0 && it.kekuatan == 0 })
    }

    @Test fun komputerMenimbangTawaranDamai() {
        var sebab: Penolakan? = null
        fun jawaban(p: Permainan): Boolean {
            p.suruh(0, Perintah.Jenis.DAMAI, 1)
            p.jalan(1f)
            assertTrue(p.tawaranDamai(0, 1) > 0f, "dijawab seketika")
            repeat(80) { p.jalan(0.1f); p.kejadian.firstOrNull { it.bunyi == Bunyi.DAMAI_DITOLAK }?.let { sebab = it.sebab } }
            assertEquals(0f, p.tawaranDamai(0, 1))
            return !p.bermusuhan(0, 1)
        }
        // Masih ada dua lawan lain: mau. Lawan satu-satunya: tidak mau.
        assertTrue(jawaban(permainan(jawa + "bali", bot = setOf(1, 2, 3), tingkat = Kesulitan.MUDAH).jalan(1f)))
        val berdua = permainan(listOf("mataram", "pajajaran"), bot = setOf(1)).jalan(1f)
        assertTrue(!jawaban(berdua))
        assertEquals(Penolakan.TERAKHIR, sebab)
        // Yang pernah dikhianati tidak mau lagi.
        val p = permainan(jawa + "bali", bot = setOf(1, 2, 3), tingkat = Kesulitan.MUDAH).jalan(1f)
        assertTrue(jawaban(p))
        p.suruh(0, Perintah.Jenis.MUSUH, 1)
        p.jalan(Hubungan.LAMA_RETAK + 1f)
        assertTrue(!jawaban(p))
        assertEquals(Penolakan.DENDAM, sebab)
    }

    @Test fun komputerSetimTidakSalingMenyerangDanMenangBersama() {
        val p = permainan(listOf("bima", "bali", "gowa"), tim = listOf(1, 1, 2), ganti = false, bot = setOf(0, 1, 2), tingkat = Kesulitan.SANGAT_SULIT, saya = -1)
        while (p.hasil == null && p.waktu < 60f * 45f) {
            p.jalan(5f)
            assertTrue(p.pihak[0].unit.none { it.incaran?.pihak == 1 || it.incaranGedung?.pihak == 1 })
            assertTrue(p.pihak[1].unit.none { it.incaran?.pihak == 0 || it.incaranGedung?.pihak == 0 })
        }
        assertTrue(p.hasil != null, "belum selesai pada ${p.waktu}")
        assertEquals(p.menang(0), p.menang(1))
    }

    @Test fun komputerMembantuSekutuYangDiserang() {
        val p = permainan(tim = listOf(1, 2, 1), ganti = false, bot = setOf(2), tingkat = Kesulitan.SULIT).jalan(1f)
        val b = p.pihak[2]
        repeat(8) { p.taruh(JenisUnit.PRAJURIT, b.candi.x + 0.5f + it * 0.3f, b.candi.y + b.candi.setengahY + 1.5f, 2) }
        val c = p.pihak[0].candi
        repeat(3) { p.taruh(JenisUnit.PRAJURIT, c.x + 5.5f + it * 0.5f, c.y + 1.5f, 1) }
        val musuh = p.pihak[1].unit.filter { it.tempur }
        for (w in musuh) { w.incaranGedung = c }
        var berangkat = 0
        repeat(40) {
            p.jalan(1f)
            berangkat = maxOf(berangkat, b.unit.count { it.tempur && hypot(it.posX - c.x, it.posY - c.y) < 6f })
        }
        assertTrue(berangkat in 2..5, "yang berangkat $berangkat")
        for (w in musuh) w.nyawa = 0
        p.jalan(Permainan.DETIK_AMAN + 5f)
        assertEquals(0, b.unit.count { it.tempur && hypot(it.posX - c.x, it.posY - c.y) < 6f }, "tidak pulang")
    }

    @Test fun komputerBerdamaiMenarikSerangannya() {
        val p = permainan(jawa + "bali", bot = setOf(1), tingkat = Kesulitan.SULIT).jalan(1f)
        val b = p.pihak[1]
        val k = b.komputer!!
        k.incaran = 0
        val w = p.taruh(JenisUnit.PRAJURIT, p.pihak[0].candi.x + 5.5f, p.pihak[0].candi.y + 1.5f, 1).also { it.menyerbu = true; it.incaranGedung = p.pihak[0].candi }
        w.posX = b.candi.x + 0.5f; w.posY = b.candi.y + b.candi.setengahY + 1.5f
        p.hubungan.ajukan(0, 1)
        assertTrue(p.hubungan.jawab(1, 0, true))
        assertTrue(!w.menyerbu && w.incaranGedung == null && k.incaran != 0)
        p.jalan(20f)
        assertTrue(k.incaran != 0 && hypot(w.x - p.pihak[0].candi.x, w.y - p.pihak[0].candi.y) > 12f, "tidak pulang")
    }
}
