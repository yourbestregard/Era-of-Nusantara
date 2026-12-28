package id.aon.inti

import id.aon.inti.jaringan.Perintah
import id.aon.inti.jaringan.jalankan
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KampungTest {
    private fun permainan(vararg kode: String, kendali: Kendali = Kendali.MANUSIA) =
        Permainan(Nusantara.buat(), Susunan(kode.map { Peserta(it, kendali) }, 0))

    private fun Permainan.jalan(detik: Int): Permainan { repeat(detik * 10) { perbarui(0.1f) }; return this }

    private fun Permainan.dusun(kode: String) = kampung.first { it.letak.kode == kode }

    private fun Permainan.taruh(k: Kampung, jenis: JenisUnit, nomor: Int, jumlah: Int) = List(jumlah) { i ->
        Warga(k.letak.x + 2.5f, k.letak.y - 1.5f + i % 4, jenis, nomor).also { tambah(it); it.posX = it.x; it.posY = it.y }
    }

    private fun Permainan.pegang(k: Kampung, nomor: Int) { k.pemegang = nomor }

    private fun Permainan.gedung(jenis: JenisBangunan, nomor: Int = 0): Bangunan {
        val c = pihak[nomor].candi
        val (x, y) = if (jenis.pesisir) letakDermaga(nomor)!!
        else (5..20).firstNotNullOf { r -> (-r..r).flatMap { dy -> (-r..r).map { dx -> c.x + dx to c.y + dy } }.firstOrNull { (x, y) -> bisaBangun(jenis, x, y, nomor) } }
        pihak[nomor].bangunGratis = true
        val b = suruhBangun(pihak[nomor], jenis, x, y, warga(nomor).filter { !it.prajurit })!!
        b.kemajuan = jenis.lamaBangun
        return b
    }

    @Test fun kampungTersebarDanJauhDariKota() {
        val peta = Nusantara.buat()
        assertTrue(peta.kampung.size >= 40, "hanya ${peta.kampung.size}")
        assertEquals(peta.kampung.size, peta.kampung.distinctBy { it.kode }.size)
        assertEquals(peta.kampung.size, peta.kampung.distinctBy { it.nama }.size)
        for (k in peta.kampung) {
            assertTrue(k.sumber != null && k.semenit > 0 || k.berkah != null, k.nama)
            assertTrue(peta.kerajaan.all { hypot(it.x - k.x, it.y - k.y) > Permainan.JARI_KAWASAN }, "${k.nama} di tanah kota")
            assertTrue(DaftarKerajaan.semua.any { it.kode == k.rupa }, k.nama)
            // Balainya bisa didatangi dari keempat sisi, dan tidak ada petak yang tertimpa dua kali.
            assertTrue(listOf(2 to 0, -2 to 0, 0 to 2, 0 to -2).all { (dx, dy) -> peta.bisaDilalui(k.x + dx, k.y + dy) }, k.nama)
            val tapak = k.benda.flatMap { b -> (-b.setengahY..b.setengahY).flatMap { dy -> (-b.setengahX..b.setengahX).map { dx -> b.x + dx to b.y + dy } } }
            assertEquals(tapak.size, tapak.toSet().size, k.nama)
            assertTrue(tapak.all { (x, y) -> k.berisi(x, y) }, k.nama)
        }
        assertTrue(Berkah.values().all { b -> peta.kampung.any { it.berkah == b } })
    }

    /** Peta tanpa kampung sama persis dengan peta versi lama, supaya simpanannya tetap terbuka. */
    @Test fun petaLamaTidakBerkampung() {
        val lama = Nusantara.buat(berkampung = false)
        val baru = Nusantara.buat()
        assertTrue(lama.kampung.isEmpty())
        val p = Permainan(lama, Susunan(listOf(Peserta("sriwijaya", Kendali.MANUSIA), Peserta("melayu", Kendali.KOMPUTER)), 0)).jalan(30)
        val isi = Simpanan.baca(Simpanan.tulis(FloatArray(3), p))!!
        assertTrue(isi.berkampung)
        // Di luar tanah kampung medannya tidak berubah.
        val beda = (0 until lama.lebar * lama.tinggi).filter { lama.medan(it % lama.lebar, it / lama.lebar) != baru.medan(it % lama.lebar, it / lama.lebar) }
        assertTrue(beda.all { i -> baru.kampung.any { abs(it.x - i % lama.lebar) <= 9 && abs(it.y - i / lama.lebar) <= 9 } })
    }

    @Test fun pasukanMenguasaiKampungLaluMendapatHasil() {
        val p = permainan("sriwijaya", "melayu")
        val k = p.dusun("bengkulu")
        assertEquals(-1, k.pemegang)
        p.taruh(k, JenisUnit.PRAJURIT, 0, 5)
        p.jalan(10)
        assertEquals(0, k.perebut)
        assertTrue(k.kemajuan in 0.3f..0.7f, "${k.kemajuan}")
        p.jalan(12)
        assertEquals(0, k.pemegang)
        val awal = p.stok(Sumber.MAKANAN)
        p.jalan(60)
        assertTrue(abs(p.stok(Sumber.MAKANAN) - awal - k.letak.semenit) <= 1, "${p.stok(Sumber.MAKANAN) - awal}")
    }

    @Test fun lebihBanyakPasukanLebihCepatDanWargaTidakDihitung() {
        fun lama(jenis: JenisUnit, jumlah: Int): Int {
            val p = permainan("sriwijaya", "melayu")
            val k = p.dusun("bengkulu")
            p.taruh(k, jenis, 0, jumlah)
            for (i in 0 until 90) { if (k.pemegang == 0) return i; p.jalan(1) }
            return -1
        }
        val sendiri = lama(JenisUnit.PRAJURIT, 1)
        val beramai = lama(JenisUnit.PRAJURIT, 8)
        assertTrue(beramai in 1 until sendiri, "$beramai dan $sendiri")
        assertEquals(-1, lama(JenisUnit.WARGA, 5))
        assertEquals(-1, lama(JenisUnit.PEDAGANG, 5))
    }

    @Test fun penguasaanLunturBilaDitinggalkanDanTerhentiSaatBentrok() {
        val p = permainan("sriwijaya", "melayu")
        val k = p.dusun("bengkulu")
        val regu = p.taruh(k, JenisUnit.PRAJURIT, 0, 5)
        p.jalan(12)
        val tadi = k.kemajuan
        // Lawannya datang: tidak ada yang maju selama berebut.
        val lawan = Warga(k.x + 2f, k.y + 4f, JenisUnit.GAJAH, 1).also(p::tambah)
        p.jalan(1)
        assertTrue(k.bentrok)
        assertTrue(k.kemajuan <= tadi + 0.05f)
        lawan.nyawa = 0
        for (w in regu) w.nyawa = 0
        p.jalan(25)
        assertEquals(-1, k.perebut)
        assertEquals(0f, k.kemajuan)
        assertEquals(-1, k.pemegang)
    }

    @Test fun kampungLawanBisaDirebutDanHasilnyaBerhenti() {
        val p = permainan("sriwijaya", "melayu")
        val k = p.dusun("bengkulu")
        p.pegang(k, 1)
        p.taruh(k, JenisUnit.PRAJURIT, 0, 5)
        val bunyi = ArrayList<Pair<Bunyi, Int>>()
        val awal = p.pihak[1].stok[Sumber.MAKANAN.ordinal]
        repeat(250) { p.perbarui(0.1f); p.kejadian.mapTo(bunyi) { it.bunyi to it.pihak } }
        assertEquals(0, k.pemegang)
        assertTrue(Bunyi.KAMPUNG_DISERANG to 1 in bunyi && Bunyi.KAMPUNG_LEPAS to 1 in bunyi && Bunyi.KAMPUNG_DIREBUT to 0 in bunyi)
        assertTrue(p.pihak[1].stok[Sumber.MAKANAN.ordinal] - awal <= 1)
    }

    @Test fun upetiMerangkulTanpaPerang() {
        val p = permainan("sriwijaya", "melayu")
        val k = p.dusun("bengkulu")
        assertEquals("Emas kurang (perlu ${Kampung.UPETI})", p.alasanTidakBisaUpeti(k))
        p.pihak[0].stok[Sumber.EMAS.ordinal] = 1000
        assertTrue(Perintah(Perintah.Jenis.UPETI, emptyList(), k.nomor).jalankan(p, 0) == 1)
        assertEquals(1000 - Kampung.UPETI, p.stok(Sumber.EMAS))
        assertEquals("Utusan sedang di jalan", p.alasanTidakBisaUpeti(k))
        assertEquals(Kampung.UPETI + Kampung.UPETI_TAMBAH, p.hargaUpeti())
        assertEquals(-1, k.pemegang)
        p.jalan(p.lamaUtusan(k).toInt() + 1)
        assertEquals(0, k.pemegang)
        assertEquals("Sudah bersahabat", p.alasanTidakBisaUpeti(k))
        assertTrue(p.alasanTidakBisaUpeti(k, 1)!!.startsWith("Memihak Sriwijaya"))
    }

    @Test fun utusanYangTerlambatMembawaPulangEmasnya() {
        val p = permainan("sriwijaya", "melayu")
        val k = p.dusun("bengkulu")
        for (s in p.pihak) s.stok[Sumber.EMAS.ordinal] = 500
        assertTrue(p.kirimUpeti(p.pihak[0], k) && p.kirimUpeti(p.pihak[1], k))
        p.jalan(60)
        val menang = k.pemegang
        assertTrue(menang >= 0)
        assertEquals(500 - Kampung.UPETI, p.pihak[menang].stok[Sumber.EMAS.ordinal])
        assertEquals(500, p.pihak[1 - menang].stok[Sumber.EMAS.ordinal])
    }

    @Test fun kampungSeberangPerluDermaga() {
        val p = permainan("sriwijaya", "melayu")
        p.pihak[0].stok[Sumber.EMAS.ordinal] = 1000
        val banda = p.dusun("banda")
        assertTrue(banda.pelabuhan >= 0)
        assertEquals("Di seberang laut: perlu dermaga", p.alasanTidakBisaUpeti(banda))
        p.gedung(JenisBangunan.DERMAGA)
        assertEquals(null, p.alasanTidakBisaUpeti(banda))
    }

    @Test fun kampungLainMemberiKemudahan() {
        val p = permainan("sriwijaya", "melayu")
        val gajah = p.biayaLatih(Latihan.GAJAH)
        p.pegang(p.dusun("pasemah"), 0)
        assertTrue(p.biayaLatih(Latihan.GAJAH).zip(gajah).all { (a, b) -> a.second < b.second })
        assertEquals(gajah, p.biayaLatih(Latihan.GAJAH, 1))
        assertEquals(Latihan.PRAJURIT.biaya, p.biayaLatih(Latihan.PRAJURIT))
        val jung = p.biayaLatih(Latihan.JUNG)
        p.pegang(p.dusun("jepara"), 0)
        assertTrue(p.biayaLatih(Latihan.JUNG)[0].second < jung[0].second)
        val tempa = p.biayaTempa(Ilmu.BILAH)
        p.pegang(p.dusun("kedah"), 0)
        assertTrue(p.biayaTempa(Ilmu.BILAH)[0].second < tempa[0].second)
        // Yang terluka pulih lebih cepat.
        fun pulih(berobat: Boolean): Int {
            val q = permainan("sriwijaya", "melayu")
            if (berobat) q.pegang(q.dusun("muarojambi"), 0)
            val w = Warga(q.candi.x + 2.5f, q.candi.y + 3.5f, JenisUnit.PRAJURIT, 0).also(q::tambah)
            w.nyawa = 10
            q.jalan(15)
            return w.nyawa
        }
        assertTrue(pulih(true) > pulih(false))
    }

    @Test fun kerajaanRuntuhMelepaskanKampungnya() {
        val p = permainan("sriwijaya", "melayu", "pasai")
        val k = p.dusun("bengkulu")
        p.pegang(k, 1)
        val gajah = Warga(p.pihak[1].candi.x + 3f, p.pihak[1].candi.y + 0f, JenisUnit.GAJAH, 0).also(p::tambah)
        p.pihak[1].candi.nyawa = 1
        p.gempur(p.pihak[1].candi, gajah)
        assertTrue(p.kalah(1))
        assertEquals(-1, k.pemegang)
    }

    // ---------- pedagang ----------

    @Test fun pedagangMembawaPulangEmas() {
        val p = permainan("sriwijaya", "melayu")
        val pasar = p.gedung(JenisBangunan.PASAR)
        val k = p.dusun("bengkulu")
        for (i in p.pihak[0].stok.indices) p.pihak[0].stok[i] = 100
        assertTrue(p.latih(pasar, Latihan.PEDAGANG))
        p.jalan(20)
        val w = p.warga.first { it.jenis == JenisUnit.PEDAGANG }
        // Belum ada kampung sahabat: menunggu di dekat pasar.
        assertTrue(hypot(w.x - pasar.x, w.y - pasar.y) < 8f)
        assertEquals("Belum ada kampung yang bersahabat", p.alasanTanpaNiaga(JenisUnit.PEDAGANG))
        p.pegang(k, 0)
        assertEquals(null, p.alasanTanpaNiaga(JenisUnit.PEDAGANG))
        val awal = p.stok(Sumber.EMAS)
        var tiba = false
        repeat(1500) { p.perbarui(0.1f); if (w.muatan > 0) tiba = true }
        assertTrue(tiba && w.niaga == k.nomor)
        val dapat = p.stok(Sumber.EMAS) - awal
        assertTrue(dapat >= hasilNiaga(JenisUnit.PEDAGANG, pasar.x, pasar.y, k) , "$dapat")
    }

    @Test fun pedagangDisuruhKeKampungLainDanBerhentiBilaDisuruhBerjalan() {
        val p = permainan("sriwijaya", "melayu")
        p.gedung(JenisBangunan.PASAR)
        val bengkulu = p.dusun("bengkulu")
        val lampung = p.dusun("lampung")
        val w = Warga(p.candi.x + 3.5f, p.candi.y + 3.5f, JenisUnit.PEDAGANG, 0).also(p::tambah)
        // Belum bersahabat: perintahnya tidak diterima.
        assertEquals(0, Perintah(Perintah.Jenis.NIAGA, listOf(w.id), lampung.nomor).jalankan(p, 0))
        p.pegang(bengkulu, 0); p.pegang(lampung, 0)
        assertEquals(1, Perintah(Perintah.Jenis.NIAGA, listOf(w.id), bengkulu.nomor).jalankan(p, 0))
        p.jalan(3)
        assertEquals(bengkulu.nomor, w.niaga)
        assertTrue(w.berjalan)
        assertEquals(1, Perintah(Perintah.Jenis.JALAN, listOf(w.id), p.candi.x + 4, p.candi.y + 4).jalankan(p, 0))
        p.jalan(20)
        assertTrue(!w.berjalan && w.niaga == Niaga.ISTIRAHAT)
        assertEquals(1, Perintah(Perintah.Jenis.NIAGA, listOf(w.id), -1).jalankan(p, 0))
        p.jalan(3)
        assertTrue(w.berjalan)
    }

    @Test fun pedagangYangDicegatMeninggalkanEmasnya() {
        val p = permainan("sriwijaya", "melayu")
        val w = Warga(200.5f, 200.5f, JenisUnit.PEDAGANG, 0).also(p::tambah)
        w.muatan = 30; w.jenisMuatan = Sumber.EMAS; w.nyawa = 1
        val lawan = Warga(201.5f, 200.5f, JenisUnit.PRAJURIT, 1).also(p::tambah)
        val awal = p.pihak[1].stok[Sumber.EMAS.ordinal]
        p.lukaiUntukUji(w, lawan)
        assertEquals(awal + 30, p.pihak[1].stok[Sumber.EMAS.ordinal])
    }

    @Test fun kapalDagangKeSeberang() {
        val p = permainan("sriwijaya", "melayu")
        val dermaga = p.gedung(JenisBangunan.DERMAGA)
        val k = p.dusun("bangka")
        p.pegang(k, 0)
        assertEquals("Kampung sahabatmu di seberang laut: pakai kapal dagang", p.alasanTanpaNiaga(JenisUnit.PEDAGANG))
        for (i in p.pihak[0].stok.indices) p.pihak[0].stok[i] = 200
        assertTrue(p.latih(dermaga, Latihan.KAPAL_DAGANG))
        val awal = p.stok(Sumber.EMAS)
        p.jalan(150)
        assertTrue(p.stok(Sumber.EMAS) - awal >= hasilNiaga(JenisUnit.KAPAL_DAGANG, dermaga.x, dermaga.y, k), "${p.stok(Sumber.EMAS) - awal}")
    }

    /** Makin jauh kampungnya, makin banyak sekali jalan, tetapi hasil tiap menitnya tidak jauh berbeda. */
    @Test fun hasilDagangSebandingDenganJarak() {
        val p = permainan("sriwijaya", "melayu")
        val dekat = p.dusun("pasemah")
        val jauh = p.dusun("barus")
        val c = p.candi
        assertTrue(hasilNiaga(JenisUnit.PEDAGANG, c.x, c.y, jauh) > 2 * hasilNiaga(JenisUnit.PEDAGANG, c.x, c.y, dekat))
    }

    // ---------- komputer, simpanan, dan ketetapan ----------

    /** Melayu dijalankan komputer, dengan [pasukan] prajurit di kotanya; Sriwijaya hanya bertahan. */
    private fun melawanKomputer(pasukan: Int, tingkat: Kesulitan = Kesulitan.SULIT): Permainan {
        val p = Permainan(Nusantara.buat(), Susunan(listOf(Peserta("sriwijaya", Kendali.PENJAGA), Peserta("melayu", Kendali.KOMPUTER, tingkat)), 0))
        repeat(pasukan) { i -> p.tambah(Warga(p.pihak[1].candi.x + 3.5f + i % 4, p.pihak[1].candi.y + 3.5f + i / 4, JenisUnit.PRAJURIT, 1)) }
        return p
    }

    @Test fun komputerMengirimUpetiSesudahKotanyaTerjaga() {
        val p = melawanKomputer(6)
        p.pihak[1].stok[Sumber.EMAS.ordinal] = 400
        p.jalan(80)
        assertTrue(p.kampung.any { it.pemegang == 1 }, "belum ada kampung")
        assertTrue(p.kampung.count { it.pemegang == 1 || it.sisaUtusan(1) != null } <= Kesulitan.SULIT.kampung)
        val q = melawanKomputer(0)
        q.pihak[1].stok[Sumber.EMAS.ordinal] = 400
        q.jalan(20)
        assertTrue(q.kampung.none { it.sisaUtusan(1) != null }, "pasukannya belum ada")
    }

    @Test fun komputerMerebutKampungLawanLaluPulang() {
        val p = melawanKomputer(14)
        val k = p.dusun("tanahdatar")
        p.pegang(k, 0)
        // Sudah lewat waktunya, tetapi gelombangnya belum cukup besar untuk menyerbu kota.
        p.waktu = Kesulitan.SULIT.seranganPertama + 1f
        p.pihak[1].komputer!!.besarGelombang = 40
        var direbut = false
        repeat(1200) { p.perbarui(0.1f); if (k.pemegang == 1) direbut = true }
        assertTrue(direbut)
        p.jalan(20)
        assertTrue(p.pihak[1].komputer!!.perantau.tujuan != k.nomor)
    }

    @Test fun komputerMelatihPedagang() {
        val p = melawanKomputer(0, Kesulitan.SANGAT_SULIT)
        p.gedung(JenisBangunan.PASAR, 1)
        p.pegang(p.dusun("tanahdatar"), 1)
        for (i in p.pihak[1].stok.indices) p.pihak[1].stok[i] = 300
        p.jalan(40)
        assertTrue(p.pihak[1].unit.any { it.jenis == JenisUnit.PEDAGANG })
    }

    @Test fun simpananMelanjutkanPersis() {
        fun baru() = Permainan(Nusantara.buat(), Susunan(listOf("sriwijaya", "melayu").map { Peserta(it, Kendali.KOMPUTER, Kesulitan.SANGAT_SULIT) }, -1))
        val a = baru()
        repeat(4500) { a.perbarui(0.1f) }
        // Sebuah kampung sedang dikuasai, satu didatangi utusan, dan seorang pedagang di jalan.
        a.pegang(a.dusun("bengkulu"), 0)
        a.pihak[1].stok[Sumber.EMAS.ordinal] += 500
        assertTrue(a.kirimUpeti(a.pihak[1], a.dusun("barus")))
        a.taruh(a.dusun("muarojambi"), JenisUnit.PRAJURIT, 1, 3)
        val w = Warga(a.candi.x + 3.5f, a.candi.y + 3.5f, JenisUnit.PEDAGANG, 0).also(a::tambah)
        repeat(50) { a.perbarui(0.1f) }
        assertTrue(w.niaga >= 0 && a.dusun("muarojambi").kemajuan > 0f)
        val b = baru()
        assertTrue(b.pulihkan(a.simpan()))
        assertEquals(a.cap(), b.cap())
        repeat(1200) { a.perbarui(0.1f); b.perbarui(0.1f) }
        assertEquals(a.cap(), b.cap())
    }
}
