package id.aon.inti.jaringan

import id.aon.inti.DaftarKerajaan
import id.aon.inti.Kesulitan
import id.aon.inti.PetaBawaan
import id.aon.inti.Pilihan
import id.aon.inti.Tim
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Pilihan pemilik room dan obrolan. */
class RoomTest {
    /** Yang dilakukan server terhadap ubahan dari pemilik room. */
    private fun List<Kursi>.dengan(ubah: List<Ubahan>): List<Kursi> {
        val hasil = associateBy { it.kerajaan }.toMutableMap()
        for (u in ubah) if (u.izin == Izin.TUTUP) hasil.remove(u.kerajaan) else hasil[u.kerajaan] = Kursi(u.kerajaan, u.izin == Izin.BOT, u.tingkat, hasil[u.kerajaan]?.orang ?: 0)
        return hasil.values.toList()
    }

    private fun List<Kursi>.yang(izin: Izin) = DaftarKerajaan.semua.map { it.kode }.filter { AturanRoom.izin(this, it) == izin }

    @Test fun roomBaruMembukaKerajaanSepulau() {
        assertEquals(listOf("pasai", "melayu", "sriwijaya"), AturanRoom.kursiAwal("melayu").map { it.kerajaan })
        // Yang sendirian di pulaunya tidak punya teman sepulau, jadi semuanya dibuka.
        val sendirian = DaftarKerajaan.semua.first { p -> DaftarKerajaan.semua.count { it.pulau == p.pulau } == 1 }
        assertEquals(DaftarKerajaan.semua.size, AturanRoom.kursiAwal(sendirian.kode).size)
    }

    @Test fun membukaSekaligusTidakMenggangguYangSudahDipilih() {
        val awal = listOf(Kursi("sriwijaya", orang = 1), Kursi("melayu"), Kursi("bali", bot = true, tingkat = 2))
        val jawa = setOf("pajajaran", "mataram", "majapahit")
        val baru = awal.dengan(AturanRoom.bukaHanya(awal, jawa))
        assertEquals(listOf("sriwijaya", "pajajaran", "mataram", "majapahit"), baru.yang(Izin.TERBUKA))
        assertEquals(listOf("bali"), baru.yang(Izin.BOT))
        assertEquals(1, baru.first { it.kerajaan == "sriwijaya" }.orang)
        assertTrue(AturanRoom.bukaHanya(baru, jawa).isEmpty())
    }

    @Test fun botMengisiSisanyaLaluTingkatnyaDisamakan() {
        val awal = listOf(Kursi("sriwijaya", orang = 1), Kursi("melayu"))
        val penuh = awal.dengan(AturanRoom.sisanyaBot(awal, slot = 2, acuan = "sriwijaya", tingkat = Kesulitan.MUDAH))
        assertEquals(DaftarKerajaan.semua.size, penuh.size)
        assertEquals(listOf("melayu", "sriwijaya"), penuh.yang(Izin.TERBUKA))
        val sulit = penuh.dengan(AturanRoom.tingkatSemuaBot(penuh, Kesulitan.SULIT))
        assertTrue(sulit.filter { it.bot }.all { AturanRoom.tingkat(it.tingkat) == Kesulitan.SULIT })
        assertEquals(awal.map { it.kerajaan }, sulit.dengan(AturanRoom.tanpaBot(sulit)).map { it.kerajaan })
    }

    @Test fun botMenyisakanKerajaanUntukSlotKosong() {
        val semua = DaftarKerajaan.semua.map { Kursi(it.kode, orang = if (it.kode == "majapahit") 1 else 0) }
        val tiga = semua.dengan(AturanRoom.sisanyaBot(semua, slot = 3, acuan = "majapahit", tingkat = Kesulitan.SULIT))
        assertEquals(semua.size, tiga.size)
        val terbuka = tiga.yang(Izin.TERBUKA)
        assertEquals(3, terbuka.size)
        assertTrue(terbuka.all { DaftarKerajaan.dari(it)?.pulau == "Jawa" })
        // Tanpa slot kosong, semua yang tidak dimainkan orang menjadi bot; ditekan lagi tidak mengubah apa pun.
        val penuh = tiga.dengan(AturanRoom.sisanyaBot(tiga, slot = 1, acuan = "majapahit", tingkat = Kesulitan.SULIT))
        assertEquals(listOf("majapahit"), penuh.yang(Izin.TERBUKA))
        assertTrue(AturanRoom.sisanyaBot(penuh, slot = 1, acuan = "majapahit", tingkat = Kesulitan.SULIT).isEmpty())
    }

    @Test fun botMengisiTitikYangTersisa() {
        val semua = DaftarKerajaan.semua.map { Kursi(it.kode, orang = if (it.kode == "majapahit") 1 else 0) }
        val baru = semua.dengan(AturanRoom.penuhiTitik(semua, slot = 2, titik = 6, tingkat = Kesulitan.SULIT))
        assertEquals(4, baru.yang(Izin.BOT).size)
        assertEquals(1, baru.first { it.kerajaan == "majapahit" }.orang)
        assertTrue(AturanRoom.penuhiTitik(baru, slot = 2, titik = 6, tingkat = Kesulitan.SULIT).isEmpty())
        assertTrue(AturanRoom.penuhiTitik(baru, slot = 5, titik = 6, tingkat = Kesulitan.SULIT).isEmpty())
    }

    @Test fun titikMunculWajibDipilihDiPetaBuatan() {
        val orang = listOf(Orang(1, "Ayu", false, false, true))
        fun ruang(vararg k: Kursi) = IsiRuang("A", "A", false, 1, 1, 1, k.toList(), orang, 2, peta = RingkasPeta("k", "Padang", "Ayu", 2), kenalPeta = true)
        val bot = Kursi("bali", bot = true)
        assertTrue("kerajaanmu" in ruang(Kursi("gowa"), bot).alasanTidakBisaMulai()!!)
        assertTrue("titik di peta" in ruang(Kursi("gowa", orang = 1), bot).alasanTidakBisaMulai()!!)
        assertEquals(null, ruang(Kursi("gowa", orang = 1, titik = 1), bot).alasanTidakBisaMulai())
        assertTrue("2 titik" in ruang(Kursi("gowa", orang = 1, titik = 1), bot, Kursi("luwu", bot = true)).alasanTidakBisaMulai()!!)
        val pulau = PetaBawaan.dari("bawaan-gugus")!!
        assertTrue("jung" in ruang(Kursi("gowa", orang = 1, titik = 1), bot).peringatan(pulau)!!)
        assertEquals(null, ruang(Kursi("gowa", orang = 1), bot).peringatan(pulau))
    }

    private fun ucapan(no: Int, dari: Int) = Ucapan(no, dari, "O$dari", false, "", "ke-$no")

    @Test fun obrolanMenghitungYangBelumDibaca() {
        val o = Obrolan()
        o.ganti(listOf(ucapan(1, 0), ucapan(2, 5)))
        o.tambah(ucapan(3, 9))
        o.tambah(ucapan(4, 7))
        // Kabar room dan ucapan sendiri tidak dihitung.
        assertEquals(2, o.belumDibaca(saya = 9))
        o.dibaca()
        o.tambah(ucapan(4, 7))
        assertEquals(4, o.isi.size)
        o.tambah(ucapan(5, 7))
        // Tersambung lagi: riwayatnya dikirim ulang, yang sudah dibaca tetap terbaca.
        o.ganti((1..6).map { ucapan(it, 7) })
        assertEquals(2, o.belumDibaca(saya = 9))
        for (n in 7..300) o.tambah(ucapan(n, 7))
        assertEquals(Obrolan.MAKS, o.isi.size)
        o.kosongkan()
        assertEquals(0, o.belumDibaca(9))
    }

    @Test fun yangDatangSelagiTerputusDiberitahukan() {
        val o = Obrolan()
        // Baru masuk room: semuanya ucapan lama.
        assertEquals(emptyList<Ucapan>(), o.ganti(listOf(ucapan(1, 0), ucapan(2, 5))))
        o.tambah(ucapan(3, 5))
        // Kabar room (nomor 4) tidak ikut, begitu juga yang sudah pernah datang.
        assertEquals(listOf(5, 6), o.ganti(listOf(ucapan(2, 5), ucapan(3, 5), ucapan(4, 0), ucapan(5, 7), ucapan(6, 5))).map { it.no })
        assertEquals(emptyList<Ucapan>(), o.ganti(o.isi.toList()))
        o.kosongkan()
        assertEquals(emptyList<Ucapan>(), o.ganti(listOf(ucapan(8, 5))))
    }

    @Test fun ucapanPanjangTampilLebihLama() {
        assertTrue(Obrolan.lamaTampil("Siap!") >= 8000L)
        // Yang terpanjang masih sempat dibaca, sekitar 15 huruf tiap detik, tetapi tidak menutup layar terus.
        val terpanjang = Obrolan.lamaTampil("a".repeat(Obrolan.PANJANG))
        assertTrue(terpanjang >= Obrolan.PANJANG * 1000L / 15)
        assertTrue(terpanjang <= 20000L)
    }

    @Test fun ucapanDanRiwayatTerbaca() {
        val u = Pesan.baca("""{"t":"obrolan","no":3,"dari":2,"nama":"Bima","penonton":true,"kerajaan":"","isi":"halo \"teman\""}""") as Pesan.Obrolan
        assertEquals(Ucapan(3, 2, "Bima", true, "", "halo \"teman\""), u.ucapan)
        val r = Pesan.baca("""{"t":"riwayat","isi":[{"no":1,"dari":0,"nama":"","penonton":false,"kerajaan":"","isi":"Bima masuk"}]}""") as Pesan.Riwayat
        assertTrue(r.isi.single().kabar)
    }

    @Test fun ucapanCepatMuatDalamSatuKiriman() = assertTrue(Obrolan.CEPAT.all { it.length <= Obrolan.PANJANG })

    @Test fun `tim dititipkan di pilihan yang diteruskan server`() {
        val semua = DaftarKerajaan.semua.mapIndexed { i, p -> p.kode to (i * 5 + 3) % (Tim.BANYAK + 1) }.toMap()
        val isi = TimRoom.tulis(emptyMap(), semua)
        assertEquals(semua.filterValues { it != 0 }, TimRoom.baca { isi[it] })
        // Batas server: nama pendek, nilai sampai 1000, dan 16 pilihan termasuk yang lain.
        assertTrue(isi.all { (nama, n) -> nama.matches(Regex("[a-z0-9_]{1,16}")) && n in 0..1000 })
        assertTrue(isi.size + Pilihan.values().size <= 16)
        // Mengganti satu kerajaan hanya mengirim kelompoknya, tanpa mengubah tetangganya.
        val satu = TimRoom.tulis(semua, mapOf("bali" to 8))
        assertEquals(1, satu.size)
        assertEquals((semua + ("bali" to 8)).filterValues { it != 0 }, TimRoom.baca { satu[it] ?: isi[it] })
        assertTrue(TimRoom.baca { null }.isEmpty())
        assertTrue(TimRoom.baca { -5 }.isEmpty())
    }

    @Test fun `tim sekaligus untuk seluruh room`() {
        val kursi = listOf(Kursi("mataram", bot = true), Kursi("bali"), Kursi("majapahit", orang = 1), Kursi("gowa", orang = 2), Kursi("luwu", bot = true))
        val dua = AturanRoom.duaTim(kursi)
        assertTrue(dua["majapahit"] != dua["gowa"] && dua["mataram"] != dua["luwu"])
        assertEquals(mapOf("mataram" to 2, "bali" to 1, "majapahit" to 1, "gowa" to 1, "luwu" to 2), AturanRoom.pemainLawanBot(kursi))
        assertTrue(TimRoom.baca { TimRoom.tulis(dua, AturanRoom.semuaNetral())[it] }.isEmpty())
    }

    @Test fun `room memperingatkan bila semuanya setim`() {
        fun ruang(tim: Map<String, Int>) = IsiRuang("A", "a", false, 1, 1, 1, listOf(Kursi("mataram", orang = 1), Kursi("bali", bot = true), Kursi("majapahit", bot = true)), emptyList(), tim = tim)
        assertTrue("Bali" in ruang(emptyMap()).peringatan()!!)
        assertTrue("setim" in ruang(mapOf("mataram" to 1, "bali" to 1, "majapahit" to 1)).peringatan()!!)
        assertTrue("berbeda" in ruang(mapOf("mataram" to 1, "bali" to 2, "majapahit" to 1)).peringatan()!!)
    }
}
