package id.aon.inti

import id.aon.inti.jaringan.Penyuruh
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RimbaTest {
    private fun permainan(vararg kode: String = arrayOf("sriwijaya", "melayu"), kendali: Kendali = Kendali.MANUSIA) =
        Permainan(Nusantara.buat(), Susunan(kode.map { Peserta(it, kendali) }, 0))

    private fun Permainan.jalan(detik: Float) = apply { repeat((detik * 10).toInt()) { perbarui(0.1f) } }

    private fun Permainan.rusa() = satwa.filter { it.badan.jenis == JenisUnit.RUSA }

    /** Rusa milik kawanan di dekat kota pemain, yang terdekat dulu. */
    private fun Permainan.rusaTerdekat() = rusa().minByOrNull { hypot(it.badan.x - candi.x, it.badan.y - candi.y) }!!.badan

    @Test fun tiapKotaPunyaKawananRusa() {
        val p = Permainan(Nusantara.buat(), Susunan(DaftarKerajaan.semua.map { Peserta(it.kode, Kendali.KOMPUTER) }, -1))
        for (s in p.pihak) {
            val dekat = p.rusa().count { hypot(it.badan.x - s.candi.x, it.badan.y - s.candi.y) <= 28f }
            assertTrue(dekat >= Rimba.SEKAWAN, "${s.kerajaan.nama} hanya punya $dekat rusa")
        }
    }

    @Test fun wargaBerburuDanMembawaPulangDaging() {
        val p = permainan()
        val r = p.rusaTerdekat()
        val pemburu = p.warga(0).filter { !it.prajurit }.take(3).onEach { it.terpilih = true }
        val semula = p.stok(Sumber.MAKANAN)
        p.kabut.majukan(1f)
        r.x = p.candi.x + 9.5f
        r.y = p.candi.y + 0.5f
        r.jalur.clear()
        assertEquals(3, Penyuruh(p).serang(r))
        assertTrue(pemburu.all { it.berburu && it.melempar })
        var melempar = false
        while (r.nyawa > 0 && p.waktu < 90f) { p.perbarui(0.1f); melempar = melempar || p.panah.isNotEmpty() }
        assertTrue(r.nyawa <= 0 && melempar, "rusanya lolos")
        val petak = p.peta.bangkai.single()
        assertEquals(Rimba.DAGING, p.peta.sisaDi(petak % p.peta.lebar, petak / p.peta.lebar))
        assertTrue(p.peta.bisaDilalui(petak % p.peta.lebar, petak / p.peta.lebar), "bangkai menutup jalan")
        assertTrue(pemburu.all { it.tugas == Sumber.MAKANAN && it.berburu })
        while (p.stok(Sumber.MAKANAN) < semula + 2 * Rimba.PIKULAN && p.waktu < Permainan.DETIK_SIANG) p.perbarui(0.1f)
        assertTrue(p.stok(Sumber.MAKANAN) >= semula + 2 * Rimba.PIKULAN, "dagingnya tidak sampai")
    }

    @Test fun kawananLariBilaDilukai() {
        val p = permainan()
        val r = p.rusaTerdekat()
        val kawan = p.satwa.first { it.badan === r }.kawanan
        val letak = p.satwa.filter { it.kawanan == kawan }.associateWith { it.badan.x to it.badan.y }
        val w = p.warga(0).first { !it.prajurit }
        w.x = r.x + 2f
        w.y = r.y
        p.lukaiUntukUji(r, w)
        assertTrue(letak.keys.count { it.berlari } >= 2)
        val semula = hypot(r.x - w.x, r.y - w.y)
        p.jalan(2f)
        assertTrue(hypot(r.x - w.x, r.y - w.y) > semula + 1f || r.jalur.isEmpty())
    }

    @Test fun kawananBerkembangLagi() {
        val p = permainan()
        val sekawan = p.satwa.filter { it.kawanan == 0 }
        sekawan.drop(2).forEach { it.badan.nyawa = 0 }
        p.jalan(1f)
        assertEquals(2, p.satwa.count { it.kawanan == 0 })
        p.jalan(2 * Rimba.DETIK_BIAK + 5f)
        assertTrue(p.satwa.count { it.kawanan == 0 } >= 3)
    }

    /** Malam tanpa harimau yang keluar sendiri, supaya yang diuji hanya yang ditaruh di sini. */
    private fun Permainan.malam() = apply { while (waktu < Permainan.DETIK_SIANG + 2f) perbarui(0.1f) }

    private fun Permainan.harimau(x: Float, y: Float): Satwa {
        val w = Warga(x, y, JenisUnit.HARIMAU, ALAM).also { it.id = idBerikut++ }
        val h = Satwa(w).also { it.asal = petak(w) }
        @Suppress("UNCHECKED_CAST")
        (satwa as MutableList<Satwa>).add(h)
        return h
    }

    private fun Permainan.lapangan(): Pair<Float, Float> {
        for (r in 16..60) for (dx in listOf(-r, r)) for (dy in -r..r) {
            val x = candi.x + dx
            val y = candi.y + dy
            if ((-2..2).all { b -> (-1..6).all { a -> peta.medan(x + a, y + b) != Medan.SUNGAI && peta.bisaDilalui(x + a, y + b) } }) return x + 0.5f to y + 0.5f
        }
        error("tidak ada lapangan")
    }

    @Test fun harimauMemangsaWargaDiLuarKotaTetapiTakutApi() {
        val p = permainan().malam()
        val (x, y) = p.lapangan()
        val w = Warga(x, y, JenisUnit.PEDAGANG, 0).also { p.tambah(it); it.niaga = Niaga.ISTIRAHAT }
        val h = p.harimau(x + 5f, y)
        var mengaum = false
        while (w.nyawa > 0 && p.waktu < Permainan.DETIK_SIANG + 40f) { p.perbarui(0.1f); mengaum = mengaum || p.kejadian.any { it.bunyi == Bunyi.HARIMAU && it.pihak == 0 } }
        assertTrue(w.nyawa <= 0 && mengaum, "pedagangnya selamat")
        // Sudah kenyang: kembali ke hutan lalu menghilang.
        while (h in p.satwa && p.waktu < Permainan.DETIK_SIANG + 80f) p.perbarui(0.1f)
        assertTrue(h !in p.satwa)

        val q = permainan().malam()
        val m = q.warga(0).first { it.jenis == JenisUnit.WARGA }
        m.x = x; m.y = y; m.jalur.clear(); m.lelap = false; m.meronda = true; m.jalur.add(x to y)
        assertTrue(m.meronda && !m.tidur)
        val harimau = q.harimau(x + 5f, y)
        q.jalan(1.5f)
        assertTrue(harimau.mangsa !== m, "tidak takut obor")
    }

    @Test fun pasukanDanMenaraMengusirHarimau() {
        val p = permainan().malam()
        val (x, y) = p.lapangan()
        val h = p.harimau(x + 3f, y)
        val regu = List(4) { Warga(x, y + it - 1, JenisUnit.PRAJURIT, 0).also { w -> p.tambah(w); w.posX = w.x; w.posY = w.y } }
        while (h in p.satwa && h.pulang < 0f && p.waktu < Permainan.DETIK_SIANG + 40f) p.perbarui(0.1f)
        assertTrue(h.badan.nyawa < h.badan.nyawaPenuh / 2 && regu.count { it.nyawa > 0 } >= 3)

        val q = permainan().malam()
        q.dirikan(Bangunan(JenisBangunan.MENARA, x.toInt(), y.toInt(), 0))
        val dipanah = q.harimau(x + 4f, y)
        q.jalan(6f)
        assertTrue(dipanah.badan.nyawa < dipanah.badan.nyawaPenuh)
    }

    @Test fun harimauKeluarSejakMalamKedua() {
        val p = Permainan(Nusantara.buat(), Susunan(DaftarKerajaan.semua.map { Peserta(it.kode, Kendali.PENJAGA) }, -1))
        fun harimau() = p.satwa.count { it.badan.jenis == JenisUnit.HARIMAU }
        while (p.waktu < Permainan.DETIK_SIANG + 10f) p.perbarui(0.2f)
        assertEquals(0, harimau())
        val hari = Permainan.DETIK_SIANG + Permainan.DETIK_MALAM
        while (p.waktu < hari + Permainan.DETIK_SIANG + 2f) p.perbarui(0.2f)
        assertTrue(harimau() >= 5, "hanya ${harimau()} harimau")
        while (p.waktu < 2 * hari + 40f) p.perbarui(0.2f)
        assertEquals(0, harimau(), "masih berkeliaran di siang hari")
    }

    @Test fun hewanLiarIkutTersimpan() {
        val p = permainan(kendali = Kendali.KOMPUTER)
        while (p.waktu < 240f + Permainan.DETIK_SIANG + 12f) p.perbarui(0.1f)
        val q = permainan(kendali = Kendali.KOMPUTER)
        assertTrue(q.pulihkan(p.simpan()))
        assertEquals(p.satwa.size, q.satwa.size)
        assertEquals(p.cap(), q.cap())
        p.jalan(60f)
        q.jalan(60f)
        assertEquals(p.cap(), q.cap())
    }

    @Test fun komputerIkutBerburu() {
        val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("mataram", Kendali.KOMPUTER, Kesulitan.SEDANG), Peserta("melayu", Kendali.PENJAGA)), 1))
        var pernah = false
        while (p.waktu < 140f) { p.perbarui(0.1f); pernah = pernah || p.peta.bangkai.isNotEmpty() }
        assertTrue(pernah)
    }
}
