package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PetaBuatanTest {
    private fun sama(a: PetaBuatan, b: PetaBuatan) {
        assertEquals(a.isi, b.isi)
        assertEquals(a.titik, b.titik)
        assertEquals(a.kampung, b.kampung)
        for (y in 0 until a.tinggi) for (x in 0 until a.lebar) assertEquals(a.ubin(x, y), b.ubin(x, y), "petak $x,$y")
    }

    private fun kosong(sisi: Int = 96) = Rancangan(sisi, sisi)
    private fun kurang(r: Rancangan) = StandarPeta.periksa(r.jadi()).filter { !it.terpenuhi }.map { it.nama }

    // ---- Bentuk tulisan ----

    @Test fun `ditulis dan dibaca lagi`() {
        val p = PembangkitPeta.buat(GayaPeta.PULAU, 128, 3, 7).jadi("abc", "  Gugus   <b>Karang</b> ", "Az")
        assertEquals("Gugus <b>Karang</b>", p.judul)
        sama(p, PetaBuatan.dari("abc", p.judul, p.pembuat, p.isi)!!)
        sama(p, p.rancangan().jadi())
    }

    @Test fun `isi yang rusak ditolak tanpa menutup game`() {
        val isi = kosong().also { it.lengkapi() }.jadi().isi
        assertNotNull(PetaBuatan.dari("x", "", "", isi))
        for (buruk in listOf("", "bukan base64 !!", "AAAA", isi.dropLast(9), isi.take(40), isi.reversed())) assertNull(PetaBuatan.dari("x", "", "", buruk), buruk.take(20))
        val acak = Acak(3)
        repeat(300) {
            val huruf = isi.toCharArray()
            repeat(3) { huruf[acak.nextInt(huruf.size)] = "ABCxyz019+/"[acak.nextInt(11)] }
            PetaBuatan.dari("x", "", "", String(huruf))
        }
    }

    // ---- Syarat minimum ----

    @Test fun `peta kosong tidak lulus dan bisa dilengkapi`() {
        val r = kosong()
        assertEquals(listOf("Titik muncul"), kurang(r))
        assertNull(r.taruhTitik(20, 20))
        assertTrue(listOf("Titik muncul", "Pohon", "Semak makanan", "Emas", "Batu").all { it in kurang(r) })
        r.lengkapi()
        assertEquals(emptyList(), kurang(r))
        assertEquals(2, r.titik.size)
        assertEquals(Titik(20, 20), r.titik[0])
        r.urungkan()
        assertEquals(1, r.titik.size)
        assertEquals(Ubin.TANAH, r.ubin(30, 20))
    }

    @Test fun `tiap bahan yang dihapus ketahuan`() {
        for ((u, nama) in mapOf(Ubin.HUTAN to "Pohon", Ubin.SEMAK to "Semak makanan", Ubin.EMAS to "Emas", Ubin.BATU to "Batu")) {
            val r = kosong().also { it.lengkapi() }
            for (y in 0 until 96) for (x in 0 until 96) if (r.ubin(x, y) == u) r.kuas(x, y, Ubin.TANAH, 1)
            assertEquals(listOf(nama), kurang(r))
            r.lengkapi()
            assertEquals(emptyList(), kurang(r))
        }
    }

    @Test fun `titik yang terkurung gunung ketahuan`() {
        val r = kosong().also { it.lengkapi() }
        r.garis(0, 0, 0, 95, Ubin.TANAH, 1)
        val (a, b) = r.titik
        val tengah = (a.x + b.x) / 2
        val y = (a.y + b.y) / 2
        if (kotlin.math.abs(a.x - b.x) > kotlin.math.abs(a.y - b.y)) r.garis(tengah, 0, tengah, 95, Ubin.GUNUNG, 3) else r.garis(0, y, 95, y, Ubin.GUNUNG, 3)
        assertTrue("Saling terjangkau" in kurang(r))
    }

    @Test fun `pulau yang dipisahkan laut tetap terjangkau`() {
        val r = Rancangan(128, 128, Ubin.LAUT)
        for (x in listOf(30, 97)) r.kuas(x, 64, Ubin.TANAH, 45)
        assertNull(r.taruhTitik(30, 64))
        assertNull(r.taruhTitik(97, 64))
        r.lengkapi()
        assertEquals(emptyList(), kurang(r))
        val p = r.jadi()
        assertFalse(p.sedaratan(0, 1))
        // Danau kecil di pedalaman tidak menyambungkan apa pun.
        val d = kosong().also { it.lengkapi() }.jadi()
        assertTrue(d.sedaratan(0, 1))
    }

    @Test fun `titik terlalu rapat atau di tepi ditolak`() {
        val r = kosong()
        assertNotNull(r.taruhTitik(4, 40))
        assertNull(r.taruhTitik(30, 40))
        assertNotNull(r.taruhTitik(40, 40))
        assertNotNull(r.taruhKampung(35, 45))
        assertNull(r.taruhKampung(60, 60))
        assertNotNull(r.taruhTitik(70, 60))
    }

    // ---- Menyunting ----

    @Test fun `pantai mengikuti laut dan tanah kota dijaga`() {
        val r = kosong()
        r.taruhTitik(30, 30)
        r.garis(30, 40, 80, 40, Ubin.LAUT, 9)
        assertEquals(Ubin.LAUT, r.ubin(60, 40))
        assertEquals(Ubin.PANTAI, r.ubin(60, 35))
        assertFalse(r.ubin(30, 37)!!.air)
        assertEquals(Ubin.LAUT, r.ubin(30, 38))
        r.kuas(30, 30, Ubin.GUNUNG, 9)
        assertEquals(Ubin.TANAH, r.ubin(31, 30))
        r.kuas(60, 40, Ubin.IKAN, 1)
        r.kuas(60, 20, Ubin.IKAN, 1)
        assertEquals(Ubin.IKAN, r.ubin(60, 40))
        assertEquals(Ubin.TANAH, r.ubin(60, 20))
        r.garis(30, 40, 80, 40, Ubin.TANAH, 11)
        for (y in 0 until 96) for (x in 0 until 96) assertEquals(Ubin.TANAH, r.ubin(x, y), "$x,$y")
        for (y in 0 until 96) for (x in 0 until 96) assertEquals(Medan.DATARAN, r.kanvas.medan(x, y))
    }

    @Test fun `urungkan dan ulangi mengembalikan semuanya`() {
        val r = PembangkitPeta.buat(GayaPeta.TELUK, 96, 2, 3)
        val awal = r.jadi().isi
        r.langkah { r.kuas(40, 40, Ubin.HUTAN, 9); r.kuas(50, 50, Ubin.LAUT, 5) }
        r.buangTitik(0)
        val akhir = r.jadi().isi
        assertTrue(r.urungkan() && r.urungkan())
        assertEquals(awal, r.jadi().isi)
        assertTrue(r.ulangi() && r.ulangi())
        assertEquals(akhir, r.jadi().isi)
        assertFalse(r.ulangi())
    }

    @Test fun `cermin melukis di sisi lain`() {
        for ((c, n) in mapOf(Cermin.TIDAK to 1, Cermin.PUTAR to 2, Cermin.EMPAT to 4, Cermin.KIRI_KANAN to 2, Cermin.ATAS_BAWAH to 2)) {
            val r = kosong()
            r.cermin = c
            r.kuas(20, 30, Ubin.EMAS, 1)
            assertEquals(n, (0 until 96 * 96).count { r.ubin(it % 96, it / 96) == Ubin.EMAS }, c.nama)
            assertNull(r.taruhTitik(20, 24))
            assertEquals(n, r.titik.size)
        }
    }

    // ---- Dibuatkan game ----

    @Test fun `peta bawaan memenuhi syarat dan selalu sama`() {
        val semua = PetaBawaan.semua
        assertEquals(PetaBawaan.RESEP.size, semua.map { it.isi }.toSet().size)
        for ((r, p) in PetaBawaan.RESEP.zip(semua)) {
            assertEquals(emptyList(), StandarPeta.periksa(p).filter { !it.terpenuhi }.map { "${p.judul}: ${it.nama} ${it.keterangan}" })
            assertEquals(r.titik, p.titik.size)
            assertTrue(p.kampung.isNotEmpty(), p.judul)
            assertTrue(p.bawaan)
            assertEquals(p.isi, PembangkitPeta.buat(r.gaya, r.sisi, r.titik, r.benih).jadi().isi)
        }
    }

    @Test fun `semua gaya dan ukuran menghasilkan peta yang sah`() {
        for (g in GayaPeta.values()) for (sisi in listOf(96, 160)) for (benih in 1..4) for (n in listOf(2, PembangkitPeta.titikMaks(g, sisi))) {
            val r = PembangkitPeta.buat(g, sisi, n, benih * 101)
            assertEquals(emptyList(), kurang(r), "$g $sisi $n $benih")
            assertEquals(n, r.titik.size, "$g $sisi $n $benih")
        }
    }

    // ---- Bermain di peta buatan ----

    @Test fun `kerajaan mana pun muncul di titik yang dipilihnya`() {
        val p = PetaBawaan.dari("bawaan-sabana")!!
        val s = Susunan(listOf(Peserta("gowa", Kendali.MANUSIA, titik = 2), Peserta("pasai", Kendali.KOMPUTER), Peserta("bali", Kendali.KOMPUTER, titik = 2)), petaBuatan = p)
        assertEquals(2, s.letak["gowa"])
        assertEquals(3, s.letak.values.toSet().size)
        val g = Permainan(s.buatPeta(), s)
        for (i in 0..2) {
            val t = p.titik[s.letak.getValue(g.kerajaanDari(i).kode)]
            assertEquals(t.x to t.y, g.kerajaanDari(i).x.toInt() to g.kerajaanDari(i).y.toInt())
            assertTrue(g.warga(i).isNotEmpty())
        }
        assertEquals(p.kampung.size, g.peta.kampung.size)
    }

    @Test fun `komputer membangun dan berperang di peta buatan`() {
        for (kode in listOf("bawaan-duel", "bawaan-gugus")) {
            val p = PetaBawaan.dari(kode)!!
            val s = Susunan(listOf(Peserta("majapahit", Kendali.KOMPUTER, Kesulitan.SULIT), Peserta("tidore", Kendali.KOMPUTER, Kesulitan.SULIT)), petaBuatan = p)
            val g = Permainan(s.buatPeta(), s)
            var detik = 0
            while (detik++ < 1500 && g.hasil == null) repeat(5) { g.perbarui(0.2f) }
            for (i in 0..1) assertTrue(g.kalah(i) || g.pihak[i].gedung.count { !it.runtuh } > 6, "$kode pihak $i")
        }
    }

    @Test fun `disimpan bersama petanya`() {
        val p = PetaBawaan.dari("bawaan-duel")!!.dengan(kode = "k7", judul = "Punyaku", pembuat = "Az")
        val s = Susunan(listOf(Peserta("luwu", Kendali.MANUSIA, titik = 1), Peserta("kutai", Kendali.KOMPUTER)), petaBuatan = p)
        val g = Permainan(s.buatPeta(), s)
        repeat(100) { g.perbarui(0.1f) }
        val berkas = Simpanan.tulis(floatArrayOf(1f, 2f, 3f), g)
        val i = Simpanan.baca(berkas)!!
        sama(p, i.susunan.petaBuatan!!)
        assertEquals("Punyaku" to "Az", i.susunan.petaBuatan!!.judul to i.susunan.petaBuatan!!.pembuat)
        assertEquals(s.letak, i.susunan.letak)
        val g2 = Permainan(i.peta(), i.susunan)
        assertTrue(g2.pulihkan(i.data))
        assertEquals(g.cap(), g2.cap())
        repeat(200) { g.perbarui(0.1f); g2.perbarui(0.1f) }
        assertEquals(g.cap(), g2.cap())
        assertNull(Simpanan.baca(berkas.copyOf(300)))
    }

    @Test fun `tim dan titik muncul diingat bersama`() {
        val p = Persiapan("gowa", mapOf("bali" to Kesulitan.MUDAH, "luwu" to Kesulitan.SULIT))
        p.pakaiPeta(PetaBawaan.dari("bawaan-sabana"))
        p.tempatkan("gowa", 1)
        p.tempatkan("bali", 2)
        p.aturTim("gowa", 1)
        p.aturTim("bali", 1)
        p.aturTim("luwu", 3)
        assertEquals(listOf("luwu"), p.terjangkau)
        val q = Persiapan.dari(p.tulis(), PetaBawaan::dari)
        for (k in listOf("gowa", "bali", "luwu")) assertEquals(p.tim(k) to p.titik[k], q.tim(k) to q.titik[k], k)
        // Bertukar kerajaan dengan bot: tempat dan tim pemain tetap di tangan pemain.
        p.aturTim("bali", 2)
        p.mainkan("bali")
        assertEquals(listOf(1 to 1, 2 to 2), listOf("bali", "gowa").map { p.tim(it) to p.titik[it] })
        val s = p.susunan()
        assertEquals(listOf(Triple("bali", 1, 1), Triple("gowa", 2, 2), Triple("luwu", 3, -1)), s.peserta.sortedBy { it.kerajaan }.map { Triple(it.kerajaan, it.tim, it.titik) })
        p.buangLawan("gowa")
        assertEquals(Tim.NETRAL to null, p.tim("gowa") to p.titik["gowa"])
        // Tidak muat di peta yang titiknya lebih sedikit: tim dan titiknya ikut dilupakan.
        p.tambahLawan("kutai")
        p.aturTim("kutai", 4)
        p.pakaiPeta(PetaBawaan.dari("bawaan-duel"))
        assertEquals(listOf("luwu"), p.lawan.keys.toList())
        assertEquals(Tim.NETRAL, p.tim("kutai"))
    }

    @Test fun `tim ikut disimpan bersama petanya dan menang bersama`() {
        val p = PetaBawaan.dari("bawaan-sabana")!!
        val s = Susunan(
            listOf(Peserta("luwu", Kendali.MANUSIA, tim = 1, titik = 3), Peserta("kutai", Kendali.KOMPUTER, tim = 1), Peserta("bali", Kendali.KOMPUTER, tim = 2, titik = 0)),
            petaBuatan = p,
        )
        val g = Permainan(s.buatPeta(), s)
        repeat(100) { g.perbarui(0.1f) }
        val i = Simpanan.baca(Simpanan.tulis(floatArrayOf(), g))!!
        assertEquals(s.letak, i.susunan.letak)
        assertEquals(listOf(1, 1, 2), i.susunan.peserta.map { it.tim })
        val g2 = Permainan(i.peta(), i.susunan)
        assertTrue(g2.pulihkan(i.data))
        repeat(100) { g.perbarui(0.1f); g2.perbarui(0.1f) }
        assertEquals(g.cap(), g2.cap())
        assertEquals(listOf(false, true, true), listOf(g2.bermusuhan(0, 1), g2.bermusuhan(0, 2), g2.bermusuhan(1, 2)))
    }

    @Test fun `persiapan menempatkan kerajaan di titik`() {
        val p = Persiapan("gowa", mapOf("bali" to Kesulitan.MUDAH, "luwu" to Kesulitan.SULIT, "kutai" to Kesulitan.MUDAH, "pasai" to Kesulitan.MUDAH))
        assertNull(p.alasanTidakBisaMulai())
        p.tempatkan("gowa", 1) // tidak berlaku di peta Nusantara
        assertTrue(p.titik.isEmpty())
        p.pakaiPeta(PetaBawaan.dari("bawaan-sabana"))
        assertEquals(listOf("bali", "luwu", "kutai"), p.lawan.keys.toList())
        assertNotNull(p.alasanTidakBisaMulai())
        p.tempatkan("gowa", 1)
        assertNull(p.alasanTidakBisaMulai())
        p.tempatkan("bali", 1)
        assertEquals(mapOf("bali" to 1), p.titik)
        p.tempatkan("gowa", 0)
        p.tempatkan("gowa", 1)
        assertEquals(mapOf("bali" to 0, "gowa" to 1), p.titik.toSortedMap().toMap())
        p.mainkan("bali")
        assertEquals("bali" to "gowa", p.diTitik(1) to p.diTitik(0))
        p.mainkan("melayu")
        assertEquals("melayu", p.diTitik(1))
        val q = Persiapan.dari(p.tulis(), PetaBawaan::dari)
        assertEquals(p.titik, q.titik)
        assertEquals(p.peta!!.kode, q.peta!!.kode)
        assertEquals(p.lawan, q.lawan)
        // Petanya sudah dihapus dari HP: kembali ke Nusantara.
        assertNull(Persiapan.dari(p.tulis()).peta)
        assertNull(p.peringatan())
        p.pakaiPeta(PetaBawaan.dari("bawaan-gugus"))
        assertTrue(p.titik.isEmpty())
        assertTrue("jung" in p.peringatan()!!)
    }
}
