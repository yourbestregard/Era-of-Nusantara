package id.aon.inti

import id.aon.inti.jaringan.Penyuruh
import id.aon.inti.jaringan.Perintah
import id.aon.inti.jaringan.jalankan
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Warga yang menganggur: kembali ke pekerjaan lamanya, mencari kerja sendiri, dan pilihan pemainnya. */
class SenggangTest {
    private fun baru(cari: Boolean = true) = Permainan(Sumatera.buat(), modalKayu = 400, modalMakanan = 400, bantuOtomatis = cari)

    private fun Permainan.jalan(detik: Float, sampai: () -> Boolean = { false }): Boolean {
        val akhir = waktu + detik
        while (waktu < akhir) { perbarui(0.05f); if (sampai()) return true }
        return false
    }

    private fun Permainan.sumber(jenis: Sumber) = cariSumber(pihak[0], jenis)!!

    private fun Permainan.suruhKumpul(w: Warga, jenis: Sumber) = sumber(jenis).let { (x, y) -> assertEquals(1, suruhKumpul(listOf(w), x, y)) }

    private fun Permainan.letakkan(jenis: JenisBangunan, regu: List<Warga>): Bangunan {
        for (r in 4..18) for (dy in -r..r) for (dx in -r..r) if (maxOf(abs(dx), abs(dy)) == r)
            suruhBangun(pihak[0], jenis, candi.x + dx, candi.y + dy, regu)?.let { return it }
        error("tidak ada tempat")
    }

    private fun Permainan.siap(jenis: JenisBangunan) = letakkan(jenis, emptyList()).also { it.kemajuan = jenis.lamaBangun; tempati(it); daratanBerubah(it) }

    /** Kota yang semua sumber di sekitar warganya sudah habis; [kabut] = tanah yang jauh belum dikenal. */
    private fun gersang(kabut: Boolean): Permainan {
        val peserta = listOf(Peserta("sriwijaya", Kendali.MANUSIA), Peserta("melayu", Kendali.PENJAGA))
        val p = Permainan(Sumatera.buat(), Susunan(peserta, 0, aturan = if (kabut) Aturan() else Aturan.POLOS))
        val x0 = p.warga.minOf { it.x.toInt() } - Permainan.JARI_BANTU
        val x1 = p.warga.maxOf { it.x.toInt() } + Permainan.JARI_BANTU
        val y0 = p.warga.minOf { it.y.toInt() } - Permainan.JARI_BANTU
        val y1 = p.warga.maxOf { it.y.toInt() } + Permainan.JARI_BANTU
        for (y in y0..y1) for (x in x0..x1) if (p.peta.sumberDi(x, y) != null) while (p.peta.ambil(x, y)) Unit
        assertTrue(p.pulihkan(p.simpan()))
        return p
    }

    // ---------- sesudah membangun ----------

    @Test fun kembaliKePekerjaanLamaSesudahMembangun() {
        // Berlaku juga bila warganya diminta tetap diam: ini meneruskan perintah pemain, bukan mencari kerja.
        for (cari in listOf(true, false)) for (jenis in listOf(Sumber.KAYU, Sumber.EMAS)) {
            val p = baru(cari)
            val w = p.warga[0]
            p.suruhKumpul(w, jenis)
            p.jalan(8f)
            val lama = w.sasaran
            val b = p.letakkan(JenisBangunan.RUMAH, listOf(w))
            assertTrue(w.tugas == null && w.proyek === b)
            assertTrue(p.jalan(80f) { b.selesai })
            val kabar = ArrayList<AlasanDiam>()
            assertTrue(!p.jalan(Permainan.DETIK_KEMBALI - 0.5f) { kabar += p.kabarDiam; w.tugas != null }, "tanpa jeda")
            assertTrue(p.jalan(1f) { kabar += p.kabarDiam; w.tugas != null }, "tidak kembali bekerja")
            assertEquals(jenis, w.tugas)
            val lebar = p.peta.lebar
            assertTrue(maxOf(abs(w.sasaran % lebar - lama % lebar), abs(w.sasaran / lebar - lama / lebar)) <= 2, "ke tempat lain")
            assertTrue(kabar.isEmpty(), "dikabarkan menganggur padahal kembali bekerja: $kabar")
        }
    }

    @Test fun kembaliKeLadangnya() {
        val p = baru()
        val sawah = p.siap(JenisBangunan.SAWAH)
        val lain = p.siap(JenisBangunan.KEBUN)
        val w = p.warga[0]
        assertEquals(1, p.suruhGarap(listOf(w), sawah))
        p.jalan(12f)
        val b = p.letakkan(JenisBangunan.RUMAH, listOf(w))
        assertTrue(p.jalan(80f) { b.selesai })
        p.jalan(Permainan.DETIK_KEMBALI + 1f)
        assertTrue(w.ladang === sawah && w.tugas == Sumber.MAKANAN)
        // Sawahnya roboh selagi ia membangun: ke ladang lain yang belum digarap.
        val c = p.letakkan(JenisBangunan.RUMAH, listOf(w))
        assertTrue(p.suruhBongkar(p.pihak[0], sawah))
        for ((x, y) in p.semak()) while (p.peta.ambil(x, y)) Unit
        assertTrue(p.jalan(80f) { c.selesai })
        p.jalan(Permainan.DETIK_KEMBALI + 1f)
        assertTrue(w.ladang === lain, "tidak pindah ke ladang lain")
    }

    private fun Permainan.semak() = (0 until peta.tinggi).flatMap { y -> (0 until peta.lebar).map { it to y } }.filter { (x, y) -> peta.sumberDi(x, y) == Sumber.MAKANAN }

    @Test fun membantuBangunanLainLebihDulu() {
        for (cari in listOf(true, false)) {
            val p = baru(cari)
            val w = p.warga[0]
            p.suruhKumpul(w, Sumber.KAYU)
            p.jalan(5f)
            val a = p.letakkan(JenisBangunan.RUMAH, listOf(w))
            val b = p.letakkan(JenisBangunan.RUMAH, emptyList())
            assertTrue(p.jalan(80f) { a.selesai })
            p.jalan(Permainan.DETIK_KEMBALI + 1f)
            // Yang diminta tetap diam tidak mencari bangunan lain, langsung kembali bekerja.
            if (!cari) { assertTrue(w.proyek == null && w.tugas == Sumber.KAYU); continue }
            assertTrue(w.proyek === b, "tidak membantu")
            assertTrue(p.jalan(80f) { b.selesai })
            p.jalan(Permainan.DETIK_KEMBALI + 1f)
            assertEquals(Sumber.KAYU, w.tugas)
        }
    }

    @Test fun sumberLamaHabisKeJenisSamaLaluJenisLain() {
        val p = baru()
        val w = p.warga[0]
        p.suruhKumpul(w, Sumber.MAKANAN)
        p.jalan(5f)
        val b = p.letakkan(JenisBangunan.RUMAH, listOf(w))
        for ((x, y) in p.semak()) while (p.peta.ambil(x, y)) Unit
        assertTrue(p.jalan(80f) { b.selesai })
        p.jalan(Permainan.DETIK_KEMBALI + 1f)
        assertTrue(w.tugas != null && w.tugas != Sumber.MAKANAN, "tidak pindah ke jenis lain")
        // Yang diminta tetap diam tidak berganti jenis sendiri.
        val q = baru(cari = false)
        val v = q.warga[0]
        q.suruhKumpul(v, Sumber.MAKANAN)
        q.jalan(5f)
        val c = q.letakkan(JenisBangunan.RUMAH, listOf(v))
        for ((x, y) in q.semak()) while (q.peta.ambil(x, y)) Unit
        assertTrue(q.jalan(80f) { c.selesai })
        assertTrue(!q.jalan(30f) { v.tugas != null })
    }

    @Test fun batalMembangunJugaKembali() {
        val p = baru()
        val w = p.warga[0]
        p.suruhKumpul(w, Sumber.KAYU)
        p.jalan(5f)
        val b = p.letakkan(JenisBangunan.RUMAH, listOf(w))
        assertTrue(p.suruhBongkar(p.pihak[0], b))
        p.jalan(Permainan.DETIK_KEMBALI + 8f)
        assertEquals(Sumber.KAYU, w.tugas)
    }

    // ---------- muatan ----------

    @Test fun muatanLainDisetorSebelumMenggarapDanMengumpulkan() {
        val p = baru()
        val kebun = p.siap(JenisBangunan.KEBUN)
        val (w, v) = p.warga
        for (o in listOf(w, v)) { p.suruhKumpul(o, Sumber.EMAS) }
        assertTrue(p.jalan(20f) { w.muatan > 0 && v.muatan > 0 })
        val emas = w.muatan + v.muatan
        assertEquals(1, p.suruhGarap(listOf(w), kebun))
        p.suruhKumpul(v, Sumber.KAYU)
        assertTrue(p.jalan(40f) { w.bekerja && v.bekerja })
        assertEquals(emas, p.stok(Sumber.EMAS))
        assertTrue(w.ladang === kebun && v.tugas == Sumber.KAYU)
    }

    // ---------- menganggur semenit ----------

    @Test fun tetapDiamBilaDipilihPemainnya() {
        val p = baru(cari = false)
        p.letakkan(JenisBangunan.RUMAH, emptyList())
        assertTrue(!p.jalan(Permainan.DETIK_SIANG - 10f) { p.warga.any { it.tugas != null || it.proyek != null } }, "tidak tetap diam")
        // Dinyalakan di tengah permainan: semenit kemudian mereka bekerja.
        val q = baru(cari = false)
        q.jalan(50f)
        assertTrue(Penyuruh(q).cariKerja(true))
        assertTrue(q.cariKerja)
        assertTrue(!q.jalan(Permainan.DETIK_DIAM - 2f) { q.warga.any { it.tugas != null } })
        q.jalan(4f)
        assertTrue(q.warga.all { it.tugas != null })
    }

    @Test fun pilihannyaHanyaUntukPemainItu() {
        val p = Permainan(Sumatera.buat(), Susunan(listOf(Peserta("sriwijaya", Kendali.MANUSIA), Peserta("melayu", Kendali.MANUSIA)), 0))
        Perintah.baca(Perintah(Perintah.Jenis.CARI_KERJA, emptyList(), 0).tulis())!!.jalankan(p, 1)
        p.jalan(Permainan.DETIK_DIAM + 3f)
        assertTrue(p.warga(0).all { it.tugas != null })
        assertTrue(p.warga(1).all { it.tugas == null })
    }

    @Test fun tanpaSumberDiDekatnyaMencariYangPalingDiperlukan() {
        for (perlu in Sumber.values()) {
            val p = gersang(kabut = false)
            val s = p.pihak[0]
            s.stok.fill(600)
            s.stok[perlu.ordinal] = 0
            assertEquals(perlu, p.urutanPerlu(s).first())
            // Tanpa menunggu semenit lagi.
            p.jalan(Permainan.DETIK_DIAM + 1f)
            assertEquals(perlu, p.warga[0].tugas)
            assertTrue(p.warga.all { it.tugas != null })
        }
    }

    @Test fun beberapaWargaTidakMenyerbuSatuJenis() {
        val p = gersang(kabut = false)
        p.pihak[0].stok.fill(0)
        p.jalan(Permainan.DETIK_DIAM + 1f)
        val n = p.pengumpul()
        assertEquals(p.warga.size, n.sum())
        assertTrue(n.all { it in 1..2 }, n.toList().toString())
    }

    @Test fun tidakMendatangiTanahYangBelumDikenal() {
        val p = gersang(kabut = true)
        p.jalan(Permainan.DETIK_DIAM + 1f)
        assertTrue(p.warga.any { it.tugas != null })
        for (w in p.warga) if (w.tugas != null) assertTrue(p.dikenal(w.sasaran % p.peta.lebar + 0.5f, w.sasaran / p.peta.lebar + 0.5f))
    }

    // ---------- jumlah pengumpul ----------

    @Test fun pengumpulDihitungMenurutJenisnya() {
        val p = baru()
        val kebun = p.siap(JenisBangunan.KEBUN)
        val (a, b, c, d) = p.warga
        p.suruhKumpul(a, Sumber.KAYU); p.suruhKumpul(b, Sumber.KAYU); p.suruhKumpul(c, Sumber.BATU)
        p.suruhGarap(listOf(d), kebun)
        assertEquals(listOf(2, 1, 0, 1), p.pengumpul().toList())
        // Mengantar hasilnya tetap dihitung; membangun tidak.
        assertTrue(p.jalan(60f) { a.mengantar })
        assertEquals(2, p.pengumpul()[Sumber.KAYU.ordinal])
        p.letakkan(JenisBangunan.RUMAH, listOf(a))
        assertEquals(1, p.pengumpul()[Sumber.KAYU.ordinal])
    }

    // ---------- simpanan ----------

    @Test fun pekerjaanLamaDanPilihannyaIkutTersimpan() {
        val p = baru()
        val sawah = p.siap(JenisBangunan.SAWAH)
        val (w, v) = p.warga
        p.suruhGarap(listOf(w), sawah)
        p.suruhKumpul(v, Sumber.KAYU)
        p.jalan(6f)
        val b = p.letakkan(JenisBangunan.RUMAH, listOf(w, v))
        assertTrue(p.jalan(80f) { b.selesai })
        p.jalan(1f)
        Penyuruh(p).cariKerja(false)
        val q = baru()
        assertTrue(q.pulihkan(p.simpan()))
        assertTrue(!q.cariKerja)
        assertEquals(p.cap(), q.cap())
        p.jalan(20f); q.jalan(20f)
        assertEquals(p.cap(), q.cap())
        assertTrue(q.warga[0].ladang != null && q.warga[1].tugas == Sumber.KAYU)
    }
}
