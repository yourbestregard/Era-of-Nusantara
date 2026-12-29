package id.aon.inti

import kotlin.math.abs

/** Bentuk tanah yang bisa dibuatkan game, terinspirasi gaya peta acak Age of Empires II. */
enum class GayaPeta(nama: Dwi, arti: Dwi) {
    PADANG("Padang terbuka" en "Open plains", "Tanah lapang dengan hutan yang berpencar. Lawan bisa datang dari mana saja." en "Open ground with scattered woods. Enemies can come from anywhere."),
    RIMBA("Rimba rapat" en "Dense jungle", "Hutan menutup hampir semuanya. Pasukan cepat hanya di jalan sempit di sela-selanya; menerobos hutan bisa, tetapi lebih pelan." en "Forest covers almost everything. Troops are fast only on the narrow paths between; pushing through the trees works, but slower."),
    BENTENG("Lembah berbenteng" en "Walled valleys", "Tiap kota dikelilingi dinding gunung dengan beberapa celah sempit yang mudah dijaga." en "Every city is ringed by mountain walls with a few narrow gaps that are easy to guard."),
    REBUTAN("Rebutan emas" en "Gold rush", "Hampir semua emas ada di bukit tengah peta." en "Nearly all the gold lies in the hills at the center of the map."),
    TEMBOK("Tembok gunung" en "Mountain wall", "Barisan gunung memisahkan semua kerajaan, dengan beberapa celah di antaranya." en "A mountain range separates all kingdoms, with a few gaps in between."),
    SUNGAI("Silang sungai" en "River crossing", "Sungai lebar memisahkan semua kerajaan dan bertemu di tengah." en "Wide rivers separate all kingdoms and meet in the middle."),
    RAWA("Rawa dangkal" en "Shallow marsh", "Kubangan dangkal di mana-mana. Pasukan bisa menyeberanginya, tetapi jauh lebih pelan daripada memutar." en "Shallow pools everywhere. Troops can wade through, but far slower than going around."),
    TELUK("Laut tengah" en "Inner sea", "Satu laut di tengah, semua kota di pesisirnya. Armada dan pasukan darat sama pentingnya." en "One sea in the middle with every city on its shore. Fleets and land armies matter equally."),
    PULAU("Gugus pulau" en "Archipelago", "Tiap kerajaan di pulaunya sendiri. Semua serangan lewat laut." en "Every kingdom has its own island. All attacks go by sea.");

    val nama by nama
    val arti by arti
}

/** Membuat [Rancangan] yang langsung memenuhi [StandarPeta]; benih yang sama selalu menghasilkan peta yang sama. */
class PembangkitPeta private constructor(private val gaya: GayaPeta, private val sisi: Int, private val banyak: Int, private val benih: Int) {
    private val r = Rancangan(sisi, sisi, if (gaya == GayaPeta.PULAU) Ubin.LAUT else Ubin.TANAH)
    private val acak = Acak(benih)
    private val tengah = sisi / 2f
    private val kota = letakkanTitik()
    /** Pusat danau atau pulau kecil, dan jari-jarinya. */
    private val bulatan = ArrayList<FloatArray>()
    /** Jalan di antara kota-kota, untuk gaya yang tertutup. */
    private val lorong = kota.indices.flatMap { i ->
        val a = kota[i]
        val b = kota[(i + 1) % kota.size]
        listOf(floatArrayOf(a.x + 0f, a.y + 0f, b.x + 0f, b.y + 0f), floatArrayOf(a.x + 0f, a.y + 0f, tengah, tengah))
    }

    /** Berjarak sama di keliling persegi di dalam peta. */
    private fun letakkanTitik(): List<Titik> {
        val tepi = tepi(gaya, sisi)
        val rusuk = sisi - 2 * tepi
        val keliling = rusuk * 4
        val mulai = acak.nextInt(keliling)
        return List(banyak) { i ->
            val s = (mulai + keliling * i / banyak) % keliling
            val d = s % rusuk
            val (x, y) = when (s / rusuk) { 0 -> d to 0; 1 -> rusuk to d; 2 -> rusuk - d to rusuk; else -> 0 to rusuk - d }
            Titik((tepi + x).coerceIn(tepi, sisi - tepi - 1), (tepi + y).coerceIn(tepi, sisi - tepi - 1))
        }
    }

    /** Derau 0..1 yang berubah halus tiap [kotak] petak. */
    private fun derau(x: Int, y: Int, kotak: Int, geser: Int): Float {
        val a = x / kotak
        val b = y / kotak
        fun n(i: Int, j: Int) = Peta.acak(i + geser + benih * 7, j + geser * 3 - benih * 5) % 1000 / 999f
        val u = (x % kotak + 0.5f) / kotak
        val v = (y % kotak + 0.5f) / kotak
        val tu = u * u * (3 - 2 * u)
        val tv = v * v * (3 - 2 * v)
        return (n(a, b) * (1 - tu) + n(a + 1, b) * tu) * (1 - tv) + (n(a, b + 1) * (1 - tu) + n(a + 1, b + 1) * tu) * tv
    }

    private fun jauh(ax: Float, ay: Float, bx: Float, by: Float) = hypot(ax - bx, ay - by)

    private fun ubin(x: Int, y: Int): Ubin {
        val px = x + 0.5f
        val py = y + 0.5f
        // Jarak ke kota terdekat dan kota kedua: di perbatasannya keduanya sama.
        var satu = Float.MAX_VALUE
        var dua = Float.MAX_VALUE
        for (k in kota) {
            val d = jauh(px, py, k.x + 0f, k.y + 0f)
            if (d < satu) { dua = satu; satu = d } else if (d < dua) dua = d
        }
        val pusat = jauh(px, py, tengah, tengah)
        val kelok = derau(x, y, 11, 40)
        val batas = dua - satu + (kelok - 0.5f) * 9f
        val rimbun = derau(x, y, 9, 5) * 0.7f + derau(x, y, 4, 71) * 0.3f
        val bukit = derau(x, y, 8, 23)
        val lebat = Peta.acak(x + benih, y) % 100
        fun hutan(ambang: Float) = rimbun < ambang - maxOf(0f, 15f - satu) * 0.045f && lebat < 88
        fun lorong(lebar: Float) = lorong.any { TataKota.jarak(it, px + (kelok - 0.5f) * 10f, py + (derau(x, y, 11, 77) - 0.5f) * 10f) < lebar }
        return when (gaya) {
            GayaPeta.PADANG -> if (bukit > 0.86f && satu > 17f) Ubin.GUNUNG else if (hutan(0.36f)) Ubin.HUTAN else Ubin.TANAH
            GayaPeta.RIMBA -> when {
                satu < 13f + kelok * 5f || pusat < 8f + kelok * 4f || lorong(2.8f) -> Ubin.TANAH
                bukit > 0.88f && satu > 20f -> Ubin.GUNUNG
                else -> if (lebat < 97) Ubin.HUTAN else Ubin.TANAH
            }
            GayaPeta.BENTENG -> when {
                satu >= 20f && satu < 22.6f && !celah(px, py) -> Ubin.GUNUNG
                satu < 24f -> if (satu < 19f && hutan(0.44f)) Ubin.HUTAN else Ubin.TANAH
                hutan(0.44f) -> Ubin.HUTAN
                else -> Ubin.TANAH
            }
            GayaPeta.REBUTAN -> when {
                pusat < 5.5f + kelok * 4f -> Ubin.GUNUNG
                pusat < 15f && lebat < 24 -> Ubin.EMAS
                pusat < 17f -> Ubin.TANAH
                hutan(0.42f) -> Ubin.HUTAN
                else -> Ubin.TANAH
            }
            GayaPeta.TEMBOK -> when {
                batas < 5f && satu > 15f -> if (pusat < 4f || derau(x, y, 13, 61) > 0.8f) Ubin.TANAH else Ubin.GUNUNG
                batas < 9f -> Ubin.TANAH
                hutan(0.4f) -> Ubin.HUTAN
                else -> Ubin.TANAH
            }
            GayaPeta.SUNGAI -> when {
                batas < 3.4f && satu > 14f || pusat < 5f -> Ubin.SUNGAI
                batas < 7f || pusat < 8f -> Ubin.TANAH
                bukit > 0.87f && satu > 17f -> Ubin.GUNUNG
                hutan(0.42f) -> Ubin.HUTAN
                else -> Ubin.TANAH
            }
            GayaPeta.RAWA -> when {
                bulatan.any { jauh(px, py, it[0], it[1]) < it[2] * (0.7f + kelok * 0.6f) } -> Ubin.SUNGAI
                bukit > 0.87f && satu > 17f -> Ubin.GUNUNG
                hutan(0.42f) -> Ubin.HUTAN
                else -> Ubin.TANAH
            }
            GayaPeta.TELUK -> when {
                pusat < sisi * 0.23f + (kelok - 0.5f) * 14f && satu > 13f -> Ubin.LAUT
                bukit > 0.86f && satu > 17f -> Ubin.GUNUNG
                hutan(0.44f) -> Ubin.HUTAN
                else -> Ubin.TANAH
            }
            GayaPeta.PULAU -> when {
                x < 2 || y < 2 || x >= sisi - 2 || y >= sisi - 2 -> Ubin.LAUT
                satu < 18f + kelok * 6f || bulatan.any { jauh(px, py, it[0], it[1]) < it[2] * (0.8f + kelok * 0.4f) } ->
                    if (bukit > 0.88f && satu > 13f) Ubin.GUNUNG else if (hutan(0.46f)) Ubin.HUTAN else Ubin.TANAH
                else -> Ubin.LAUT
            }
        }
    }

    /** Celah di dinding gunung: ke tengah peta dan ke kota berikutnya. */
    private fun celah(x: Float, y: Float) = lorong.any { TataKota.jarak(it, x, y) < 2.6f }

    /** Tempat acak yang sejauh [dariKota] dari semua kota dan [renggang] dari sesamanya. */
    private fun sebar(maks: Int, dariKota: Float, renggang: Float, tepi: Int, sah: (Int, Int) -> Boolean = { _, _ -> true }): List<Pair<Int, Int>> {
        val hasil = ArrayList<Pair<Int, Int>>()
        repeat(maks * 60) {
            if (hasil.size >= maks) return hasil
            val x = acak.nextInt(tepi, sisi - tepi)
            val y = acak.nextInt(tepi, sisi - tepi)
            if (kota.any { jauh(it.x + 0f, it.y + 0f, x + 0f, y + 0f) < dariKota } || hasil.any { jauh(it.first + 0f, it.second + 0f, x + 0f, y + 0f) < renggang } || !sah(x, y)) return@repeat
            hasil.add(x to y)
        }
        return hasil
    }

    private fun buat(): Rancangan {
        when (gaya) {
            GayaPeta.RAWA -> for ((x, y) in sebar(sisi * sisi / 700, 20f, 17f, 6)) bulatan.add(floatArrayOf(x + 0.5f, y + 0.5f, 5f + acak.nextFloat() * 5f))
            GayaPeta.PULAU -> for ((x, y) in sebar(maxOf(3, sisi / 22), 34f, 21f, 12)) bulatan.add(floatArrayOf(x + 0.5f, y + 0.5f, 7f + acak.nextFloat() * 3.5f))
            else -> Unit
        }
        for (y in 0 until sisi) for (x in 0 until sisi) r.tulis(x, y, ubin(x, y))
        r.rapikanPantai()
        kota.forEach { r.taruhTitik(it.x, it.y) }
        val kering = { x: Int, y: Int -> (-5..5).all { dy -> (-5..5).all { dx -> r.ubin(x + dx, y + dy)?.air == false } } }
        val desa = if (gaya == GayaPeta.PULAU) bulatan.map { it[0].toInt() to it[1].toInt() }.filter { (x, y) -> kering(x, y) }
        else sebar(maxOf(2, sisi / 36), StandarPeta.JAUH_KOTA + 1f, sisi * 0.22f, 10, kering)
        for ((x, y) in desa.take(maxOf(2, sisi / 36))) r.taruhKampung(x, y)
        // Tambang di luar kota, untuk diperebutkan.
        val lapang = { x: Int, y: Int -> (-2..2).all { dy -> (-2..2).all { dx -> r.ubin(x + dx, y + dy).let { it == Ubin.TANAH || it == Ubin.HUTAN } } } }
        val tambang = sebar(banyak * 2 + sisi / 32, 22f, 12f, 6, lapang)
        for ((i, t) in tambang.withIndex()) {
            val jenis = if (gaya == GayaPeta.REBUTAN || i % 2 == 1) Ubin.BATU else Ubin.EMAS
            for (dy in -1..1) for (dx in -1..1) if ((dx == 0 && dy == 0 || Peta.acak(t.first + dx, t.second + dy) % 100 < 45)) r.kuas(t.first + dx, t.second + dy, jenis, 1)
        }
        for ((x, y) in sebar(sisi * sisi / 420, 10f, 6f, 4, lapang)) r.kuas(x, y, Ubin.SEMAK, 1)
        tebarIkan()
        r.lengkapi()
        return r
    }

    private fun tebarIkan() {
        val laut = { x: Int, y: Int -> (-2..2).all { dy -> (-2..2).all { dx -> r.ubin(x + dx, y + dy)?.medan == Medan.LAUT } } }
        for ((x, y) in sebar(sisi * sisi / 480, 14f, 8f, 3, laut)) for (dy in -1..1) for (dx in -1..1) {
            if (abs(dx) + abs(dy) == 0 || Peta.acak(x + dx, y + dy) % 100 < 45) r.kuas(x + dx, y + dy, Ubin.IKAN, 1)
        }
    }

    companion object {
        /** Ukuran yang ditawarkan editor. */
        val UKURAN = linkedMapOf("Kecil" en "Small" to 96, "Sedang" en "Medium" to 128, "Besar" en "Large" to 160, "Luas" en "Vast" to 200)

        /** Jarak kota dari tepi peta. */
        private fun tepi(gaya: GayaPeta, sisi: Int) = when {
            sisi < 120 -> 17
            gaya == GayaPeta.PULAU || gaya == GayaPeta.BENTENG -> 25
            else -> sisi / 7
        }

        /** Paling banyak berapa titik muncul yang muat tanpa berdempetan. */
        fun titikMaks(gaya: GayaPeta, sisi: Int) = ((sisi - 2 * tepi(gaya, sisi)) * 4 / 56).coerceAtMost(StandarPeta.TITIK_MAKS)

        fun buat(gaya: GayaPeta, sisi: Int, titik: Int, benih: Int): Rancangan {
            val n = titik.coerceIn(StandarPeta.TITIK_MIN, titikMaks(gaya, sisi))
            var hasil: Rancangan? = null
            // Benih yang kebetulan mengurung sebuah kota diganti benih berikutnya.
            for (i in 0 until PERCOBAAN) {
                val r = PembangkitPeta(gaya, sisi, n, benih + i * 7919).buat()
                if (hasil == null) hasil = r
                if (r.titik.size == n && StandarPeta.lulus(r.jadi())) return r
            }
            return hasil!!
        }

        private const val PERCOBAAN = 24
    }
}

/** Peta bawaan game selain Nusantara, bisa dimainkan tanpa internet. */
object PetaBawaan {
    class Resep(val kode: String, internal val sebutan: Dwi, val gaya: GayaPeta, val sisi: Int, val titik: Int, val benih: Int) {
        val judul get() = sebutan.teks
    }

    const val PEMBUAT = "Claude"

    val RESEP = listOf(
        Resep("sabana", "Sabana Sumba" en "Sumba Savanna", GayaPeta.PADANG, 128, 4, 11),
        Resep("rimba", "Rimba Larangan" en "Forbidden Jungle", GayaPeta.RIMBA, 160, 6, 5),
        Resep("lembah", "Lembah Berbenteng" en "Walled Valley", GayaPeta.BENTENG, 160, 4, 3),
        Resep("bukit", "Bukit Emas" en "Golden Hill", GayaPeta.REBUTAN, 128, 4, 8),
        Resep("duel", "Duel Tembok Gunung" en "Mountain Wall Duel", GayaPeta.TEMBOK, 96, 2, 21),
        Resep("simpang", "Simpang Sungai" en "River Junction", GayaPeta.SUNGAI, 128, 4, 2),
        Resep("rawa", "Rawa Seribu Kubangan" en "Marsh of a Thousand Pools", GayaPeta.RAWA, 160, 6, 14),
        Resep("teluk", "Laut Tengah" en "Inner Sea", GayaPeta.TELUK, 160, 6, 9),
        Resep("gugus", "Gugus Pulau" en "Archipelago", GayaPeta.PULAU, 200, 6, 4),
    )

    private val jadi = HashMap<String, PetaBuatan>()

    /** Dibuat saat pertama diminta, jadi panggil di utas latar. null bila tidak dikenal. */
    @Synchronized
    fun dari(kode: String): PetaBuatan? {
        val r = RESEP.firstOrNull { PetaBuatan.BAWAAN + it.kode == kode } ?: return null
        return jadi.getOrPut(kode) { PembangkitPeta.buat(r.gaya, r.sisi, r.titik, r.benih).jadi(kode, r.sebutan.indonesia, PEMBUAT) }
    }

    /**
     * Judul peta untuk ditampilkan. Di simpanan dan di room, peta bawaan selalu membawa judul Indonesianya,
     * jadi pemain berbahasa lain di room yang sama tetap membaca judul dalam bahasanya sendiri.
     */
    fun judul(kode: String, asli: String) = RESEP.firstOrNull { PetaBuatan.BAWAAN + it.kode == kode }?.judul ?: asli

    /** Seperti di atas, bila hanya judul Indonesianya yang diketahui. */
    fun judul(asli: String) = RESEP.firstOrNull { it.sebutan.indonesia == asli }?.judul ?: asli

    val semua: List<PetaBuatan> get() = RESEP.map { dari(PetaBuatan.BAWAAN + it.kode)!! }
}
