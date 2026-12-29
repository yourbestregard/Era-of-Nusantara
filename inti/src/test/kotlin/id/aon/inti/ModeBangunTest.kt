package id.aon.inti

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Hijau dan merah di seluruh area bangun, tombol di samping rancangan, dan garis tepi yang dipilih. */
class ModeBangunTest {
    private fun kota(): Permainan {
        val p = Permainan(Sumatera.buat(), modalKayu = 5000, modalMakanan = 5000)
        p.pihak[PEMAIN].zaman = Zaman.KEMAHARAJAAN
        p.pilihSemua()
        for (jenis in listOf(JenisBangunan.RUMAH, JenisBangunan.KEBUN, JenisBangunan.BARAK)) {
            val (x, y) = semua(p).filter { (x, y) -> p.bisaBangun(jenis, x, y) }.maxByOrNull { (x, y) -> hypot(x - p.candi.x + 0f, y - p.candi.y + 0f) }!!
            p.dirikan(Bangunan(jenis, x, y, PEMAIN))
        }
        return p
    }

    private fun semua(p: Permainan) = (0 until p.peta.tinggi).flatMap { y -> (0 until p.peta.lebar).map { it to y } }

    private fun diam(p: Permainan) { p.batalPilih(); repeat(20 * 20) { p.perbarui(0.05f) }; for (s in p.pihak) for (w in s.unit) w.jalur.clear() }

    @Test fun tandaSamaDenganYangSungguhBisaDibangunDiSeluruhPeta() {
        val p = kota()
        diam(p)
        for (jenis in listOf(JenisBangunan.RUMAH, JenisBangunan.KEBUN, JenisBangunan.MENARA, JenisBangunan.DERMAGA)) {
            val lahan = p.lahanBangun(jenis)
            var hijau = 0
            for ((x, y) in semua(p)) {
                val bisa = p.bisaBangun(jenis, x, y)
                assertEquals(bisa, lahan.di(x, y) == LahanBangun.BISA, "$jenis di $x,$y")
                if (bisa) hijau++
                // Yang ditandai persis tanah kotanya, bukan hanya di sekitar satu titik.
                val milik = p.tanah.petakan(p.pihak[PEMAIN], jenis, 0, 0, p.peta.lebar - 1, p.peta.tinggi - 1)!!.di(x, y)
                assertEquals(milik, lahan.di(x, y) != LahanBangun.LUAR, "$jenis di $x,$y")
            }
            assertTrue(hijau > 0, "$jenis tidak punya tempat")
        }
    }

    @Test fun petakanSamaDenganMemeriksaSatuPerSatu() {
        val p = kota()
        val s = p.pihak[PEMAIN]
        val rumah = p.bangunan.last { it.jenis == JenisBangunan.RUMAH }
        // Menara menempati satu petak, jadi muat() memeriksa petak itu saja.
        for (kecuali in listOf(null, rumah)) {
            val milik = p.tanah.petakan(s, JenisBangunan.MENARA, 0, 0, p.peta.lebar - 1, p.peta.tinggi - 1, kecuali)!!
            for ((x, y) in semua(p)) assertEquals(p.tanah.muat(s, JenisBangunan.MENARA, x, y, kecuali), milik.di(x, y), "$x,$y")
        }
    }

    @Test fun tandaPagarSamaDenganGarisYangDitarik() {
        val p = kota()
        val lahan = p.lahanBangun(JenisBangunan.PAGAR)
        for (y in lahan.y until lahan.y + lahan.tinggi step 3) for (x in lahan.x until lahan.x + lahan.lebar) {
            if (lahan.di(x, y) == LahanBangun.LUAR) continue
            assertEquals(p.rencanaPagar(JenisBangunan.PAGAR, x, y, x, y).ruas.isNotEmpty(), lahan.di(x, y) == LahanBangun.BISA, "$x,$y")
        }
    }

    @Test fun yangTampakDiLayarSamaDenganSeluruhnya() {
        val p = kota()
        diam(p)
        val kamera = KameraIso(p.peta.lebar, p.peta.tinggi)
        for (jenis in listOf(JenisBangunan.RUMAH, JenisBangunan.PAGAR)) {
            val semuanya = p.lahanBangun(jenis)
            var terhitung = 0
            for (skala in listOf(20f, 60f)) for (dx in listOf(-14f, 0f, 9f)) for (dy in listOf(-9f, 0f, 14f)) {
                kamera.aturLayar(400f, 800f, 5f, 100f)
                kamera.atur(p.candi.x + dx, p.candi.y + dy, skala)
                val tampak = kamera.pandangan(2)
                val lahan = p.lahanBangun(jenis, pandangan = tampak)
                assertTrue(kamera.pandangan(6).memuat(tampak) && !tampak.memuat(kamera.pandangan(6)))
                for ((x, y) in semua(p)) {
                    assertEquals(if (tampak.memuat(x, y)) semuanya.di(x, y) else LahanBangun.LUAR, lahan.di(x, y), "$jenis di $x,$y")
                    // Yang ada di layar pasti ikut dihitung.
                    if (kamera.keLayarX(x + 0.5f, y + 0.5f) in 0f..400f && kamera.keLayarY(x + 0.5f, y + 0.5f) in 0f..800f) assertTrue(tampak.memuat(x, y), "$x,$y di layar")
                    if (lahan.di(x, y) == LahanBangun.BISA) terhitung++
                }
            }
            assertTrue(terhitung > 0)
        }
        // Jauh dari kota tidak ada yang ditandai.
        assertEquals(0, p.lahanBangun(JenisBangunan.RUMAH, pandangan = Pandangan(-90..-80, 0..5)).lebar)
    }

    @Test fun persegiMenutupiTiapPetakTepatSekali() {
        val p = kota()
        val lahan = p.lahanBangun(JenisBangunan.RUMAH)
        for (nilai in listOf(LahanBangun.BISA, LahanBangun.TIDAK)) {
            val kali = IntArray(lahan.lebar * lahan.tinggi)
            val r = lahan.persegi(nilai)
            for (i in r.indices step 4) for (y in r[i + 1].toInt() until r[i + 3].toInt()) for (x in r[i].toInt() until r[i + 2].toInt()) kali[y * lahan.lebar + x]++
            for (i in kali.indices) assertEquals(if (lahan.di(lahan.x + i % lahan.lebar, lahan.y + i / lahan.lebar) == nilai) 1 else 0, kali[i])
            assertTrue(r.size / 4 < kali.sum() / 3, "${r.size / 4} persegi untuk ${kali.sum()} petak")
        }
    }

    @Test fun orangYangBerjalanTidakMembuatTandanyaBerkedip() {
        val p = kota()
        diam(p)
        val w = p.warga.first()
        val (x, y) = semua(p).first { (x, y) -> p.lahanBangun(JenisBangunan.RUMAH).di(x, y) == LahanBangun.BISA }
        w.x = x + 0.5f; w.y = y + 0.5f
        p.perbarui(0.001f)
        assertEquals(LahanBangun.TIDAK, p.lahanBangun(JenisBangunan.RUMAH).di(x, y))
        assertEquals("Masih ada orang di situ, tunggu ia pergi", p.alasanLetak(JenisBangunan.RUMAH, x, y))
        w.jalur.add(x + 0.5f to y + 0.5f)
        assertEquals(LahanBangun.BISA, p.lahanBangun(JenisBangunan.RUMAH).di(x, y))
        // Tandanya tidak menipu: rancangannya sendiri tetap menunggu orangnya lewat.
        assertTrue(!p.bisaBangun(JenisBangunan.RUMAH, x, y))
    }

    @Test fun lahanPindahTidakMenghitungTapakLamanya() {
        val p = kota()
        diam(p)
        val barak = p.bangunan.last { it.jenis == JenisBangunan.BARAK }
        val lahan = p.lahanBangun(JenisBangunan.BARAK, barak)
        assertEquals(LahanBangun.TIDAK, lahan.di(barak.x, barak.y).coerceAtMost(LahanBangun.TIDAK), "tempatnya yang sekarang")
        for ((x, y) in semua(p)) assertEquals(p.bisaBangun(JenisBangunan.BARAK, x, y, kecuali = barak), lahan.di(x, y) == LahanBangun.BISA, "$x,$y")
    }

    // ---------- tombol ceklis dan silang ----------

    private val layar = TombolRancangan.Kotak(10f, 100f, 390f, 700f)

    private fun periksa(t: TombolRancangan, jari: Float = 24f, celah: Float = 8f) {
        assertTrue(t.xSilang - jari >= layar.kiri && t.xCeklis + jari <= layar.kanan, "mendatar ${t.xSilang} ${t.xCeklis}")
        assertTrue(t.y - jari >= layar.atas && t.y + jari <= layar.bawah, "tegak ${t.y}")
        assertTrue(t.xCeklis - t.xSilang >= 2 * jari + celah - 0.01f, "bertumpuk ${t.xSilang} ${t.xCeklis}")
    }

    @Test fun ceklisDiKananDanSilangDiKiriBangunan() {
        val t = TombolRancangan.atur(TombolRancangan.Kotak(150f, 300f, 250f, 350f), layar, 24f, 8f)
        periksa(t)
        assertEquals(listOf(150f - 32f, 250f + 32f, 325f), listOf(t.xSilang, t.xCeklis, t.y))
    }

    @Test fun tombolTetapDiLayarDiManaPunBangunannya() {
        for (x in -900..1300 step 50) for (y in -900..1600 step 50) for (lebar in listOf(40f, 200f, 500f)) for (bebas in listOf(true, false))
            periksa(TombolRancangan.atur(TombolRancangan.Kotak(x + 0f, y + 0f, x + lebar, y + lebar / 2), layar, 24f, 8f, bebas))
    }

    @Test fun ujungPagarYangLebarTidakTertutupTombol() {
        val garis = TombolRancangan.Kotak(20f, 300f, 380f, 320f)
        val t = TombolRancangan.atur(garis, layar, 24f, 8f, ujungBebas = true)
        periksa(t)
        assertTrue(t.y - 24f >= garis.bawah)
        // Di dasar layar tombolnya pindah ke atas garisnya.
        assertTrue(TombolRancangan.atur(TombolRancangan.Kotak(20f, 660f, 380f, 690f), layar, 24f, 8f, ujungBebas = true).y + 24f <= 660f)
    }

    @Test fun tombolMenghindariPetaKecil() {
        val t = TombolRancangan.atur(TombolRancangan.Kotak(200f, 150f, 300f, 200f), layar, 24f, 8f) { y -> if (y < 250f) 280f else 390f }
        assertEquals(280f - 24f, t.xCeklis)
        periksa(t)
    }

    // ---------- garis tepi ----------

    @Test fun jarakSiluetTepat() {
        val lebar = 23
        val isi = BooleanArray(lebar * 17) { Peta.acak(it, 5) % 23 == 0 }
        val jauh = Siluet.jarak(isi, lebar)
        for (i in isi.indices) {
            val benar = isi.indices.filter { isi[it] }.minOf { hypot((it % lebar - i % lebar).toFloat(), (it / lebar - i / lebar).toFloat()) }
            assertTrue(abs(benar - jauh[i]) < 0.001f, "$benar ${jauh[i]}")
        }
    }

    @Test fun garisTepiHanyaDiLuarBentuk() {
        // Cincin 9 x 9 dengan rongga di tengah, di atas gambar 21 x 21.
        val lebar = 21
        fun dalam(x: Int, y: Int, r: Int) = x in 10 - r..10 + r && y in 10 - r..10 + r
        val isi = BooleanArray(lebar * lebar) { dalam(it % lebar, it / lebar, 4) && !dalam(it % lebar, it / lebar, 2) }
        val garis = Siluet.tepi(isi, lebar, 2f)
        for (i in garis.indices) {
            val x = i % lebar
            val y = i / lebar
            if (dalam(x, y, 4)) assertEquals(0f, garis[i], "di dalam bentuk $x,$y")
            else if (!dalam(x, y, 7)) assertEquals(0f, garis[i], "terlalu jauh $x,$y")
        }
        assertEquals(1f, garis[10 * lebar + 5])
        assertEquals(1f, garis[10 * lebar + 4])
        assertEquals(0f, garis[10 * lebar + 2])
    }
}
