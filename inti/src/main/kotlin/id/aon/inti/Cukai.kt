package id.aon.inti

/** Selat yang ramai; (x, y) = petak di tengahnya. Dermaga di dekatnya memungut cukai dari kapal yang lewat. */
class Selat(private val asli: String, val x: Int, val y: Int) {
    val nama get() = dwi(asli, if (pendek == "Malacca") "Strait of Malacca" else "$pendek Strait")
    /** Tanpa kata "Selat". */
    val pendek get() = asli.removePrefix("Selat ").let { if (it == "Malaka") dwi(it, "Malacca") else it }
}

/**
 * Kapal saudagar asing yang bolak-balik di sepanjang [jalur] (petak-petak laut). Ia tidak memihak dan
 * tidak bisa diserang. Letaknya hanya ditentukan waktu permainan, jadi tidak perlu disimpan.
 */
class Saudagar internal constructor(
    val nomor: Int,
    private val titik: List<Pair<Float, Float>>,
    /** Jarak tiap titik dari titik pertama. */
    private val jarak: FloatArray,
    private val mulai: Float,
) {
    class Letak(val x: Float, val y: Float, val arah: Int)

    /** Letak dan arahnya pada detik permainan [waktu]. */
    fun letak(waktu: Float): Letak {
        val panjang = jarak.last()
        val tempuh = (mulai + waktu * LAJU) % (2 * panjang)
        val pulang = tempuh > panjang
        val s = if (pulang) 2 * panjang - tempuh else tempuh
        var i = jarak.binarySearch(s).let { if (it < 0) -it - 2 else it }.coerceIn(0, titik.size - 2)
        while (i < titik.size - 2 && jarak[i + 1] <= jarak[i]) i++
        val (ax, ay) = titik[i]
        val (bx, by) = titik[i + 1]
        val bagian = (s - jarak[i]) / (jarak[i + 1] - jarak[i])
        val dx = if (pulang) ax - bx else bx - ax
        val dy = if (pulang) ay - by else by - ay
        return Letak(ax + (bx - ax) * bagian, ay + (by - ay) * bagian, arahKe(dx, dy))
    }

    companion object {
        /** Petak tiap detik. */
        private const val LAJU = 1.5f
        /** Satu kapal untuk tiap sekian petak perjalanan pulang pergi. */
        private const val RENGGANG = 220f

        /** Semua kapal saudagar di jalur dagang [p]. */
        internal fun semua(p: Permainan): List<Saudagar> {
            val lebar = p.peta.lebar
            val hasil = ArrayList<Saudagar>()
            for (alur in p.peta.jalurDagang) {
                val singgah = alur.toList().chunked(2).mapNotNull { (x, y) -> p.perairan.tujuanSekitar(x, y, p.perairan.utama, 1) { p.perairan.lepasPantai(it) }.firstOrNull() }
                if (singgah.size < 2) continue
                val petak = arrayListOf(singgah[0])
                for ((a, b) in singgah.zipWithNext()) petak.addAll(p.perairan.rute(a, b))
                val titik = petak.zipWithNext().filter { (a, b) -> a != b }.map { it.second }.let { listOf(petak[0]) + it }.map { it % lebar + 0.5f to it / lebar + 0.5f }
                if (titik.size < 2) continue
                val jarak = FloatArray(titik.size)
                for (i in 1 until titik.size) jarak[i] = jarak[i - 1] + hypot(titik[i].first - titik[i - 1].first, titik[i].second - titik[i - 1].second)
                val pulangPergi = jarak.last() * 2
                val banyak = maxOf(1, (pulangPergi / RENGGANG).toInt())
                repeat(banyak) { hasil.add(Saudagar(hasil.size, titik, jarak, pulangPergi * it / banyak)) }
            }
            return hasil
        }
    }
}

/** Dermaga di tepi selat memungut emas dari kapal saudagar dan kapal kerajaan lain yang lewat di dekatnya. */
class Cukai internal constructor(private val p: Permainan) {
    val saudagar = Saudagar.semua(p)
    internal var jeda = 0f

    internal fun majukan(detik: Float) {
        jeda += detik
        if (jeda < SELANG) return
        jeda = 0f
        var letak: List<Saudagar.Letak>? = null
        for (s in p.pihak) {
            if (s.kalah) continue
            for (b in s.gedung) {
                if (!b.jenis.pesisir || !b.selesai || b.runtuh || p.selatDi(b.x, b.y) == null) continue
                if (letak == null) letak = saudagar.map { it.letak(p.waktu) }
                pungut(s, b, letak)
            }
        }
    }

    private fun pungut(s: Pihak, b: Bangunan, letak: List<Saudagar.Letak>) {
        val x = b.x + 0.5f
        val y = b.y + 0.5f
        // Yang sudah benar-benar pergi akan membayar lagi bila kembali.
        b.sudahBayar.removeAll { id ->
            val (kx, ky) = if (id < 0) letak[-id - 1].let { it.x to it.y } else p.pihak.firstNotNullOfOrNull { o -> o.unit.firstOrNull { it.id == id } }?.let { it.x to it.y } ?: return@removeAll true
            hypot(kx - x, ky - y) > JARI + LEPAS
        }
        fun baru(id: Int): Boolean {
            // Sekali lewat hanya membayar sekali, walaupun dermaga kerajaan itu ada dua.
            if (s.gedung.any { id in it.sudahBayar }) return false
            b.sudahBayar.add(id)
            return true
        }
        for ((i, k) in letak.withIndex()) if (hypot(k.x - x, k.y - y) <= JARI && baru(-i - 1)) terima(s, b, SAUDAGAR)
        val kapal = ArrayList<Warga>()
        p.lawanSekitar(s.nomor, x, y, JARI) { w, _ -> if (w.jenis.laut) kapal.add(w) }
        kapal.sortBy { it.id }
        for (w in kapal) {
            if (!baru(w.id)) continue
            val asal = p.pihak[w.pihak]
            val n = if (asal.takTerbatas) KAPAL else minOf(KAPAL, asal.stok[Sumber.EMAS.ordinal])
            if (n <= 0) continue
            p.bayar(asal, Sumber.EMAS, n)
            terima(s, b, n)
            p.catat(Bunyi.CUKAI_DIBAYAR, w.x, w.y, w.pihak)
        }
    }

    private fun terima(s: Pihak, b: Bangunan, emas: Int) {
        s.terima(Sumber.EMAS, emas, niaga = true)
        b.cukai += emas
        b.cukaiTerakhir = emas
        p.catat(Bunyi.CUKAI, b.x + 0.5f, b.y + 0.5f, s.nomor)
    }

    companion object {
        private const val SELANG = 1f
        /** Dermaga sedekat ini dari tengah selat memungut cukai, dari kapal sejauh ini pula. */
        const val JARI = 20f
        private const val LEPAS = 8f
        /** Emas dari sebuah kapal saudagar, dan dari kapal kerajaan lain (paling banyak seisi perbendaharaannya). */
        const val SAUDAGAR = 20
        const val KAPAL = 8
    }
}

/** Selat tempat dermaga di (x, y) bisa memungut cukai; null bila tidak di tepi selat. */
fun Permainan.selatDi(x: Int, y: Int): Selat? =
    peta.selat.minByOrNull { hypot(it.x - x + 0f, it.y - y + 0f) }?.takeIf { hypot(it.x - x + 0f, it.y - y + 0f) <= Cukai.JARI }

/** Kapal saudagar asing yang sedang berlayar. */
val Permainan.saudagar: List<Saudagar> get() = cukai.saudagar
