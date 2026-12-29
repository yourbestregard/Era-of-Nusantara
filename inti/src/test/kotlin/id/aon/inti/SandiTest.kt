package id.aon.inti

import id.aon.inti.jaringan.Penyuruh
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Telik sandi, anjing penjaga, dukun, dan tabib. */
class SandiTest {
    /** Tanah datar tanpa siapa pun; kota pihak 0 di barat, pihak 1 di timur, dan [banyak] - 2 lagi di utara. */
    private fun arena(banyak: Int = 2, kendali: Kendali = Kendali.MANUSIA, tingkat: Kesulitan = Kesulitan.SANGAT_SULIT, tim: List<Int> = emptyList(), ganti: Boolean = false): Permainan {
        val kode = listOf("sriwijaya", "majapahit", "mataram").take(banyak)
        val letak = listOf(8 to 30, 62 to 30, 34 to 8)
        val kota = kode.mapIndexed { i, k -> Kerajaan(k, letak[i].first + 0f, letak[i].second + 0f) }
        val p = Permainan(
            Peta(LEBAR, TINGGI, Array(LEBAR * TINGGI) { if (it / LEBAR >= LAUT) Medan.LAUT else Medan.DATARAN }, kota, kota.map { Benda("candi_${it.kode}", it.x.toInt(), it.y.toInt(), 1, 1) }),
            Susunan(kode.mapIndexed { i, k -> Peserta(k, if (i == 0) Kendali.MANUSIA else kendali, tingkat, tim.getOrElse(i) { Tim.NETRAL }) }, 0, bantuOtomatis = false, aturan = Aturan().dengan(Pilihan.GANTI_TIM, ganti)),
        )
        p.pihak.forEach { it.unit.clear(); it.zaman = Zaman.KEMAHARAJAAN }
        return p
    }

    private fun taruh(p: Permainan, jenis: JenisUnit, x: Int, y: Int, pihak: Int = 0) = Warga(x + 0.5f, y + 0.5f, jenis, pihak).also { p.tambah(it) }
    private fun dirikan(p: Permainan, jenis: JenisBangunan, x: Int, y: Int, pihak: Int = 1) = Bangunan(jenis, x, y, pihak).also { p.dirikan(it) }

    /** Majukan, dan kembalikan semua kejadiannya. */
    private fun maju(p: Permainan, detik: Float): List<Kejadian> {
        val semua = ArrayList<Kejadian>()
        repeat((detik * 20).toInt()) { p.perbarui(0.05f); semua.addAll(p.kejadian) }
        return semua
    }

    // ---------- telik sandi ----------

    @Test fun telikSandiMencuriEmasTanpaDiserang() {
        val p = arena()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 45, 30)
        // Penjaga di sepanjang jalannya tidak curiga.
        repeat(4) { taruh(p, JenisUnit.PRAJURIT, 50 + 2 * it, 30, 1) }
        p.pihak[0].stok[Sumber.EMAS.ordinal] = 10
        p.pihak[1].stok[Sumber.EMAS.ordinal] = 400
        assertTrue(w.tersamar(1) && !w.tersamar(0))
        assertEquals(1, p.samaran(w))
        p.pilih(w)
        assertEquals(1, Penyuruh(p).serang(p.pihak[1].candi))
        val k = maju(p, 25f).single { it.bunyi == Bunyi.SUSUP }
        assertEquals(listOf(1, 0, 60), listOf(k.pihak, k.oleh, k.jumlah))
        assertEquals(Siasat.CURI, k.siasat)
        assertEquals(70, p.pihak[0].stok[Sumber.EMAS.ordinal])
        assertEquals(340, p.pihak[1].stok[Sumber.EMAS.ordinal])
        // Sekali pakai, tetapi tidak dihitung gugur.
        assertTrue(p.warga.isEmpty())
        assertEquals(0, p.catatan(0).gugur)
        assertEquals(60, p.catatan(0).curian)
        assertTrue(p.jenazah.isEmpty())
    }

    @Test fun curiannyaDibatasi() {
        val p = arena()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 60, 33)
        p.pihak[1].stok[Sumber.EMAS.ordinal] = 5000
        val awal = p.pihak[0].stok[Sumber.EMAS.ordinal]
        assertEquals(1, p.suruhSerang(listOf(w), null, p.pihak[1].candi))
        maju(p, 6f)
        assertEquals(awal + Sandi.CURIAN_TERBANYAK, p.pihak[0].stok[Sumber.EMAS.ordinal])
    }

    @Test fun telikSandiMenghentikanLatihanDanMenara() {
        val p = arena()
        p.pihak[1].stok.fill(5000)
        val barak = dirikan(p, JenisBangunan.BARAK, 50, 40)
        val menara = dirikan(p, JenisBangunan.MENARA, 50, 20)
        assertTrue(p.latih(barak, Latihan.PRAJURIT))
        assertEquals(1, p.suruhSerang(listOf(taruh(p, JenisUnit.TELIK_SANDI, 47, 41)), null, barak))
        maju(p, 6f)
        assertTrue(barak.kacau > 35f)
        val lama = barak.lamaLatih
        maju(p, 20f)
        assertEquals(lama, barak.lamaLatih)
        maju(p, 40f)
        assertEquals(1, p.pihak[1].unit.size)
        // Menara yang dikacaukan tidak memanah.
        assertEquals(1, p.suruhSerang(listOf(taruh(p, JenisUnit.TELIK_SANDI, 50, 22)), null, menara))
        maju(p, 4f)
        assertTrue(menara.kacau > 0f)
        val sasaran = taruh(p, JenisUnit.WARGA, 50, 24)
        maju(p, 6f)
        assertEquals(sasaran.nyawaPenuh, sasaran.nyawa)
        maju(p, Sandi.LAMA_KACAU)
        assertTrue(sasaran.nyawa < sasaran.nyawaPenuh)
    }

    @Test fun mengintipMemperlihatkanYangDilihatLawan() {
        val p = arena()
        val rumah = dirikan(p, JenisBangunan.RUMAH, 50, 40)
        val jauh = taruh(p, JenisUnit.PRAJURIT, 66, 12, 1)
        val w = taruh(p, JenisUnit.TELIK_SANDI, 47, 40)
        maju(p, 1f)
        assertTrue(!p.tampak(jauh, 0))
        assertEquals(1, p.suruhSerang(listOf(w), null, rumah))
        maju(p, 5f)
        assertEquals(listOf(1), p.diintip(0).map { it.first })
        assertTrue(p.tampak(jauh, 0) && !p.tampak(rumah.let { taruh(p, JenisUnit.WARGA, 8, 40) }, 1))
        maju(p, Sandi.LAMA_INTIP)
        assertTrue(p.diintip(0).isEmpty())
        assertTrue(!p.tampak(jauh, 0))
    }

    @Test fun bangunanLainDanGerbangTertutupTidakBisaDisusupi() {
        val p = arena()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 45, 30)
        assertEquals(0, p.suruhSerang(listOf(w), null, dirikan(p, JenisBangunan.LADANG, 50, 40)))
        val rumah = dirikan(p, JenisBangunan.RUMAH, 50, 20)
        // Dikelilingi pagar bergerbang: hanya orang sendiri yang bisa lewat.
        for (dy in -3..3) for (dx in -3..3) if (maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) == 3)
            dirikan(p, if (dx == -3 && dy == 0) JenisBangunan.GERBANG_KAYU else JenisBangunan.PAGAR, 50 + dx, 20 + dy)
        assertEquals(0, p.suruhSerang(listOf(w), null, rumah))
        // Pagarnya selesai selagi ia di jalan: ia berhenti, tidak merobohkannya.
        val candi = p.pihak[1].candi
        assertEquals(1, p.suruhSerang(listOf(w), null, candi))
        maju(p, 2f)
        for (dy in -3..3) for (dx in -3..3) if (maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) == 3) dirikan(p, JenisBangunan.PAGAR, candi.x + dx, candi.y + dy)
        p.alihkanJalur()
        maju(p, 20f)
        assertEquals(null, w.incaranGedung)
        assertEquals(emptyList(), p.pihak[1].gedung.filter { it.nyawa != it.nyawaPenuh }.map { "${it.jenis} ${it.nyawa}/${it.nyawaPenuh}" })
        assertTrue(w.nyawa > 0)
    }

    @Test fun menaraMembongkarPenyamaranYangBerlamaLama() {
        val p = arena()
        dirikan(p, JenisBangunan.MENARA, 40, 20)
        val lewat = taruh(p, JenisUnit.TELIK_SANDI, 40, 32)
        val diam = taruh(p, JenisUnit.TELIK_SANDI, 40, 23)
        maju(p, 2f)
        assertTrue(diam.tersamar(1) && diam.nyawa == diam.nyawaPenuh)
        val k = maju(p, 2f)
        assertTrue(diam.terbongkar)
        assertEquals(listOf(0 to 1), k.filter { it.bunyi == Bunyi.TELIK_TERBONGKAR }.map { it.pihak to it.oleh })
        maju(p, 8f)
        assertTrue(diam.nyawa <= 0)
        assertTrue(lewat.tersamar(1) && lewat.nyawa == lewat.nyawaPenuh)
        assertEquals(1, p.catatan(0).gugur)
    }

    @Test fun menyamarLagiSesudahAman() {
        val p = arena()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 40, 20)
        p.sandi.bongkar(w, 1)
        maju(p, Sandi.LAMA_TERBONGKAR - 1f)
        assertTrue(w.terbongkar)
        maju(p, 2f)
        assertTrue(w.tersamar(1))
    }

    @Test fun pasukanYangMemeriksaDariDekatMengenalinya() {
        val p = arena()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 40, 20)
        val o = taruh(p, JenisUnit.PRAJURIT, 52, 20, 1)
        // Masih jauh: didatangi dulu, tanpa membuka rahasianya.
        assertEquals(1, p.suruhSerang(listOf(o), w, null))
        assertEquals(null, o.incaran)
        assertTrue(w.tersamar(1))
        // Begitu dekat ia langsung dikenali dan diserang, tanpa perintah kedua.
        val k = maju(p, 14f)
        assertEquals(listOf(0 to 1), k.filter { it.bunyi == Bunyi.TELIK_TERBONGKAR }.map { it.pihak to it.oleh })
        assertTrue(w.nyawa <= 0)
        assertEquals(null, o.memeriksa)
    }

    @Test fun yangMemeriksaMengikutiSasaranYangBerjalan() {
        val p = arena()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 40, 20)
        val o = taruh(p, JenisUnit.PENDEKAR, 52, 20, 1)
        assertEquals(1, p.suruhSerang(listOf(o), w, null))
        assertEquals(1, p.berangkatkan(listOf(w), 40, 32))
        maju(p, 25f)
        assertTrue(w.nyawa <= 0)
        // Perintah lain membatalkannya.
        val lain = taruh(p, JenisUnit.TELIK_SANDI, 30, 20)
        p.suruhSerang(listOf(o), lain, null)
        p.berangkatkan(listOf(o), 55, 32)
        maju(p, 12f)
        assertTrue(lain.tersamar(1) && o.memeriksa == null)
    }

    @Test fun pemilikYangTampakMenurutSiapaYangMelihat() {
        val p = arena(3)
        val w = taruh(p, JenisUnit.TELIK_SANDI, 52, 30)
        assertEquals(listOf(0, 1, 1), List(3) { p.pemilikTampak(w, it) })
        assertEquals(0f, p.curiga(w))
        assertTrue(p.bisaMenyusup(w, p.pihak[1].candi) && !p.bisaMenyusup(w, p.pihak[0].candi))
        dirikan(p, JenisBangunan.MENARA, 52, 28)
        maju(p, 1.5f)
        assertTrue(p.curiga(w) in 0.4f..0.6f)
        p.sandi.bongkar(w, 1)
        assertEquals(listOf(0, 0, 0), List(3) { p.pemilikTampak(w, it) })
        // Yang sudah kalah tinggal menonton, jadi melihat yang sebenarnya.
        maju(p, 0.1f)
        w.ketahuan = 0f
        p.pihak[2].kalah = true
        assertEquals(listOf(1, 0), listOf(p.pemilikTampak(w, 1), p.pemilikTampak(w, 2)))
    }

    // ---------- sekutu ----------

    /** Kerajaan 0 dan 2 setim melawan 1. */
    private fun bersekutu() = arena(3, tim = listOf(1, 2, 1))

    private fun damaikan(p: Permainan, a: Int, b: Int) = assertTrue(p.hubungan.ajukan(a, b) && p.hubungan.jawab(b, a, true))

    @Test fun telikSandiDikenaliSekutunya() {
        val p = bersekutu()
        val w = taruh(p, JenisUnit.TELIK_SANDI, 36, 14)
        // Anjing, menara, dan prajurit sekutu membiarkannya.
        val anjing = taruh(p, JenisUnit.ANJING, 38, 14, 2)
        dirikan(p, JenisBangunan.MENARA, 36, 16, 2)
        assertEquals(listOf(0, 1, 0), List(3) { p.pemilikTampak(w, it) })
        val k = maju(p, 8f)
        assertTrue(k.none { it.bunyi == Bunyi.TELIK_TERBONGKAR || it.bunyi == Bunyi.GONGGONG })
        assertTrue(w.nyawa == w.nyawaPenuh && anjing.incaran == null)
        // Ia juga tidak menyusup ke kota sekutunya.
        assertTrue(!p.bisaMenyusup(w, p.pihak[2].candi) && p.bisaMenyusup(w, p.pihak[1].candi))
        assertEquals(0, p.suruhSerang(listOf(w), null, p.pihak[2].candi))
        // Telik sandi lawan meniru salah satu dari keduanya, dan menipu keduanya.
        val asing = taruh(p, JenisUnit.TELIK_SANDI, 34, 18, 1)
        assertEquals(listOf(2, 1, 2), List(3) { p.pemilikTampak(asing, it) })
        assertEquals(p.nyawaTampak(asing, 0), taruh(p, JenisUnit.PRAJURIT, 5, 5, 2).nyawaPenuh.let { it to it })
        assertEquals(asing.nyawa to asing.nyawaPenuh, p.nyawaTampak(asing, 1))
    }

    @Test fun anjingDanIntipanBergunaBagiSekutu() {
        val p = bersekutu()
        p.waktu = Permainan.DETIK_SIANG + 20f
        val w = taruh(p, JenisUnit.PRAJURIT, 38, 30, 1)
        taruh(p, JenisUnit.WARGA, 38, 35)
        assertEquals(1, p.padamkan(listOf(w), true))
        maju(p, 0.6f)
        assertTrue(w.tersembunyi(0) && w.tersembunyi(2))
        // Anjing kerajaan 2 menciumnya, jadi kerajaan 0 pun melihatnya.
        taruh(p, JenisUnit.ANJING, 33, 30, 2).let { it.posX = it.x; it.posY = it.y }
        maju(p, 0.6f)
        assertTrue(!w.tersembunyi(0) && !w.tersembunyi(2))
        // Yang diintip kerajaan 0 tampak juga bagi sekutunya.
        val jauh = taruh(p, JenisUnit.WARGA, 66, 38, 1)
        maju(p, 0.6f)
        assertTrue(!p.tampak(jauh, 0) && !p.tampak(jauh, 2))
        p.pihak[0].mengintip[1] = 10f
        maju(p, 0.6f)
        assertTrue(p.tampak(jauh, 0) && p.tampak(jauh, 2))
    }

    @Test fun dukunTidakMenyihirSekutuDanMelepasSesudahBerdamai() {
        val p = arena(3, ganti = true)
        val d = taruh(p, JenisUnit.DUKUN, 40, 30)
        val o = taruh(p, JenisUnit.PRAJURIT, 43, 30, 1)
        assertEquals(1, p.suruhSerang(listOf(d), o, null))
        maju(p, 6f)
        assertTrue(o.pihak == 0 && o.asal == 1 && d.kendalian === o)
        // Berdamai: orangnya dikembalikan.
        val nyawa = o.nyawa to d.nyawa
        damaikan(p, 0, 1)
        val k = maju(p, 0.5f)
        assertEquals(listOf(1 to 0), k.filter { it.bunyi == Bunyi.SIHIR_LEPAS }.map { it.pihak to it.oleh })
        assertTrue(o.pihak == 1 && o.asal == -1 && o in p.pihak[1].unit && d.kendalian !== o)
        // Sekutu tidak bisa disihir, dan tidak ada yang saling menyerang.
        assertEquals(0, p.suruhSerang(listOf(d), o, null))
        maju(p, 8f)
        assertEquals(1, o.pihak)
        assertEquals(nyawa, o.nyawa to d.nyawa)
        // Kerajaan ketiga masih lawan.
        val lain = taruh(p, JenisUnit.PRAJURIT, 40, 27, 2)
        assertEquals(1, p.suruhSerang(listOf(d), lain, null))
        maju(p, 6f)
        assertEquals(0, lain.pihak)
    }

    @Test fun berdamaiMembatalkanPenyusupanDanPemeriksaan() {
        val p = arena(3, ganti = true)
        p.pihak[1].stok[Sumber.EMAS.ordinal] = 400
        val w = taruh(p, JenisUnit.TELIK_SANDI, 45, 30)
        val o = taruh(p, JenisUnit.PENDEKAR, 60, 42, 1)
        assertEquals(1, p.suruhSerang(listOf(w), null, p.pihak[1].candi))
        assertEquals(1, p.suruhSerang(listOf(o), w, null))
        maju(p, 1f)
        assertTrue(o.memeriksa === w && w.incaranGedung != null)
        damaikan(p, 0, 1)
        val k = maju(p, 20f)
        assertTrue(k.none { it.bunyi == Bunyi.SUSUP || it.bunyi == Bunyi.TELIK_TERBONGKAR })
        assertTrue(w.nyawa == w.nyawaPenuh && w.incaranGedung == null && o.memeriksa == null)
        assertEquals(400, p.pihak[1].stok[Sumber.EMAS.ordinal])
    }

    // ---------- anjing penjaga ----------

    @Test fun anjingMenggigitTelikSandiSekaliLaluKembaliKePosnya() {
        val p = arena()
        val a = taruh(p, JenisUnit.ANJING, 50, 20, 1)
        val w = taruh(p, JenisUnit.TELIK_SANDI, 40, 20)
        maju(p, 2f)
        assertTrue(w.tersamar(1) && a.incaran == null)
        p.berangkatkan(listOf(w), 47, 20)
        val k = maju(p, 6f)
        assertTrue(w.nyawa <= 0)
        assertEquals(1, k.count { it.bunyi == Bunyi.PUKUL })
        assertTrue(k.any { it.bunyi == Bunyi.GONGGONG && it.pihak == 1 && it.jumlah == 1 })
        assertTrue(k.any { it.bunyi == Bunyi.TELIK_TERBONGKAR })
        maju(p, 5f)
        assertTrue(hypot(a.x - 50.5f, a.y - 20.5f) < 1f, "${a.x}, ${a.y}")
        assertEquals(Pangkat.BIASA, a.pangkat)
        // Anjingnya sendiri tidak membedakan siapa pemilik posnya: tempat yang ditunjuk pemain menjadi posnya.
        p.berangkatkan(listOf(a), 40, 26)
        maju(p, 12f)
        assertTrue(hypot(a.posX - 40.5f, a.posY - 26.5f) < 1.5f && hypot(a.x - a.posX, a.y - a.posY) < 1f)
    }

    @Test fun anjingTidakTerpancingJauh() {
        val p = arena()
        val a = taruh(p, JenisUnit.ANJING, 40, 20, 1)
        // Lebih cepat sedikit daripada anjing tidak ada; penunggang jara yang berlari lurus tetap memancingnya.
        val w = taruh(p, JenisUnit.PENUNGGANG_JARA, 34, 20)
        w.nyawa = 1000
        p.pihak[0].unit.forEach { it.posX = it.x }
        p.berangkatkan(listOf(w), 12, 20)
        w.tujuanSergap = -1
        var terjauh = 0f
        repeat(400) { p.perbarui(0.05f); terjauh = maxOf(terjauh, 40.5f - a.x) }
        assertTrue(terjauh in 3f..Sandi.JARAK_KEJAR + 1f, "$terjauh")
        assertTrue(hypot(a.x - 40.5f, a.y - 20.5f) < 1f)
    }

    @Test fun anjingMenciumPasukanTanpaObor() {
        for (jenis in listOf(JenisUnit.ANJING, JenisUnit.PRAJURIT)) {
            val p = arena()
            p.waktu = Permainan.DETIK_SIANG + 20f
            taruh(p, jenis, 40, 20, 1)
            val w = taruh(p, JenisUnit.PRAJURIT, 45, 20)
            assertEquals(1, p.padamkan(listOf(w), true))
            maju(p, 1.2f)
            assertEquals(jenis == JenisUnit.ANJING, p.tampak(w, 1), jenis.nama)
        }
    }

    @Test fun anjingTidakMerebutKampungDanTidakMenyerangBangunan() {
        val p = arena()
        val a = taruh(p, JenisUnit.ANJING, 40, 30)
        val o = taruh(p, JenisUnit.PRAJURIT, 40, 31)
        val barak = dirikan(p, JenisBangunan.BARAK, 50, 40)
        assertEquals(0, p.suruhSerang(listOf(a), null, barak))
        // Dalam rombongan ia hanya mengiringi.
        assertEquals(1, p.suruhSerang(listOf(a, o), null, barak))
        assertEquals(null, a.incaranGedung)
        maju(p, 15f)
        assertTrue(hypot(a.x - 50.5f, a.y - 40.5f) < 5f && o.incaranGedung === barak)
        assertTrue(!a.berbaris && o.berbaris)
        assertEquals(0, p.padamkan(listOf(a), true))
    }

    // ---------- dukun ----------

    /** Dukun pihak 0 sudah mengendalikan seorang [jenis] milik pihak 1. */
    private fun terkendali(jenis: JenisUnit, banyak: Int = 2): Triple<Permainan, Warga, Warga> {
        val p = arena(banyak)
        val d = taruh(p, JenisUnit.DUKUN, 30, 20)
        val o = taruh(p, jenis, 34, 20, 1)
        val k = maju(p, 3f)
        assertEquals(listOf(Triple(1, 0, jenis)), k.filter { it.bunyi == Bunyi.SIHIR }.map { Triple(it.pihak, it.oleh, it.satuan) })
        assertEquals(o, d.kendalian)
        return Triple(p, d, o)
    }

    @Test fun dukunMengendalikanSatuOrangSelamaIaHidup() {
        val (p, d, o) = terkendali(JenisUnit.GAJAH)
        assertEquals(listOf(0, 1), listOf(o.pihak, o.asal))
        assertTrue(o in p.pihak[0].unit && o !in p.pihak[1].unit)
        // Jatah tempat tinggalnya tidak pindah.
        assertEquals(1, p.penduduk(0))
        // Tetangganya tidak ikut dikendalikan selagi yang pertama masih hidup.
        val lain = taruh(p, JenisUnit.WARGA, 28, 20, 1)
        assertTrue(maju(p, 6f).none { it.bunyi == Bunyi.SIHIR })
        assertEquals(1, lain.pihak)
        // Orang itu menuruti perintah pemilik barunya.
        p.pilih(o)
        assertEquals(1, Penyuruh(p).jalan(30, 40))
        maju(p, 3f)
        assertTrue(o.y > 21f)
        d.nyawa = 0
        val k = maju(p, 0.1f)
        assertEquals(listOf(1 to 0), k.filter { it.bunyi == Bunyi.SIHIR_LEPAS }.map { it.pihak to it.oleh })
        assertEquals(listOf(1, -1), listOf(o.pihak, o.asal))
        assertTrue(o in p.pihak[1].unit && o !in p.pihak[0].unit && !o.terpilih && o.jalur.isEmpty())
        assertEquals(o.nyawaPenuh, o.nyawa)
    }

    @Test fun perintahBaruMelepaskanYangLama() {
        val (p, d, o) = terkendali(JenisUnit.PRAJURIT)
        val baru = taruh(p, JenisUnit.PEMANAH, 30, 25, 1)
        for (w in listOf(d, o, baru)) w.nyawa = 900
        p.pilih(d)
        assertEquals(1, Penyuruh(p).serang(baru))
        maju(p, 8f)
        assertEquals(listOf(1, 0), listOf(o.pihak, baru.pihak))
        assertEquals(baru, d.kendalian)
    }

    @Test fun yangTidakMempanDisihir() {
        val p = arena()
        val d = taruh(p, JenisUnit.DUKUN, 30, 20)
        val pegawai = Warga(33.5f, 20.5f, pihak = 1, pegawai = true).also { p.tambah(it) }
        for (o in listOf(taruh(p, JenisUnit.DATU, 33, 21, 1), taruh(p, JenisUnit.DUKUN, 33, 18, 1), taruh(p, JenisUnit.LANCARAN, 30, 54, 1), pegawai)) assertTrue(!p.sihir.bisa(d, o), "${o.jenis}")
        val o = taruh(p, JenisUnit.PENDEKAR, 40, 40, 1)
        assertTrue(p.sihir.bisa(d, o) && !p.kebalSihir(o))
        // Balai tabib melindungi orangnya sendiri di sekitarnya, kecuali sedang dikacaukan.
        val balai = dirikan(p, JenisBangunan.BALAI_TABIB, 40, 44)
        assertTrue(!p.sihir.bisa(d, o) && p.kebalSihir(o))
        assertEquals(0, p.suruhSerang(listOf(d), o, null))
        balai.kacau = 5f
        assertTrue(p.sihir.bisa(d, o))
        assertEquals(0, p.suruhSerang(listOf(d), null, balai))
    }

    @Test fun gigitanAnjingMenggagalkanMantra() {
        val p = arena()
        val d = taruh(p, JenisUnit.DUKUN, 30, 20)
        val o = taruh(p, JenisUnit.GAJAH, 34, 20, 1)
        o.nyawa = 5000
        val a = taruh(p, JenisUnit.ANJING, 31, 20, 1)
        a.nyawa = 5000
        a.incaran = d
        p.suruhSerang(listOf(d), o, null)
        maju(p, 3.5f)
        assertEquals(null, d.kendalian)
        assertTrue(d.nyawa < d.nyawaPenuh)
    }

    @Test fun yangDikendalikanTidakNaikKapalAtauMenara() {
        val (p, _, o) = terkendali(JenisUnit.PRAJURIT)
        val menara = dirikan(p, JenisBangunan.MENARA, 20, 20, 0)
        assertEquals(0, p.suruhIsi(listOf(o), menara))
        assertEquals(0, p.pelayaran.naik(listOf(o), taruh(p, JenisUnit.JUNG, 30, 54)))
        // Yang bersifat khusus juga tidak bisa mengisi menara.
        assertEquals(0, p.suruhIsi(listOf(taruh(p, JenisUnit.DUKUN, 20, 22)), menara))
    }

    @Test fun kerajaanRuntuhMelepaskanAtauMembubarkan() {
        // Pemilik dukunnya runtuh: orangnya kembali.
        terkendali(JenisUnit.PRAJURIT, 3).let { (p, d, o) ->
            p.gempur(p.pihak[0].candi.also { it.nyawa = 1 }, taruh(p, JenisUnit.PRAJURIT, 10, 32, 2))
            maju(p, 0.1f)
            assertTrue(d.nyawa <= 0 && o.nyawa > 0)
            assertEquals(1, o.pihak)
        }
        // Kerajaannya sendiri runtuh: ia tetap bersama dukunnya, dan bubar begitu dukunnya gugur.
        terkendali(JenisUnit.PRAJURIT, 3).let { (p, d, o) ->
            p.gempur(p.pihak[1].candi.also { it.nyawa = 1 }, taruh(p, JenisUnit.PRAJURIT, 60, 32, 2))
            maju(p, 0.1f)
            assertTrue(o.nyawa > 0 && o.pihak == 0)
            d.nyawa = 0
            maju(p, 0.1f)
            assertTrue(o.nyawa <= 0 && p.pihak.all { o !in it.unit })
        }
    }

    @Test fun yangGugurSelagiDikendalikanTercatatDiKerajaannya() {
        val (p, d, o) = terkendali(JenisUnit.PRAJURIT)
        o.nyawa = 0
        maju(p, 0.1f)
        assertEquals(listOf(0, 1), listOf(p.catatan(0).gugur, p.catatan(1).gugur))
        assertEquals(null, d.kendalian)
        // Dukunnya siap mengendalikan orang lain.
        val baru = taruh(p, JenisUnit.PENDEKAR, 34, 20, 1)
        d.nyawa = 900
        maju(p, 5f)
        assertEquals(baru, d.kendalian)
    }

    @Test fun semuaBidangDiterimaSaatDikendalikan() {
        // Warga yang sedang bekerja, pedagang, dan anjing: tidak ada yang tersangkut dengan tugas lamanya.
        for (jenis in listOf(JenisUnit.WARGA, JenisUnit.PEDAGANG, JenisUnit.ANJING, JenisUnit.PENUNGGANG_LEMBING)) {
            val p = arena()
            val o = taruh(p, jenis, 34, 20, 1)
            o.nyawa = 900
            val d = taruh(p, JenisUnit.DUKUN, 30, 20)
            d.nyawa = 900
            if (jenis.dagang) o.niaga = Niaga.ISTIRAHAT
            if (jenis == JenisUnit.WARGA) p.suruhLanjutkan(listOf(o), dirikan(p, JenisBangunan.RUMAH, 36, 23).also { it.nyawa = 10 })
            // Anjing yang sempat mendekat menggagalkan mantranya, jadi mantranya dianggap sudah selesai.
            if (jenis == JenisUnit.ANJING) p.sihir.rapal(d, o) else p.suruhSerang(listOf(d), o, null)
            maju(p, 6f)
            assertEquals(0, o.pihak, jenis.nama)
            assertTrue(o.proyek == null && o.incaran == null && o.muatan == 0)
            maju(p, 10f)
            d.nyawa = 0
            maju(p, 10f)
            assertEquals(1, o.pihak, jenis.nama)
        }
    }

    // ---------- melatih dan menyimpan ----------

    @Test fun banyaknyaDibatasi() {
        val p = arena()
        p.pihak[0].stok.fill(5000)
        repeat(6) { dirikan(p, JenisBangunan.RUMAH, 14 + 5 * it, 45, 0) }
        for ((l, tempat) in listOf(Latihan.ANJING to JenisBangunan.BARAK, Latihan.TELIK_SANDI to JenisBangunan.BARAK, Latihan.DUKUN to JenisBangunan.BALAI_TABIB, Latihan.TABIB to JenisBangunan.BALAI_TABIB)) {
            val b = dirikan(p, tempat, 14 + 6 * l.ordinal % 30, 38, 0)
            assertTrue(l in p.latihan(b))
            taruh(p, l.unit, 20, 20)
            repeat(l.batas - 1) { assertTrue(p.latih(b, l), "${l.nama}: ${p.alasanTidakBisaLatih(b, l)}") }
            assertEquals("Paling banyak ${l.batas} ${l.nama}", p.alasanTidakBisaLatih(b, l))
        }
        // Yang sedang dikendalikan dukun lawan tetap terhitung.
        val a = p.warga.first { it.jenis == JenisUnit.ANJING }
        a.asal = 0
        p.pihak[0].unit.remove(a); a.pihak = 1; p.pihak[1].unit.add(a)
        assertEquals(Latihan.ANJING.batas, p.dimiliki(p.pihak[0], Latihan.ANJING))
    }

    @Test fun simpananMemulihkanSemuanya() {
        val (p, d, o) = terkendali(JenisUnit.PRAJURIT)
        taruh(p, JenisUnit.TELIK_SANDI, 40, 23).tersorot = 1.5f
        p.sandi.bongkar(taruh(p, JenisUnit.TELIK_SANDI, 20, 40), 1)
        dirikan(p, JenisBangunan.BARAK, 50, 40).kacau = 20f
        dirikan(p, JenisBangunan.MENARA, 40, 20)
        taruh(p, JenisUnit.ANJING, 44, 30, 1)
        p.pihak[0].mengintip[1] = 12f
        p.catatan(0).curian = 77
        fun salin(p: Permainan) = arena().also { assertTrue(it.pulihkan(p.simpan())); assertEquals(p.cap(), it.cap()) }
        val b = salin(p)
        val ob = b.pihak[0].unit.first { it.id == o.id }
        assertEquals(listOf(1, d.id), listOf(ob.asal, ob.pengendali!!.id))
        assertEquals(ob, ob.pengendali!!.kendalian)
        assertEquals(77, b.catatan(0).curian)
        maju(p, 5f); maju(b, 5f)
        assertEquals(p.cap(), b.cap())
        // Tepat sesudah dukunnya gugur, sebelum orangnya kembali.
        for (q in listOf(p, b)) q.pihak[0].unit.first { it.id == d.id }.let { it.nyawa = 0; q.pihak[0].unit.remove(it) }
        val c = salin(p)
        for (q in listOf(p, b, c)) maju(q, 5f)
        assertEquals(p.cap(), b.cap())
        assertEquals(p.cap(), c.cap())
        assertEquals(1, c.pihak[1].unit.first { it.id == o.id }.pihak)
    }

    /** Adu tanpa perintah siapa pun; mengembalikan bagian nyawa yang tersisa di tiap sisi. */
    private fun adu(a: JenisUnit, na: Int, b: JenisUnit, nb: Int, jarak: Int = 10, zaman: Zaman = Zaman.KEDATUAN): Pair<Float, Float> {
        val p = arena()
        p.pihak.forEach { it.zaman = zaman }
        val kiri = List(na) { taruh(p, a, 30 - it / 5, 18 + it % 5) }
        val kanan = List(nb) { taruh(p, b, 30 + jarak + it / 5, 18 + it % 5, 1) }
        val dukun = (kiri + kanan).filter { it.jenis == JenisUnit.DUKUN }.toSet()
        var n = 0
        fun hidup(l: List<Warga>) = l.filter { it.nyawa > 0 && it.asal < 0 }
        while (hidup(kiri).isNotEmpty() && hidup(kanan).isNotEmpty() && n++ < 3000) {
            for ((s, l) in listOf(kiri to kanan, kanan to kiri)) for (w in s) if (w.nyawa > 0 && w.incaran == null && w.asal < 0 && !(w in dukun && w.kendalian != null)) {
                val o = l.filter { it.nyawa > 0 && p.bisaMelawan(w, it) }.minByOrNull { hypot(it.x - w.x, it.y - w.y) } ?: continue
                p.suruhSerang(listOf(w), o, null)
            }
            p.perbarui(0.05f)
        }
        fun sisa(l: List<Warga>) = hidup(l).sumOf { it.nyawa } / l.sumOf { it.nyawaPenuh }.toFloat()
        return sisa(kiri) to sisa(kanan)
    }

    private fun menang(a: JenisUnit, na: Int, b: JenisUnit, nb: Int, zaman: Zaman) = adu(a, na, b, nb, zaman = zaman).let { (x, y) -> if (x > 0f && y <= 0f) true else if (y > 0f && x <= 0f) false else null }

    /** Untung-rugi yang disepakati dengan pemilik proyek, lihat RANCANGAN.md tahap 27. */
    @Test fun anjingKuatHanyaTerhadapYangSeharusnya() {
        val anjing = JenisUnit.ANJING
        for (z in Zaman.values()) {
            assertEquals(true, menang(anjing, 1, JenisUnit.TELIK_SANDI, 1, z), "telik sandi")
            assertEquals(true, menang(anjing, 1, JenisUnit.DUKUN, 1, z), "dukun yang didekatinya")
            // Seorang warga masih diganggunya, tetapi berdua mereka menang.
            assertEquals(false, menang(anjing, 1, JenisUnit.WARGA, 2, z), "dua warga")
            for (j in listOf(JenisUnit.PRAJURIT, JenisUnit.PEMANAH, JenisUnit.PENDEKAR, JenisUnit.GAJAH)) assertEquals(false, menang(anjing, 1, j, 1, z), j.nama)
            // Semua anjing sebuah kerajaan pun tidak mengalahkan seekor gajah.
            assertEquals(false, menang(anjing, Latihan.ANJING.batas, JenisUnit.GAJAH, 1, z))
            // Pemanah menumbangkannya sebelum sempat digigit.
            assertTrue(adu(anjing, 1, JenisUnit.PEMANAH, 1, zaman = z).second > 0.85f)
        }
    }

    @Test fun dukunKalahBilaDikerumuni() {
        val z = Zaman.KEMAHARAJAAN
        for (j in listOf(JenisUnit.PRAJURIT, JenisUnit.PEMANAH, JenisUnit.PENDEKAR, JenisUnit.GAJAH)) {
            assertEquals(true, menang(JenisUnit.DUKUN, 1, j, 1, z), "satu ${j.nama}")
            assertEquals(false, menang(JenisUnit.DUKUN, 1, j, 2, z), "dua ${j.nama}")
        }
        // Kalah jangkauan: pemanah dan menara melukainya dari tempat yang belum bisa dijangkau mantranya.
        assertTrue(JenisUnit.DUKUN.jangkau < JenisUnit.PEMANAH.jangkau && JenisUnit.DUKUN.jangkau < Pertahanan.JANGKAU_MENARA)
    }

    // ---------- tabib ----------

    @Test fun tabibMelindungiDariMantra() {
        val p = arena()
        val d = taruh(p, JenisUnit.DUKUN, 30, 20, 1)
        // Warga, supaya ia tidak mengejar dukunnya keluar dari lingkaran tabib.
        val o = taruh(p, JenisUnit.WARGA, 34, 20)
        val tabib = taruh(p, JenisUnit.TABIB, 37, 20)
        assertTrue(p.kebalSihir(o) && !p.sihir.bisa(d, o))
        assertTrue(!p.sihir.bisa(d, tabib), "tabib sendiri kebal")
        assertEquals(0, p.suruhSerang(listOf(d), o, null))
        // Di luar lingkarannya, atau di dekat tabib lawan, tidak ada yang melindunginya.
        tabib.x = 39.5f
        maju(p, 0.05f)
        taruh(p, JenisUnit.TABIB, 36, 20, 1)
        assertTrue(!p.kebalSihir(o) && p.sihir.bisa(d, o))
        // Mantra yang sedang dibaca batal begitu tabibnya datang.
        o.nyawa = 900
        assertEquals(1, p.suruhSerang(listOf(d), o, null))
        maju(p, 2f)
        assertEquals(o, d.incaran)
        tabib.x = 36.5f
        assertTrue(maju(p, 5f).none { it.bunyi == Bunyi.SIHIR })
        assertEquals(0, o.pihak)
    }

    /** Dukun kerajaan 1 mengendalikan [jenis] milik kerajaan 0 yang jauh dari kotanya. */
    private fun disihirLawan(p: Permainan, jenis: JenisUnit): Pair<Warga, Warga> {
        val d = taruh(p, JenisUnit.DUKUN, 30, 20, 1)
        val o = taruh(p, jenis, 33, 20)
        o.nyawa = 900
        assertEquals(1, p.suruhSerang(listOf(d), o, null))
        repeat(200) { if (o.pihak == 0) maju(p, 0.05f) }
        assertEquals(listOf(1, 0), listOf(o.pihak, o.asal))
        return d to o
    }

    @Test fun tabibMembebaskanYangDikendalikan() {
        val p = arena()
        val (d, o) = disihirLawan(p, JenisUnit.GAJAH)
        val tabib = taruh(p, JenisUnit.TABIB, 33, 32)
        // Tabib tidak menyerang siapa pun, tetapi mendatangi orangnya sendiri.
        assertEquals(0, p.suruhSerang(listOf(tabib), d, null))
        assertEquals(0, p.suruhSerang(listOf(tabib), null, p.pihak[1].candi))
        // Pasukan yang ikut terpilih tidak disuruh melukai orangnya sendiri.
        val kawan = taruh(p, JenisUnit.PRAJURIT, 33, 34)
        p.pilihYang { it === tabib || it === kawan }
        assertEquals(1, Penyuruh(p).serang(o))
        assertTrue(tabib.memeriksa === o && kawan.incaran == null)
        kawan.nyawa = 0
        var lama = 0f
        var merawat = false
        while (o.pihak == 1 && lama < 40f) { maju(p, 0.05f); lama += 0.05f; merawat = merawat || tabib.merawat; if (p.hampirBebas(o) > 0f && p.hampirBebas(o) < 0.1f) lama = 0f }
        assertTrue(merawat)
        assertTrue(lama in Pengobatan.LAMA_BEBAS * 0.8f..Pengobatan.LAMA_BEBAS + 0.5f, "bebas sesudah $lama")
        assertEquals(listOf(0, -1), listOf(o.pihak, o.asal))
        maju(p, 0.1f)
        assertTrue(d.kendalian == null && tabib.memeriksa == null && p.hampirBebas(o) == 0f)
        assertEquals(tabib.nyawaPenuh, tabib.nyawa, "yang sedang dibebaskan tidak menyerang tabibnya")
        // Selama tabibnya di sana ia tidak bisa disihir lagi.
        maju(p, 6f)
        assertEquals(0, o.pihak)
    }

    @Test fun yangSedangDibebaskanTidakSalingMenyerang() {
        val p = arena()
        val (d, o) = disihirLawan(p, JenisUnit.PRAJURIT)
        val kawan = List(3) { taruh(p, JenisUnit.PRAJURIT, 36, 19 + it) }
        val nyawa = o.nyawa
        // Tanpa tabib mereka saling memukul.
        assertTrue(p.bisaMelawan(kawan[0], o) && p.bisaMelawan(o, kawan[0]))
        taruh(p, JenisUnit.TABIB, 35, 22)
        maju(p, 0.2f)
        val sebelum = kawan.map { it.nyawa }
        assertTrue(!p.bisaMelawan(kawan[0], o) && !p.bisaMelawan(o, kawan[0]) && p.bisaMelawan(kawan[0], d))
        val k = maju(p, Pengobatan.LAMA_BEBAS + 0.3f)
        // Dilepas tabib, atau karena dukunnya sudah dikejar kawan-kawannya.
        assertTrue(k.any { it.bunyi == Bunyi.SIHIR_LEPAS })
        assertTrue(o.pihak == 0 && o.nyawa >= nyawa - 60 && kawan.map { it.nyawa } == sebelum)
    }

    @Test fun kabarMenyebutTabib() {
        for (olehTabib in listOf(true, false)) {
            val p = arena()
            val (d, o) = disihirLawan(p, JenisUnit.GAJAH)
            if (olehTabib) taruh(p, JenisUnit.TABIB, 34, 22) else d.nyawa = 0
            val k = maju(p, Pengobatan.LAMA_BEBAS + 1f).single { it.bunyi == Bunyi.SIHIR_LEPAS }
            assertEquals(listOf(0, 1, if (olehTabib) 1 else 0), listOf(k.pihak, k.oleh, k.jumlah))
            assertEquals(o.jenis, k.satuan)
        }
    }

    @Test fun tabibMemulihkanPerlahanSelamaIaBerhenti() {
        fun pulih(siapkan: (Permainan) -> Unit): Int {
            val p = arena()
            siapkan(p)
            val o = taruh(p, JenisUnit.PRAJURIT, 34, 20)
            o.nyawa = 10
            maju(p, 25f)
            return o.nyawa - 10
        }
        assertEquals(0, pulih {})
        val rawat = pulih { taruh(it, JenisUnit.TABIB, 36, 20) }
        assertTrue(rawat in 20..35, "$rawat")
        assertEquals(rawat, pulih { p -> repeat(2) { taruh(p, JenisUnit.TABIB, 36, 20 + it) } }, "dua tabib tidak menumpuk")
        assertTrue(pulih { dirikan(it, JenisBangunan.BALAI_TABIB, 36, 20, 0) } > rawat * 2)
        assertEquals(0, pulih { taruh(it, JenisUnit.TABIB, 36, 20, 1) }, "tabib lawan")
        // Sambil berjalan ia tidak merawat siapa pun.
        val p = arena()
        val o = taruh(p, JenisUnit.PRAJURIT, 34, 20)
        val tabib = taruh(p, JenisUnit.TABIB, 34, 22)
        o.nyawa = 10
        maju(p, 7f)
        assertTrue(tabib.merawat && o.pulih)
        p.berangkatkan(listOf(tabib), 36, 23)
        maju(p, 0.1f)
        assertTrue(tabib.berjalan && !tabib.merawat && !o.pulih)
    }

    @Test fun tabibMengiringiDariBelakang() {
        val p = arena()
        val regu = List(3) { taruh(p, JenisUnit.PRAJURIT, 40, 29 + it) } + taruh(p, JenisUnit.TABIB, 38, 30)
        regu.forEach { it.terpilih = true }
        p.pihak[1].candi.nyawa = 9000
        assertEquals(3, Penyuruh(p).serang(p.pihak[1].candi))
        maju(p, 30f)
        val c = p.pihak[1].candi
        val jarak = regu.map { hypot(it.x - c.x - 0.5f, it.y - c.y - 0.5f) }
        assertTrue(jarak.last() in 3f..6.5f && jarak.take(3).all { it < jarak.last() }, "$jarak")
        // Berlaku juga saat menyerang orang.
        val o = taruh(p, JenisUnit.WARGA, 58, 36, 1).also { it.nyawa = 9000 }
        maju(p, 0.6f)
        assertEquals(3, Penyuruh(p).serang(o))
        maju(p, 14f)
        assertTrue(hypot(regu[3].x - o.x, regu[3].y - o.y) in 2.5f..7f, "${regu[3].x}, ${regu[3].y} lawan ${o.x}, ${o.y}")
    }

    @Test fun pembebasanIkutTersimpan() {
        val p = arena()
        val (_, o) = disihirLawan(p, JenisUnit.GAJAH)
        val tabib = taruh(p, JenisUnit.TABIB, 33, 26)
        assertEquals(1, p.suruhSerang(listOf(tabib), o, null))
        repeat(400) { if (o.bebas < 2f) maju(p, 0.05f) }
        val b = arena().also { assertTrue(it.pulihkan(p.simpan())) }
        assertEquals(p.cap(), b.cap())
        val ob = b.pihak[1].unit.first { it.id == o.id }
        assertEquals(o.bebas, ob.bebas)
        maju(p, 4f); maju(b, 4f)
        assertEquals(listOf(0, 0), listOf(o.pihak, ob.pihak))
        assertEquals(p.cap(), b.cap())
    }

    // ---------- komputer ----------

    /** Kota komputer yang sudah jadi, dengan pasukan dan persediaan; pemainnya punya lumbung yang sudah pernah dilihat. */
    private fun kotaKomputer(tingkat: Kesulitan): Permainan {
        val p = arena(kendali = Kendali.KOMPUTER, tingkat = tingkat)
        p.waktu = 1300f
        val s = p.pihak[1]
        s.stok.fill(3000)
        p.pihak[0].stok.fill(1000)
        for ((j, x, y) in listOf(Triple(JenisBangunan.BARAK, 56, 22), Triple(JenisBangunan.BALAI_TABIB, 62, 40), Triple(JenisBangunan.ISTANA, 56, 38))) dirikan(p, j, x, y)
        repeat(6) { dirikan(p, JenisBangunan.RUMAH, 52 - 5 * (it / 3), 12 + 5 * (it % 3)) }
        repeat(8) { taruh(p, JenisUnit.PRAJURIT, 58 + it % 4, 34 + it / 4, 1) }
        dirikan(p, JenisBangunan.LUMBUNG, 20, 30, 0).dikenal = 3
        return p
    }

    @Test fun komputerMemakaiKetiganya() {
        val p = kotaKomputer(Kesulitan.SULIT)
        // Pasukannya tidak menyerbu dulu, supaya yang diuji hanya satuan khususnya.
        val k = p.pihak[1].komputer!!
        k.besarGelombang = 99
        val kejadian = maju(p, 110f)
        fun banyak(j: JenisUnit) = p.pihak[1].unit.count { it.jenis == j }
        assertEquals(listOf(Kesulitan.SULIT.anjing, Kesulitan.SULIT.dukun), listOf(banyak(JenisUnit.ANJING), banyak(JenisUnit.DUKUN)))
        for (a in p.pihak[1].unit) if (a.jenis == JenisUnit.ANJING) assertTrue(p.pihak[1].gedung.any { hypot(it.x - a.x, it.y - a.y) < 6f }, "anjing di ${a.x}, ${a.y}")
        val curi = kejadian.first { it.bunyi == Bunyi.SUSUP }
        assertEquals(listOf(0, 1), listOf(curi.pihak, curi.oleh))
        assertEquals(JenisBangunan.LUMBUNG, curi.gedung)
        assertTrue(k.juruSandi.berikut > p.waktu)
    }

    @Test fun komputerMudahTidakMemakainya() {
        val p = kotaKomputer(Kesulitan.MUDAH)
        assertTrue(maju(p, 60f).none { it.bunyi == Bunyi.SUSUP })
        assertTrue(p.pihak[1].unit.none { it.jenis.khusus } && p.pihak[1].gedung.none { b -> b.daftarLatih.any { it.unit.khusus } })
    }

    @Test fun komputerCermatCurigaDanMemburuDukun() {
        for (tingkat in listOf(Kesulitan.SEDANG, Kesulitan.SULIT)) {
            val p = kotaKomputer(tingkat)
            p.pihak[1].komputer!!.besarGelombang = 99
            p.pihak[1].stok.fill(0)
            val w = taruh(p, JenisUnit.TELIK_SANDI, 60, 37)
            val k = maju(p, tingkat.curiga + 3f)
            assertEquals(tingkat.curiga > 0f, k.any { it.bunyi == Bunyi.TELIK_TERBONGKAR }, tingkat.nama)
            assertEquals(tingkat.curiga > 0f, w.nyawa < w.nyawaPenuh, tingkat.nama)
        }
        val p = kotaKomputer(Kesulitan.SANGAT_SULIT)
        p.pihak[1].stok.fill(0)
        val d = taruh(p, JenisUnit.DUKUN, 50, 34).also { it.nyawa = 900 }
        val tameng = taruh(p, JenisUnit.PRAJURIT, 53, 34).also { it.nyawa = 900 }
        maju(p, 3f)
        assertTrue(p.pihak[1].unit.count { it.incaran === d } >= 3, "tamengnya: ${p.pihak[1].unit.count { it.incaran === tameng }}")
    }

    @Test fun dukunKomputerMengiringiGelombangnya() {
        val p = kotaKomputer(Kesulitan.SULIT)
        val d = taruh(p, JenisUnit.DUKUN, 60, 38, 1)
        val gajah = taruh(p, JenisUnit.GAJAH, 22, 34)
        gajah.nyawa = 3000
        for (w in p.pihak[1].unit) if (w.berbaris) w.menyerbu = true
        val k = maju(p, 60f)
        assertTrue(k.any { it.bunyi == Bunyi.SIHIR && it.oleh == 1 && it.satuan == JenisUnit.GAJAH }, "dukunnya di ${d.x}, ${d.y}")
    }

    @Test fun komputerMelatihTabibSesudahMengenalDukun() {
        val p = kotaKomputer(Kesulitan.SULIT)
        val k = p.pihak[1].komputer!!
        k.besarGelombang = 99
        maju(p, 60f)
        assertTrue(!k.juruSandi.waspada && p.pihak[1].unit.none { it.jenis == JenisUnit.TABIB }, "belum ada dukun lawan yang tampak")
        taruh(p, JenisUnit.DUKUN, 50, 34).also { it.nyawa = 2000 }
        maju(p, 45f)
        assertTrue(k.juruSandi.waspada)
        assertEquals(Kesulitan.SULIT.tabib, p.pihak[1].unit.count { it.jenis == JenisUnit.TABIB })
    }

    @Test fun tabibKomputerMembebaskanOrangnya() {
        val p = arena(kendali = Kendali.KOMPUTER, tingkat = Kesulitan.SULIT)
        val d = taruh(p, JenisUnit.DUKUN, 40, 20).also { it.nyawa = 2000 }
        val o = taruh(p, JenisUnit.GAJAH, 43, 20, 1)
        assertEquals(1, p.suruhSerang(listOf(d), o, null))
        repeat(200) { if (o.pihak == 1) maju(p, 0.05f) }
        assertEquals(0, o.pihak)
        val tabib = taruh(p, JenisUnit.TABIB, 52, 20, 1)
        val k = maju(p, 25f)
        assertEquals(listOf(1), k.filter { it.bunyi == Bunyi.SIHIR_LEPAS }.map { it.jumlah }, "tabibnya di ${tabib.x}, ${tabib.y}")
        assertEquals(1, o.pihak)
    }

    @Test fun tabibKomputerMengiringiGelombangnya() {
        val p = kotaKomputer(Kesulitan.SULIT)
        val tabib = taruh(p, JenisUnit.TABIB, 60, 38, 1)
        for (w in p.pihak[1].unit) if (w.berbaris) w.menyerbu = true
        maju(p, 25f)
        val depan = p.pihak[1].unit.filter { it.berbaris && it.menyerbu && it.nyawa > 0 }
        assertTrue(depan.isNotEmpty() && depan.minOf { hypot(it.x - tabib.x, it.y - tabib.y) } < 7f && tabib.x < 50f, "tabibnya di ${tabib.x}, ${tabib.y}")
    }

    companion object {
        private const val LEBAR = 70
        private const val TINGGI = 60
        private const val LAUT = 52
    }
}
