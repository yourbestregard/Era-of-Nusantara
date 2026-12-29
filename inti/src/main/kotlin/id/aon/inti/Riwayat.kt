package id.aon.inti

/** Yang dikerjakan satu kerajaan sepanjang permainan, untuk layar akhir. */
class Catatan {
    /** Hasil warga, pegawai, kampung, pedagang, dan cukai; jual beli dan biaya yang kembali tidak dihitung. */
    val terkumpul = IntArray(Sumber.values().size)
    /** Bagian emas yang datang dari pedagang dan cukai. */
    var niaga = 0
        internal set
    /** Orang dan kapal kerajaan lain yang dikalahkan, bangunannya yang dirobohkan, dan orang sendiri yang gugur. */
    var mengalahkan = 0
        internal set
    var merobohkan = 0
        internal set
    var gugur = 0
        internal set
    var dilatih = 0
        internal set
    /** Bangunan yang selesai didirikan, selain pagar. */
    var membangun = 0
        internal set
    /** Berapa kali sebuah kampung berpihak kepadanya. */
    var kampung = 0
        internal set
    var harimau = 0
        internal set
    /** Serangan yang datang dari gelap. */
    var sergapan = 0
        internal set
    /** Emas yang dibawa pulang telik sandinya. */
    var curian = 0
        internal set
    /** Kapan kerajaannya runtuh, dalam detik; kurang dari nol = masih berdiri. */
    var runtuh = -1f
        internal set
    /** [Permainan.kekuatan] tiap [Permainan.selangRiwayat] detik, dimulai dari detik 0. */
    val kekuatan: List<Int> get() = titik
    internal val titik = ArrayList<Int>()

    val jumlahTerkumpul get() = terkumpul.sum()

    internal fun catatKemenangan(korban: Warga) {
        when {
            korban.jenis == JenisUnit.HARIMAU -> harimau++
            !korban.jenis.liar -> mengalahkan++
        }
    }

    internal fun tulis(k: Penulis) {
        for (n in terkumpul) k.bulat(n)
        for (n in intArrayOf(niaga, mengalahkan, merobohkan, gugur, dilatih, membangun, kampung, harimau, sergapan, curian)) k.bulat(n)
        k.pecahan(runtuh)
        k.daftar(titik)
    }

    internal fun baca(k: Pembaca, bersandi: Boolean) {
        for (i in terkumpul.indices) terkumpul[i] = k.bulat()
        niaga = k.bulat(); mengalahkan = k.bulat(); merobohkan = k.bulat(); gugur = k.bulat(); dilatih = k.bulat()
        membangun = k.bulat(); kampung = k.bulat(); harimau = k.bulat(); sergapan = k.bulat()
        if (bersandi) curian = k.bulat()
        runtuh = k.pecahan()
        titik.clear()
        titik.addAll(k.daftar())
    }
}

/** [n] masuk persediaan sebagai hasil kerja; [niaga] = dari pedagang atau cukai. */
internal fun Pihak.terima(jenis: Sumber, n: Int, niaga: Boolean = false) {
    stok[jenis.ordinal] += n
    catatan.terkumpul[jenis.ordinal] += n
    if (niaga) catatan.niaga += n
}

/** Mencatat kekuatan semua kerajaan dari waktu ke waktu. */
internal class Riwayat(private val p: Permainan) {
    /** Detik antara dua titik; menjadi dua kali lipat begitu titiknya penuh, supaya permainan panjang tetap ringkas. */
    var selang = SELANG_AWAL
    var jeda = 0f

    fun majukan(detik: Float) {
        jeda -= detik
        if (jeda > 0f) return
        jeda += selang
        for (s in p.pihak) s.catatan.titik.add(p.kekuatan(s.nomor))
        if (p.pihak[0].catatan.titik.size <= TITIK_MAKS) return
        for (s in p.pihak) {
            val lama = s.catatan.titik.toList()
            s.catatan.titik.clear()
            lama.filterIndexedTo(s.catatan.titik) { i, _ -> i % 2 == 0 }
        }
        // Titik terakhirnya yang ke-TITIK_MAKS, jadi selalu ikut tersisa.
        jeda += selang
        selang *= 2f
    }

    companion object {
        const val SELANG_AWAL = 10f
        /** Genap, supaya titik terakhir tidak hilang saat dirapatkan. */
        const val TITIK_MAKS = 120
    }
}

/** Sebutan bagi pemain di layar akhir, dan sebabnya. */
class Gelar internal constructor(val nama: String, val sebab: String) {
    companion object {
        /** Yang paling menonjol selalu lebih dihargai daripada yang sekadar banyak. */
        private const val TERBAIK = 1.5f

        fun dari(p: Permainan, nomor: Int): Gelar {
            val s = p.pihak[nomor]
            // Yang menang bersamanya bukan lawan yang diungguli.
            val menang = p.menang(nomor)
            val lawan = p.pihak.size - 1 - if (menang) p.pihak.count { it !== s && p.menang(it.nomor) } else 0
            if (menang && lawan >= DaftarKerajaan.semua.size - 1) return Gelar(dwi("Cakrawartin", "Chakravartin"), dwi("menguasai seluruh Nusantara", "ruled the whole of Nusantara"))
            if (menang && lawan >= 4) return Gelar(dwi("Pemersatu Nusantara", "Unifier of Nusantara"), dwi("mengungguli $lawan kerajaan", "outlasted $lawan kingdoms"))
            fun nilai(patokan: Int, isi: (Catatan) -> Int): Float {
                val n = isi(s.catatan)
                val terbaik = lawan > 0 && p.pihak.all { it === s || isi(it.catatan) < n }
                return n.toFloat() / patokan * if (terbaik) TERBAIK else 1f
            }
            val c = s.catatan
            val calon = listOf(
                nilai(30) { it.mengalahkan } to Gelar(dwi("Senapati Agung", "Great Senapati"), dwi("mengalahkan ${c.mengalahkan} lawan", "defeated ${c.mengalahkan} enemies")),
                nilai(12) { it.merobohkan } to Gelar(dwi("Penakluk Kota", "Conqueror of Cities"), dwi("merobohkan ${c.merobohkan} bangunan lawan", "destroyed ${c.merobohkan} enemy buildings")),
                nilai(600) { it.niaga } to Gelar(dwi("Saudagar Agung", "Great Merchant"), dwi("membawa pulang ${c.niaga} emas dari perdagangan dan cukai", "brought home ${c.niaga} gold from trade and tolls")),
                nilai(5) { it.kampung } to Gelar(dwi("Pengayom Kampung", "Protector of Villages"), dwi("${c.kampung} kali dipercaya kampung merdeka", "trusted by free villages ${c.kampung} times")),
                nilai(30) { it.membangun } to Gelar(dwi("Pembangun Negeri", "Builder of the Realm"), dwi("mendirikan ${c.membangun} bangunan", "raised ${c.membangun} buildings")),
                nilai(6000) { it.terkumpul[Sumber.MAKANAN.ordinal] } to Gelar(dwi("Pengisi Lumbung", "Filler of Granaries"), dwi("mengumpulkan ${c.terkumpul[Sumber.MAKANAN.ordinal]} makanan", "gathered ${c.terkumpul[Sumber.MAKANAN.ordinal]} food")),
                nilai(4) { it.harimau } to Gelar(dwi("Penakluk Harimau", "Tiger Tamer"), dwi("mengalahkan ${c.harimau} harimau", "defeated ${c.harimau} tigers")),
                nilai(400) { it.curian } to Gelar(dwi("Mata-mata Ulung", "Master Spy"), dwi("mencuri ${c.curian} emas dari lumbung lawan", "stole ${c.curian} gold from enemy storehouses")),
                nilai(20) { it.sergapan } to Gelar(dwi("Bayangan Malam", "Shadow of the Night"), dwi("${c.sergapan} kali menyergap dari kegelapan", "ambushed from the dark ${c.sergapan} times")),
            )
            val (n, gelar) = calon.maxByOrNull { it.first }!!
            if (n >= 1f) return gelar
            return Gelar(
                when (s.zaman) {
                    Zaman.WANUA -> dwi("Tetua Wanua", "Wanua Elder")
                    Zaman.KEDATUAN -> dwi("Datu Muda", "Young Datu")
                    Zaman.KEMAHARAJAAN -> dwi("Maharaja", "Maharaja")
                },
                dwi("memimpin sampai Zaman ${s.zaman.nama}", "ruled until the ${s.zaman.nama} Age"),
            )
        }
    }
}
