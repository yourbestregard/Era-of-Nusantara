package id.aon.inti

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Paket menyerbu dan mengepung: penunggang kuda, pembawa tameng, juru api, dan cetbang darat. */
class KepungTest {
    /** Tanah datar tanpa siapa pun, dua kerajaan di zaman tertinggi; [kendali] milik pihak 1. */
    private fun arena(kendali: Kendali = Kendali.MANUSIA, kesulitan: Kesulitan = Kesulitan.SEDANG): Permainan {
        val kota = listOf(Kerajaan("sriwijaya", 6f, 20f), Kerajaan("melayu", LEBAR - 7f, 20f))
        val p = Permainan(
            Peta(LEBAR, TINGGI, Array(LEBAR * TINGGI) { Medan.DATARAN }, kota, kota.map { Benda("candi_${it.kode}", it.x.toInt(), it.y.toInt(), 1, 1) }),
            Susunan(listOf(Peserta("sriwijaya", Kendali.MANUSIA), Peserta("melayu", kendali, kesulitan)), 0, bantuOtomatis = false),
        )
        p.pihak.forEach { it.unit.clear(); it.zaman = Zaman.KEMAHARAJAAN }
        return p
    }

    private fun taruh(p: Permainan, jenis: JenisUnit, x: Int, y: Int, pihak: Int = 0) =
        Warga(x + 0.5f, y + 0.5f, jenis, pihak).also { p.tambah(it) }

    private fun gedung(p: Permainan, jenis: JenisBangunan, x: Int, y: Int, pihak: Int = 1) = Bangunan(jenis, x, y, pihak).also { p.dirikan(it) }

    private fun maju(p: Permainan, detik: Float) = repeat((detik * 20).toInt()) { p.perbarui(0.05f) }
    private fun hujan(p: Permainan) { p.waktu = Musim.LAMA + 1f; p.perbarui(0.05f) }

    private fun harga(j: JenisUnit) = Latihan.values().first { it.unit == j }.biaya.sumOf { it.second }

    /** Regu campuran seharga [modal] tiap sisi, berhadapan; mengembalikan bagian nyawa yang tersisa di tiap sisi. */
    private fun adu(kiri: List<JenisUnit>, kanan: List<JenisUnit>): Pair<Float, Float> {
        val p = arena()
        // Yang menembak dari jauh di belakang.
        fun barisan(isi: List<JenisUnit>, x: Int, mundur: Int, pihak: Int) = isi.sortedBy { it.jangkau }.mapIndexed { i, j -> taruh(p, j, x + i / 7 * mundur, 17 + i % 7, pihak) }
        val a = barisan(kiri, 28, -1, 0)
        val b = barisan(kanan, 40, 1, 1)
        fun arahkan(dari: List<Warga>, ke: List<Warga>) {
            for (w in dari) if (w.nyawa > 0 && w.incaran == null) w.incaran = ke.filter { it.nyawa > 0 && p.bisaMelawan(w, it) }.minByOrNull { hypot(it.x - w.x, it.y - w.y) }
        }
        var n = 0
        while (a.any { it.nyawa > 0 } && b.any { it.nyawa > 0 } && n++ < 3000) { arahkan(a, b); arahkan(b, a); p.perbarui(0.05f) }
        fun sisa(l: List<Warga>) = l.sumOf { maxOf(0, it.nyawa) } / l.sumOf { it.nyawaPenuh }.toFloat()
        return sisa(a) to sisa(b)
    }

    private fun seharga(j: JenisUnit, modal: Int = 1500) = List((modal + harga(j) / 2) / harga(j)) { j }

    private fun menang(a: JenisUnit, b: JenisUnit) = menang(seharga(a), seharga(b), "${a.nama} harus mengalahkan ${b.nama}")
    private fun menang(a: List<JenisUnit>, b: List<JenisUnit>, pesan: String) {
        // Dari kedua sisi, sebab letak awalnya sedikit berpengaruh.
        val (kita, mereka) = adu(a, b).let { (x, y) -> adu(b, a).let { (u, v) -> x + v to y + u } }
        assertTrue(kita > mereka, "$pesan: $kita lawan $mereka")
    }

    @Test fun tiapSatuanPunyaPenangkal() {
        menang(JenisUnit.KUDA, JenisUnit.PEMANAH)
        menang(JenisUnit.PRAJURIT, JenisUnit.KUDA)
        menang(JenisUnit.PENDEKAR, JenisUnit.TAMENG)
        menang(JenisUnit.KUDA, JenisUnit.CETBANG_DARAT)
        menang(JenisUnit.PENDEKAR, JenisUnit.CETBANG_DARAT)
        for (j in listOf(JenisUnit.PRAJURIT, JenisUnit.PEMANAH, JenisUnit.PENDEKAR, JenisUnit.KUDA)) menang(j, JenisUnit.JURU_API)
        // Tameng berguna bila ada yang dilindunginya.
        val campur = List(4) { JenisUnit.TAMENG } + List(13) { JenisUnit.PEMANAH }
        menang(campur, seharga(JenisUnit.PEMANAH), "pemanah bertameng harus mengalahkan pemanah saja")
        menang(seharga(JenisUnit.PRAJURIT), campur, "prajurit harus mengalahkan pemanah bertameng")
    }

    @Test fun tamengMenahanPanahDanMenaraBagiKawannya() {
        fun luka(dari: JenisUnit, ke: JenisUnit, tameng: Int?): Int {
            val p = arena()
            val a = taruh(p, dari, 30, 20)
            val b = taruh(p, ke, 34, 20, 1)
            if (tameng != null) taruh(p, JenisUnit.TAMENG, 35, 21, tameng)
            p.perbarui(0.001f)
            return p.kerusakan(a, b)
        }
        val biasa = luka(JenisUnit.PEMANAH, JenisUnit.PENDEKAR, null)
        val terlindung = luka(JenisUnit.PEMANAH, JenisUnit.PENDEKAR, 1)
        assertTrue(abs(biasa * JenisUnit.TAHAN_TAMENG - terlindung) <= 1f, "$biasa menjadi $terlindung")
        assertEquals(biasa, luka(JenisUnit.PEMANAH, JenisUnit.PENDEKAR, 0), "tameng lawan ikut melindungi")
        // Pukulan dan peluru meriam tidak tertahan; tameng tidak berlipat melindungi sesamanya.
        for (j in listOf(JenisUnit.PRAJURIT, JenisUnit.CETBANG_DARAT)) assertEquals(luka(j, JenisUnit.PENDEKAR, null), luka(j, JenisUnit.PENDEKAR, 1), j.nama)
        assertEquals(luka(JenisUnit.PEMANAH, JenisUnit.TAMENG, null), luka(JenisUnit.PEMANAH, JenisUnit.TAMENG, 1))

        fun olehMenara(bertameng: Boolean): Int {
            val p = arena()
            gedung(p, JenisBangunan.MENARA, 30, 20)
            val w = taruh(p, JenisUnit.PENDEKAR, 34, 20)
            if (bertameng) taruh(p, JenisUnit.TAMENG, 37, 20)
            while (w.nyawa == w.nyawaPenuh) p.perbarui(0.05f)
            return w.nyawaPenuh - w.nyawa
        }
        assertTrue(olehMenara(true) < olehMenara(false), "menara tidak tertahan")
    }

    @Test fun cetbangDipasangDuluDanMenembakLebihJauhDaripadaMenara() {
        val p = arena()
        val menara = gedung(p, JenisBangunan.MENARA, 40, 20)
        val w = taruh(p, JenisUnit.CETBANG_DARAT, 25, 20)
        p.pilih(w)
        assertEquals(1, p.serang(menara))
        while (w.berjalan || w.pasang == 0f) p.perbarui(0.05f)
        val berhenti = p.waktu
        assertTrue(!w.terpasang)
        while (p.panah.isEmpty()) p.perbarui(0.05f)
        assertTrue(p.waktu - berhenti >= w.jenis.lamaPasang - 0.1f, "menembak ${p.waktu - berhenti} detik sesudah berhenti")
        assertTrue(p.panah.single().peluru)
        while (!menara.runtuh) { p.perbarui(0.05f); assertTrue(p.waktu - berhenti < 60f, "menaranya tersisa ${menara.nyawa}") }
        assertEquals(w.nyawaPenuh, w.nyawa, "terkena panah menara")
        // Begitu berpindah harus dipasang lagi.
        assertEquals(1, p.perintahkan(25f, 20f))
        maju(p, 0.5f)
        assertEquals(0f, w.pasang)
    }

    @Test fun cetbangTidakMenembakYangTerlaluDekat() {
        val p = arena()
        val w = taruh(p, JenisUnit.CETBANG_DARAT, 30, 20)
        val lawan = taruh(p, JenisUnit.TAMENG, 32, 20, 1)
        maju(p, 4f)
        assertEquals(null, w.incaran)
        assertEquals(lawan.nyawaPenuh, lawan.nyawa)
        assertTrue(w.nyawa < w.nyawaPenuh, "penyerangnya tidak datang")
        p.pilih(w)
        assertEquals(0, p.serang(lawan))
        // Bangunan yang terlalu dekat ditembak sesudah mundur.
        lawan.nyawa = 0
        val rumah = gedung(p, JenisBangunan.RUMAH, 32, 22)
        assertEquals(1, p.serang(rumah))
        maju(p, 20f)
        assertTrue(rumah.nyawa < rumah.nyawaPenuh, "tidak pernah menembak")
        val jarak = hypot(maxOf(0f, abs(w.x - 32.5f) - 1.5f), maxOf(0f, abs(w.y - 22.5f) - 1.5f))
        assertTrue(jarak >= w.jenis.jangkauTerdekat, "menembak dari $jarak petak")
    }

    @Test fun cetbangMenembakMelewatiPagar() {
        val p = arena()
        for (y in 0 until TINGGI) gedung(p, JenisBangunan.BENTENG, 38, y)
        val rumah = gedung(p, JenisBangunan.RUMAH, 41, 20)
        val w = taruh(p, JenisUnit.CETBANG_DARAT, 25, 20)
        p.pilih(w)
        assertEquals(1, p.serang(rumah))
        maju(p, 60f)
        assertTrue(rumah.nyawa < rumah.nyawaPenuh, "tertahan bentengnya")
        assertTrue(p.bangunanMusuh.filter { it.jenis == JenisBangunan.BENTENG }.all { it.nyawa == it.nyawaPenuh }, "bentengnya yang ditembak")
    }

    @Test fun apiMembesarLaluPadamSendiri() {
        val p = arena()
        val rumah = gedung(p, JenisBangunan.RUMAH, 40, 20)
        val w = taruh(p, JenisUnit.JURU_API, 35, 20)
        p.pilih(w)
        assertEquals(1, p.serang(rumah))
        maju(p, 12f)
        assertTrue(rumah.api > 0.9f, "apinya baru ${rumah.api}")
        assertTrue(hypot(w.x - 40.5f, w.y - 20.5f) <= 1.5f * 1.42f + w.jenis.jangkau + 0.5f)
        // Sesudah penyulutnya pergi apinya masih merusak, lalu padam sebelum rumahnya roboh.
        p.perintahkan(20f, 20f)
        maju(p, 2f)
        val nyawa = rumah.nyawa
        maju(p, 45f)
        assertEquals(0f, rumah.api)
        assertTrue(nyawa - rumah.nyawa > 100, "hanya ${nyawa - rumah.nyawa}")
        assertTrue(!rumah.runtuh)
        val tenang = rumah.nyawa
        maju(p, 5f)
        assertEquals(tenang, rumah.nyawa)
    }

    @Test fun seorangJuruApiMerobohkanRumahLebihLambatDaripadaGajah() {
        fun lama(j: JenisUnit, n: Int = 1): Float {
            val p = arena()
            val rumah = gedung(p, JenisBangunan.RUMAH, 40, 20)
            repeat(n) { p.suruhSerang(listOf(taruh(p, j, 37, 18 + it)), null, rumah) }
            while (!rumah.runtuh && p.waktu < 200f) p.perbarui(0.05f)
            assertEquals(1, p.catatan(0).merobohkan)
            return p.waktu
        }
        val api = lama(JenisUnit.JURU_API)
        assertTrue(api in 35f..60f, "$api detik")
        assertTrue(lama(JenisUnit.GAJAH) < api)
        assertTrue(api < lama(JenisUnit.PRAJURIT))
        // Bangunan yang apinya sudah penuh tidak terbakar lebih cepat: lebih baik berpencar.
        assertTrue(lama(JenisUnit.JURU_API, 5) > api * 0.6f)
    }

    @Test fun hujanCepatMemadamkan() {
        fun rusaknya(musimHujan: Boolean): Int {
            val p = arena()
            if (musimHujan) hujan(p)
            val rumah = gedung(p, JenisBangunan.RUMAH, 40, 20)
            p.suruhSerang(listOf(taruh(p, JenisUnit.JURU_API, 37, 20)), null, rumah)
            maju(p, 20f)
            return rumah.nyawaPenuh - rumah.nyawa
        }
        val kemarau = rusaknya(false)
        val hujan = rusaknya(true)
        assertTrue(hujan * 5 < kemarau, "kemarau $kemarau, hujan $hujan")
        assertTrue(hujan > 0)
    }

    @Test fun bangunanPusatDanBataTidakTerbakar() {
        val p = arena()
        val benteng = gedung(p, JenisBangunan.BENTENG, 40, 20)
        val w = taruh(p, JenisUnit.JURU_API, 37, 20)
        val kawan = taruh(p, JenisUnit.PRAJURIT, 37, 21)
        p.pilih(w)
        for (b in listOf(benteng, p.pihak[1].candi)) assertEquals(0, p.serang(b), "${b.jenis}")
        p.gempur(benteng, w)
        assertEquals(0f, benteng.api)
        assertEquals(benteng.nyawaPenuh, benteng.nyawa)
        // Bersama pasukan ia tetap ikut berjalan ke sana.
        p.pilihSemua()
        w.terpilih = true; kawan.terpilih = true
        assertEquals(1, p.serang(benteng))
        maju(p, 0.2f)
        assertTrue(w.berjalan)
        assertEquals(null, w.incaranGedung)
    }

    @Test fun wargaMemadamkanDuluBaruMemperbaiki() {
        val p = arena()
        val rumah = gedung(p, JenisBangunan.RUMAH, 14, 20, 0)
        repeat(3) { p.kebakaran.sulut(rumah, 1) }
        assertEquals(1f, rumah.api)
        assertTrue(rumah.rusak)
        val tukang = List(2) { taruh(p, JenisUnit.WARGA, 17, 20 + it) }
        tukang.forEach { it.terpilih = true }
        assertEquals(2, p.lanjutkanBangun(rumah))
        maju(p, 8f)
        assertEquals(0f, rumah.api, "belum padam")
        maju(p, 40f)
        assertEquals(rumah.nyawaPenuh, rumah.nyawa)
        assertTrue(tukang.all { it.proyek == null })
    }

    @Test fun juruApiTidakMemulaiPertarungan() {
        val p = arena()
        val w = taruh(p, JenisUnit.JURU_API, 30, 20)
        val lawan = taruh(p, JenisUnit.PRAJURIT, 33, 20, 1)
        p.perbarui(0.05f)
        assertEquals(null, w.incaran)
        maju(p, 6f)
        assertEquals(lawan.nyawaPenuh, lawan.nyawa)
        assertTrue(w.nyawa < w.nyawaPenuh)
        // Disuruh pun hanya sedikit melukai.
        assertTrue(p.kerusakan(w, lawan) * 2 < p.kerusakan(Warga(0f, 0f, JenisUnit.WARGA).also { it.tingkat = 2 }, lawan) * 3)
    }

    @Test fun dilatihDiTempatnyaMasingMasing() {
        val p = arena()
        p.pihak[0].stok.fill(5000)
        for ((tempat, jenis) in listOf(
            JenisBangunan.KANDANG_KUDA to listOf(JenisUnit.KUDA), JenisBangunan.BENGKEL to listOf(JenisUnit.JURU_API, JenisUnit.CETBANG_DARAT), JenisBangunan.BARAK to listOf(JenisUnit.TAMENG),
        )) {
            val b = gedung(p, tempat, 14, 8 + 6 * tempat.ordinal % 24, 0)
            for (j in jenis) {
                val l = p.latihan(b).single { it.unit == j }
                p.pihak[0].zaman = Zaman.values()[l.zaman.ordinal - 1]
                assertTrue(p.alasanTidakBisaLatih(b, l)!!.contains(l.zaman.nama))
                p.pihak[0].zaman = l.zaman
                assertTrue(p.latih(b, l))
                maju(p, l.lama + 1f)
                assertEquals(1, p.warga.count { it.jenis == j }, j.nama)
            }
            assertTrue(b.bisaKumpul)
        }
        assertEquals(Zaman.KEDATUAN, JenisBangunan.KANDANG_KUDA.zaman)
    }

    @Test fun apiDanMeriamYangSedangDipasangIkutTersimpan() {
        fun mulai() = arena().also { p ->
            val rumah = gedung(p, JenisBangunan.RUMAH, 40, 20)
            p.suruhSerang(listOf(taruh(p, JenisUnit.JURU_API, 37, 20)), null, rumah)
            p.suruhSerang(listOf(taruh(p, JenisUnit.CETBANG_DARAT, 32, 24)), null, rumah)
        }
        val p = mulai()
        maju(p, 2f)
        val rumah = p.bangunanMusuh.last()
        assertTrue(rumah.api > 0f && p.warga.any { it.pasang > 0f && !it.terpasang })
        val q = arena()
        assertTrue(q.pulihkan(p.simpan()))
        assertEquals(p.cap(), q.cap())
        repeat(400) { p.perbarui(0.05f); q.perbarui(0.05f); assertEquals(p.cap(), q.cap(), "berbeda di detik ${p.waktu}") }
        assertTrue(rumah.nyawa < rumah.nyawaPenuh)
    }

    /** Kota milik komputer yang sudah jadi, berisi warga dan persediaan, untuk melihat apa yang dilakukannya. */
    private fun kotaKomputer(k: Kesulitan, vararg jenis: JenisBangunan): Permainan {
        val p = arena(Kendali.KOMPUTER, k)
        val x = LEBAR - 7
        val letak = listOf(x to 12, x to 28, x - 7 to 12, x - 7 to 28, x - 8 to 20)
        jenis.forEachIndexed { i, j -> gedung(p, j, letak[i].first, letak[i].second) }
        repeat(10) { gedung(p, JenisBangunan.RUMAH, x - 16 + it / 5 * 3, 12 + it % 5 * 4) }
        repeat(14) { taruh(p, JenisUnit.WARGA, x - 4 + it % 7, 16 + it / 7 * 8, 1) }
        p.pihak[1].stok.fill(3000)
        return p
    }

    private fun semuaLatihan(p: Permainan) = p.pihak[1].let { s -> s.unit.map { it.jenis } + s.gedung.flatMap { b -> b.daftarLatih.map { it.unit } } }.toSet()

    @Test fun komputerMelatihSatuanBaruKecualiYangMudah() {
        val baru = setOf(JenisUnit.KUDA, JenisUnit.TAMENG, JenisUnit.JURU_API, JenisUnit.CETBANG_DARAT)
        for (k in listOf(Kesulitan.MUDAH, Kesulitan.SEDANG, Kesulitan.SULIT)) {
            val p = kotaKomputer(k, JenisBangunan.BARAK, JenisBangunan.BENGKEL, JenisBangunan.KANDANG_KUDA)
            maju(p, 240f)
            val punya = semuaLatihan(p)
            assertTrue(JenisUnit.PRAJURIT in punya, "${k.nama}: $punya")
            assertEquals(if (k == Kesulitan.MUDAH) emptySet() else baru, punya intersect baru, "${k.nama}")
        }
    }

    @Test fun komputerDiPedalamanTidakMenungguDermaga() {
        // Peta ini tidak berlaut: dulu kayunya ditahan untuk dermaga, dan bengkelnya tidak pernah dibangun.
        val p = kotaKomputer(Kesulitan.SEDANG, JenisBangunan.BARAK)
        p.waktu = Kesulitan.SEDANG.seranganPertama
        maju(p, 200f)
        val jenis = p.pihak[1].gedung.map { it.jenis }
        assertTrue(JenisBangunan.DERMAGA !in jenis)
        assertTrue(JenisBangunan.BENGKEL in jenis && JenisBangunan.KANDANG_KUDA in jenis, "$jenis")
    }

    @Test fun juruApiKomputerBerpencarMenyulutRumah() {
        val p = arena(Kendali.KOMPUTER, Kesulitan.SULIT)
        val rumah = List(3) { gedung(p, JenisBangunan.RUMAH, 14, 12 + it * 7, 0) }
        gedung(p, JenisBangunan.BENTENG, 18, 20, 0)
        val penyulut = List(3) { taruh(p, JenisUnit.JURU_API, 26, 18 + it, 1) }
        val prajurit = List(12) { taruh(p, JenisUnit.PRAJURIT, 28 + it / 6, 17 + it % 6, 1) }
        p.waktu = Kesulitan.SULIT.seranganPertama
        var terbakar = 0
        repeat(60) { maju(p, 1f); terbakar = maxOf(terbakar, rumah.count { it.api > 0f || it.runtuh }) }
        assertTrue((penyulut + prajurit).any { it.menyerbu })
        assertTrue(terbakar >= 2, "hanya $terbakar rumah terbakar")
    }

    private companion object {
        const val LEBAR = 70
        const val TINGGI = 40
    }
}
