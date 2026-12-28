package id.aon.inti.jaringan

import java.io.File
import java.util.concurrent.LinkedBlockingQueue
import id.aon.inti.Acak
import id.aon.inti.GayaPeta
import id.aon.inti.PembangkitPeta
import id.aon.inti.PetaBawaan
import id.aon.inti.Pilihan
import id.aon.inti.StandarPeta
import id.aon.inti.Ubin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Sambungan sungguhan ke `server/server.js`; dilewati bila Node tidak terpasang. */
class ServerTest {
    /** Satu HP: pesan dari utas jaringan dijalankan di utas uji, seperti di utas layar. */
    private class Hp(val nama: String, port: Int, versi: Int = 1) {
        val masuk = LinkedBlockingQueue<Pesan>()
        val riwayat = ArrayList<Pesan>()
        var saluran: Saluran? = null
        val sambungan = Sambungan(nama, nama.repeat(20).take(20), versi, AlamatServer("127.0.0.1", port), { SoketWeb.buka(it).also { s -> saluran = s } }) { masuk.add(it) }
        val main = MainBersama(sambungan) { m, p, jadi -> jadi(DuniaTiruan.buat(m, p)) }
        val dunia get() = main.dunia as DuniaTiruan
        var ruang: IsiRuang? = null
        private var tadi = System.nanoTime()

        init { sambungan.mulai() }

        fun bingkai() {
            while (true) {
                val p = masuk.poll() ?: break
                riwayat.add(p)
                if (p is Pesan.Ruang) ruang = p.isi
                if (p === Pesan.Keluar) ruang = null
                main.terima(p)
            }
            val kini = System.nanoTime()
            main.majukan((kini - tadi) / 1e9f)
            tadi = kini
        }
    }

    private fun tunggu(vararg hp: Hp, apa: String, syarat: () -> Boolean) {
        val batas = System.nanoTime() + 15_000_000_000
        while (!syarat()) {
            assertTrue(System.nanoTime() < batas, "terlalu lama: $apa")
            hp.forEach { it.bingkai() }
            Thread.sleep(8)
        }
    }

    private fun denganServer(uji: (Int) -> Unit) {
        val berkas = listOf(File("server/server.js"), File("../server/server.js")).firstOrNull { it.exists() } ?: return
        val folder = File.createTempFile("peta", "").also { it.delete() }
        val proses = try {
            ProcessBuilder("node", berkas.path).redirectErrorStream(true).also {
                it.environment()["PORT"] = "0"
                it.environment()["NUSANTARA_PETA"] = folder.path
            }.start()
        } catch (e: java.io.IOException) {
            return
        }
        try {
            uji(proses.inputStream.bufferedReader().readLine().substringAfterLast(' ').toInt())
        } finally {
            proses.destroy()
            folder.deleteRecursively()
        }
    }

    private val susunan = listOf(Kursi("sriwijaya"), Kursi("melayu"), Kursi("kutai", bot = true, tingkat = 2))

    @Test fun bermainMenontonTerputusLaluKembali() = denganServer { port ->
        val a = Hp("Ayu", port)
        val b = Hp("Bima", port)
        tunggu(a, b, apa = "tersambung") { a.riwayat.any { it is Pesan.Daftar } && b.riwayat.any { it is Pesan.Daftar } }
        a.sambungan.buat("Room Ayu", susunan, slot = 2, kerajaan = "sriwijaya")
        tunggu(a, b, apa = "room tampak di daftar") { (b.riwayat.last { it is Pesan.Daftar } as Pesan.Daftar).ruang.any { it.nama == "Room Ayu" } }
        b.sambungan.masuk(a.ruang!!.kode, penonton = false)
        tunggu(a, b, apa = "Bima masuk") { b.ruang?.aku != null }
        assertEquals(null, b.ruang!!.kursiku)
        b.sambungan.ucapkan("Halo, aku pakai Melayu")
        b.sambungan.pilihKerajaan("melayu")
        b.sambungan.siap(true)
        // Ayu bisa saja belum menerima kabar Bima masuk; sendirian pun room-nya sudah boleh dimulai.
        tunggu(a, b, apa = "siap") { a.ruang?.orang?.size == 2 && a.ruang?.alasanTidakBisaMulai() == null }
        assertEquals("Halo, aku pakai Melayu", (a.riwayat.last { it is Pesan.Obrolan } as Pesan.Obrolan).ucapan.isi)
        a.sambungan.mulaiMain()
        tunggu(a, b, apa = "mulai") { a.main.n > 3 && b.main.n > 3 }
        assertEquals(listOf(false, false, true), a.main.mulai!!.peserta.map { it.bot })
        a.sambungan.perintah("dari a")
        b.sambungan.perintah("dari b")
        tunggu(a, b, apa = "perintah") { a.dunia.riwayat.size == 2 && b.dunia.riwayat.size == 2 }
        assertEquals(a.dunia.riwayat, b.dunia.riwayat)

        val c = Hp("Citra", port)
        tunggu(a, b, c, apa = "Citra tersambung") { c.riwayat.any { it is Pesan.Daftar } }
        c.sambungan.masuk(a.ruang!!.kode, penonton = true)
        tunggu(a, b, c, apa = "Citra menonton") { c.main.n > 5 }
        assertEquals(-1, c.main.mulai!!.saya)
        assertEquals(a.dunia.riwayat, c.dunia.riwayat)

        b.saluran!!.tutup()
        tunggu(a, b, c, apa = "Bima terlihat terputus") { a.ruang!!.orang.any { it.nama == "Bima" && !it.hadir } }
        tunggu(a, b, c, apa = "Bima kembali") { a.ruang!!.orang.all { it.hadir } && b.main.mulai!!.sesi > 1 && b.main.n > a.main.n - 5 }
        b.sambungan.perintah("menang")
        tunggu(a, b, c, apa = "tamat") { listOf(a, b, c).all { h -> h.riwayat.any { it is Pesan.Tamat } } }
        assertEquals(1, (c.riwayat.last { it is Pesan.Tamat } as Pesan.Tamat).pemenang)
        assertTrue(listOf(a, b, c).none { h -> h.riwayat.any { it is Pesan.Selisih } })
        listOf(a, b, c).forEach { it.sambungan.tutup() }
    }

    @Test fun hpYangBerselisihDisamakanLagi() = denganServer { port ->
        val a = Hp("Ayu", port)
        val b = Hp("Bima", port)
        tunggu(a, b, apa = "tersambung") { a.riwayat.any { it is Pesan.Daftar } && b.riwayat.any { it is Pesan.Daftar } }
        a.sambungan.buat("", susunan, slot = 3, kerajaan = "kutai")
        tunggu(a, apa = "room") { a.ruang != null }
        assertEquals("Room Ayu", a.ruang!!.nama)
        // Kutai dimainkan bot, jadi pilihan itu diabaikan sampai pemiliknya membukanya.
        tunggu(a, apa = "belum memilih") { a.ruang?.alasanTidakBisaMulai() == "Pilih kerajaanmu dulu" }
        a.sambungan.ubah(listOf(Ubahan("kutai", Izin.TERBUKA), Ubahan("bali", Izin.BOT, 3), Ubahan("sriwijaya", Izin.TUTUP)))
        a.sambungan.pilihKerajaan("kutai")
        a.sambungan.aturSlot(2)
        a.sambungan.aturPilihan(Pilihan.KABUT, false)
        a.sambungan.aturTim(emptyMap(), mapOf("kutai" to 2, "bali" to 8))
        a.sambungan.aturTim(mapOf("kutai" to 2, "bali" to 8), mapOf("kutai" to 1))
        tunggu(a, apa = "susunan baru") { a.ruang?.tim == mapOf("kutai" to 1, "bali" to 8) && a.ruang?.kursiku?.kerajaan == "kutai" && a.ruang?.slot == 2 && a.ruang?.aturan?.kabut == false }
        assertEquals(listOf("melayu", "kutai", "bali"), a.ruang!!.kursi.map { it.kerajaan })
        b.sambungan.masuk(a.ruang!!.kode.lowercase(), penonton = false)
        b.sambungan.pilihKerajaan("melayu")
        b.sambungan.siap(true)
        tunggu(a, b, apa = "siap") { a.ruang?.orang?.size == 2 && a.ruang?.alasanTidakBisaMulai() == null }
        a.sambungan.mulaiMain()
        tunggu(a, b, apa = "mulai") { b.main.n > 3 }
        assertEquals(false, b.main.mulai!!.aturan.kabut)
        assertEquals(mapOf("kutai" to 1, "bali" to 8), b.main.mulai!!.tim)
        b.dunia.keadaan++
        tunggu(a, b, apa = "selisih ditemukan") { b.riwayat.any { it is Pesan.Selisih } }
        tunggu(a, b, apa = "dimuat ulang") { b.riwayat.any { it is Pesan.Potret } && b.main.n >= 60 && a.main.n >= 60 }
        // Dibandingkan pada umur yang sama: keduanya tidak pernah persis seiring.
        val seumur = { b.dunia.jejak.filterKeys { it in a.dunia.jejak } }
        tunggu(a, b, apa = "umur sama") { seumur().size >= 30 }
        for ((umur, keadaan) in seumur()) assertEquals(a.dunia.jejak[umur], keadaan, "umur $umur")
        listOf(a, b).forEach { it.sambungan.tutup() }
    }

    private fun layanan(port: Int, huruf: Char) = LayananPeta(huruf.toString().repeat(20), AlamatServer("127.0.0.1", port))

    private fun gagal(aksi: () -> Unit): String = try { aksi(); "" } catch (e: LayananPeta.Gagal) { e.message!! }

    @Test fun petaKomunitasDikirimDiunduhDanDimainkanBersama() = denganServer { port ->
        val ayu = layanan(port, 'a')
        val bima = layanan(port, 'b')
        val asli = PembangkitPeta.buat(GayaPeta.PADANG, 96, 2, 5).jadi(judul = "Padang \"Ayu\"", pembuat = "Ayu")
        val terkirim = ayu.kirim(asli, null)
        assertEquals(listOf("Padang \"Ayu\"" to true), ayu.daftar().isi.map { it.judul to it.milik })
        assertEquals(false, bima.daftar(LayananPeta.Urut.RAMAI, "ayu").isi.single().milik)
        assertEquals(0, bima.daftar(cari = "tidak ada").jumlah)
        assertEquals(asli.isi, bima.ambil(terkirim.kode).isi)
        assertTrue("pembuatnya" in gagal { bima.hapus(terkirim.kode) })
        assertTrue("sudah ada" in gagal { bima.kirim(asli, null) })
        assertTrue("tidak ada" in gagal { bima.ambil("entah") })
        assertTrue("dihubungi" in gagal { LayananPeta("a".repeat(20), AlamatServer("127.0.0.1", 1)).daftar() })

        val a = Hp("Ayu", port)
        val b = Hp("Bima", port)
        tunggu(a, b, apa = "tersambung") { a.riwayat.any { it is Pesan.Daftar } && b.riwayat.any { it is Pesan.Daftar } }
        a.sambungan.buat("Room Ayu", listOf(Kursi("gowa"), Kursi("bali")), slot = 2, kerajaan = "gowa")
        tunggu(a, apa = "room") { a.ruang?.kursiku != null }
        assertTrue(a.ruang!!.kenalPeta && a.ruang!!.peta == null)
        a.sambungan.aturPeta(RingkasPeta(terkirim), AturanRoom.bukaHanya(a.ruang!!.kursi, setOf("pasai", "luwu")))
        tunggu(a, apa = "peta") { a.ruang?.peta?.kode == terkirim.kode }
        assertEquals("gowa", a.ruang!!.kursiku?.kerajaan)
        b.sambungan.masuk(a.ruang!!.kode, penonton = false)
        b.sambungan.pilihKerajaan("pasai")
        b.sambungan.pilihTitik(0)
        tunggu(a, b, apa = "titik Bima") { a.ruang?.kursiDiTitik(0)?.kerajaan == "pasai" }
        assertTrue("titik" in a.ruang!!.alasanTidakBisaMulai()!!)
        a.sambungan.pilihTitik(1)
        b.sambungan.siap(true)
        tunggu(a, b, apa = "siap") { a.ruang?.alasanTidakBisaMulai() == null }
        assertEquals(null, a.ruang!!.peringatan(asli))
        a.sambungan.mulaiMain()
        tunggu(a, b, apa = "mulai") { b.main.n > 3 }
        val m = b.main.mulai!!
        assertEquals(terkirim.kode, m.peta!!.kode)
        assertEquals(mapOf("gowa" to 1, "pasai" to 0), DuniaPermainan.susunan(m, bima.ambil(m.peta!!.kode)).letak)
        assertEquals(1, bima.daftar().isi.single().dimainkan)
        listOf(a, b).forEach { it.sambungan.tutup() }
        ayu.hapus(terkirim.kode)
        assertEquals(0, bima.daftar().jumlah)
    }

    /** Server menulis ulang syarat minimumnya dalam JavaScript; putusannya harus selalu sama dengan di HP. */
    @Test fun syaratPetaDiServerSamaDenganDiHp() = denganServer { port ->
        val acak = Acak(17)
        var lulus = 0
        val peta = PetaBawaan.semua + List(45) { i ->
            val r = PembangkitPeta.buat(GayaPeta.values()[i % GayaPeta.values().size], 96, 2 + i % 3, i)
            val u = Ubin.values()
            when (i % 5) {
                0 -> r.buangTitik(0)
                1 -> repeat(6) { r.kuas(acak.nextInt(96), acak.nextInt(96), u[acak.nextInt(u.size)], 9) }
                2 -> acak.nextInt(20, 70).let { x -> r.garis(x, 0, x, 95, if (acak.nextInt(2) == 0) Ubin.GUNUNG else Ubin.LAUT, 9) }
                3 -> listOf(Ubin.HUTAN, Ubin.SEMAK, Ubin.EMAS, Ubin.BATU)[i / 5 % 4].let { h ->
                    for (y in 0 until 96) for (x in 0 until 96) if (r.ubin(x, y) == h && acak.nextInt(4) != 0) r.kuas(x, y, Ubin.TANAH, 1)
                }
                else -> r.titik[0].let { t -> repeat(9) { r.kuas(t.x + acak.nextInt(-16, 17), t.y + acak.nextInt(-16, 17), if (it % 2 == 0) Ubin.GUNUNG else Ubin.LAUT, 9) } }
            }
            r.jadi()
        }
        for ((i, p) in peta.withIndex()) {
            val alasan = gagal { LayananPeta("uji$i".padEnd(20, 'x'), AlamatServer("127.0.0.1", port)).kirim(p.dengan(judul = "Peta $i", pembuat = "Uji"), null) }
            val kurang = StandarPeta.periksa(p).filter { !it.terpenuhi }.map { it.keterangan }
            assertEquals(kurang.isEmpty(), alasan.isEmpty(), "peta $i: di HP $kurang, di server $alasan")
            if (kurang.isEmpty()) lulus++
        }
        assertTrue(lulus in 15..45, "hanya $lulus yang lulus, jadi perbandingannya tidak berarti")
        assertNotEquals(0, layanan(port, 'z').daftar().jumlah)
    }

    @Test fun serverMatiDilaporkanLaluDicobaLagi() {
        val hp = Hp("Ayu", 1)
        tunggu(hp, apa = "gagal dua kali") { hp.riwayat.count { it is Pesan.Sambungan && it.keadaan == Keadaan.TERPUTUS } == 2 }
        assertEquals("Server tidak bisa dihubungi", hp.riwayat.filterIsInstance<Pesan.Sambungan>().last { it.keadaan == Keadaan.TERPUTUS }.keterangan)
        hp.sambungan.tutup()
    }
}
