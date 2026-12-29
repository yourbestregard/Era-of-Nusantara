package id.aon.inti

import kotlin.math.abs

/** Goresan yang ikut dilukis di sisi lain, supaya semua pemain mendapat tanah yang sama. */
enum class Cermin(nama: Dwi) {
    TIDAK("Tanpa cermin" en "No mirror"), PUTAR("Dua sisi" en "Two sides"), EMPAT("Empat sisi" en "Four sides"), KIRI_KANAN("Kiri kanan" en "Left and right"), ATAS_BAWAH("Atas bawah" en "Top and bottom");

    val nama by nama
}

/**
 * Peta buatan yang sedang disunting. Pantai mengikuti laut dengan sendirinya, dan tanah di sekitar titik
 * muncul serta kampung dijaga tetap lapang, jadi pembuatnya tidak perlu memikirkannya.
 */
class Rancangan(val lebar: Int, val tinggi: Int, dasar: Ubin = Ubin.TANAH) {
    init { require(StandarPeta.ukuranSah(lebar) && StandarPeta.ukuranSah(tinggi)) { "Ukuran $lebar x $tinggi tidak sah" } }

    private val petak = ByteArray(lebar * tinggi) { dasar.ordinal.toByte() }
    var titik: List<Titik> = emptyList()
        private set
    var kampung: List<TitikKampung> = emptyList()
        private set
    var cermin = Cermin.TIDAK

    /** Peta yang selalu sama dengan rancangan ini, untuk digambar. */
    val kanvas = Peta(lebar, tinggi, Array(petak.size) { dasar.medan }, emptyList())

    fun ubin(x: Int, y: Int): Ubin? = if (diPeta(x, y)) PetaBuatan.UBIN[petak[y * lebar + x].toInt()] else null
    fun diPeta(x: Int, y: Int) = x in 0 until lebar && y in 0 until tinggi

    // ---- Urungkan ----

    /** Satu kali menggores: petak yang berubah beserta isi lamanya, dan titik serta kampung sebelumnya. */
    private class Langkah(val petak: LinkedHashMap<Int, Byte>, val titik: List<Titik>, val kampung: List<TitikKampung>)

    private val lampau = ArrayDeque<Langkah>()
    private val depan = ArrayDeque<Langkah>()
    private var kini: Langkah? = null
    val bisaUrung get() = lampau.isNotEmpty()
    val bisaUlang get() = depan.isNotEmpty()
    /** Bertambah tiap kali isinya berubah. */
    var perubahan = 0
        private set

    /** Semua yang diubah [aksi] diurungkan sekaligus. Yang di dalam langkah lain ikut langkah itu. */
    fun <T> langkah(aksi: () -> T): T {
        if (kini != null) return aksi()
        mulaiLangkah()
        try { return aksi() } finally { selesaiLangkah() }
    }

    fun mulaiLangkah() { if (kini == null) kini = Langkah(LinkedHashMap(), titik, kampung) }

    fun selesaiLangkah() {
        val l = kini ?: return
        kini = null
        if (l.petak.all { (p, lama) -> petak[p] == lama } && l.titik == titik && l.kampung == kampung) return
        lampau.addLast(l)
        if (lampau.size > LANGKAH_MAKS) lampau.removeFirst()
        depan.clear()
        perubahan++
    }

    /** Kembalikan semua yang diubah sejak [mulaiLangkah], seolah tidak pernah terjadi. */
    fun batalkanLangkah() {
        val l = kini ?: return
        kini = null
        for ((p, lama) in l.petak) pasang(p, lama)
        titik = l.titik
        kampung = l.kampung
    }

    fun urungkan() = pindahkan(lampau, depan)
    fun ulangi() = pindahkan(depan, lampau)

    private fun pindahkan(dari: ArrayDeque<Langkah>, ke: ArrayDeque<Langkah>): Boolean {
        val l = dari.removeLastOrNull() ?: return false
        val balik = Langkah(LinkedHashMap(), titik, kampung)
        for ((p, isi) in l.petak) { balik.petak[p] = petak[p]; pasang(p, isi) }
        titik = l.titik
        kampung = l.kampung
        ke.addLast(balik)
        perubahan++
        return true
    }

    private fun pasang(p: Int, isi: Byte) {
        petak[p] = isi
        val u = PetaBuatan.UBIN[isi.toInt()]
        kanvas.lukis(p, u.medan, u.endapan)
    }

    internal fun tulis(x: Int, y: Int, u: Ubin) {
        val p = y * lebar + x
        val baru = u.ordinal.toByte()
        if (petak[p] == baru) return
        kini?.petak?.putIfAbsent(p, petak[p])
        pasang(p, baru)
    }

    // ---- Kuas ----

    /** Petak (x, y) beserta kembarannya menurut [cermin]. */
    fun kembar(x: Int, y: Int): List<Pair<Int, Int>> {
        val kx = lebar - 1 - x
        val ky = tinggi - 1 - y
        return when (cermin) {
            Cermin.TIDAK -> listOf(x to y)
            Cermin.PUTAR -> listOf(x to y, kx to ky)
            Cermin.EMPAT -> if (lebar == tinggi) listOf(x to y, ky to x, kx to ky, y to kx) else listOf(x to y, kx to ky)
            Cermin.KIRI_KANAN -> listOf(x to y, kx to y)
            Cermin.ATAS_BAWAH -> listOf(x to y, x to ky)
        }.distinct()
    }

    /** Tanah kota atau kampung: hanya boleh lapang. */
    private fun dijaga(x: Int, y: Int) =
        titik.any { abs(it.x - x) <= StandarPeta.JARI_KERING && abs(it.y - y) <= StandarPeta.JARI_KERING } ||
            kampung.any { abs(it.x - x) <= LetakKampung.JARI_TANAH && abs(it.y - y) <= LetakKampung.JARI_TANAH }

    /** Lukis [u] selebar [garis] petak (ganjil) di (x, y). Yang tidak pada tempatnya dilewati, mis. ikan di darat. */
    fun kuas(x: Int, y: Int, u: Ubin, garis: Int) = langkah {
        val r = garis / 2
        for ((kx, ky) in kembar(x, y)) {
            for (dy in -r..r) for (dx in -r..r) if (dx * dx + dy * dy <= r * r + r) goreskan(kx + dx, ky + dy, u)
            rapikanPantai(kx - r - 1, ky - r - 1, kx + r + 1, ky + r + 1)
        }
    }

    /** Seperti [kuas] di sepanjang garis, supaya goresan yang cepat tidak terputus-putus. */
    fun garis(x0: Int, y0: Int, x1: Int, y1: Int, u: Ubin, garis: Int) = langkah {
        val n = maxOf(abs(x1 - x0), abs(y1 - y0), 1)
        for (i in 0..n) kuas(x0 + Math.floorDiv(2 * (x1 - x0) * i + n, 2 * n), y0 + Math.floorDiv(2 * (y1 - y0) * i + n, 2 * n), u, garis)
    }

    private fun goreskan(x: Int, y: Int, u: Ubin) {
        val lama = ubin(x, y) ?: return
        if (u != Ubin.TANAH && dijaga(x, y)) return
        when (u) {
            Ubin.IKAN -> if (lama == Ubin.LAUT) tulis(x, y, u)
            Ubin.SEMAK, Ubin.EMAS, Ubin.BATU -> if (!lama.air && lama != Ubin.PANTAI) tulis(x, y, u)
            // Menyeberangi laut dengan kuas sungai tidak mengubah lautnya.
            Ubin.SUNGAI -> if (lama.medan != Medan.LAUT) tulis(x, y, u)
            Ubin.LAUT -> if (lama != Ubin.IKAN) tulis(x, y, u)
            else -> tulis(x, y, u)
        }
    }

    /** Daratan yang bersebelahan dengan laut menjadi pantai, dan pantai yang tidak lagi di tepi laut menjadi tanah. */
    internal fun rapikanPantai(x0: Int = 0, y0: Int = 0, x1: Int = lebar - 1, y1: Int = tinggi - 1) {
        fun laut(x: Int, y: Int) = ubin(x, y)?.medan == Medan.LAUT
        for (y in maxOf(0, y0)..minOf(tinggi - 1, y1)) for (x in maxOf(0, x0)..minOf(lebar - 1, x1)) {
            val u = ubin(x, y)!!
            if (u.air) continue
            val tepi = laut(x - 1, y) || laut(x + 1, y) || laut(x, y - 1) || laut(x, y + 1)
            if (tepi && u != Ubin.PANTAI) tulis(x, y, Ubin.PANTAI) else if (!tepi && u == Ubin.PANTAI) tulis(x, y, Ubin.TANAH)
        }
    }

    // ---- Titik muncul dan kampung ----

    fun titikDi(x: Int, y: Int) = titik.indices.firstOrNull { abs(titik[it].x - x) <= 3 && abs(titik[it].y - y) <= 3 } ?: -1
    fun kampungDi(x: Int, y: Int) = kampung.indices.firstOrNull { abs(kampung[it].x - x) <= 4 && abs(kampung[it].y - y) <= 4 } ?: -1

    /** Taruh titik muncul di (x, y) dan kembarannya. null bila berhasil, selain itu alasannya. */
    fun taruhTitik(x: Int, y: Int): String? = langkah {
        val baru = kembar(x, y).map { (a, b) -> Titik(a, b) }
        val tepi = StandarPeta.TEPI
        val semua = titik + baru
        when {
            semua.size > StandarPeta.TITIK_MAKS -> dwi("Paling banyak ${StandarPeta.TITIK_MAKS} titik muncul", "At most ${StandarPeta.TITIK_MAKS} starting points")
            baru.any { it.x !in tepi until lebar - tepi || it.y !in tepi until tinggi - tepi } -> dwi("Terlalu dekat dengan tepi peta", "Too close to the edge of the map")
            baru.any { b -> semua.any { it !== b && jauh(it.x, it.y, b.x, b.y) < StandarPeta.JARAK_TITIK } } -> dwi("Terlalu dekat dengan titik muncul lain", "Too close to another starting point")
            baru.any { b -> kampung.any { jauh(it.x, it.y, b.x, b.y) < StandarPeta.JAUH_KOTA } } -> dwi("Terlalu dekat dengan kampung merdeka", "Too close to a free village")
            else -> {
                titik = semua
                baru.forEach { ratakan(it.x, it.y, StandarPeta.JARI_KERING) }
                null
            }
        }
    }

    fun buangTitik(nomor: Int) = langkah { titik = titik.filterIndexed { i, _ -> i != nomor } }

    /** Taruh kampung merdeka di (x, y) dan kembarannya. null bila berhasil, selain itu alasannya. */
    fun taruhKampung(x: Int, y: Int): String? = langkah {
        val r = LetakKampung.JARI_TANAH + 1
        val baru = ArrayList<TitikKampung>()
        for ((a, b) in kembar(x, y)) {
            val alasan = when {
                a !in r until lebar - r || b !in r until tinggi - r -> dwi("Terlalu dekat dengan tepi peta", "Too close to the edge of the map")
                kampung.size + baru.size >= StandarPeta.KAMPUNG_MAKS -> dwi("Paling banyak ${StandarPeta.KAMPUNG_MAKS} kampung", "At most ${StandarPeta.KAMPUNG_MAKS} villages")
                !StandarPeta.kampungSah(titik, kampung + baru, a, b) -> dwi("Terlalu dekat dengan titik muncul atau kampung lain", "Too close to a starting point or another village")
                else -> null
            }
            if (alasan != null) return@langkah alasan
            baru.add(TitikKampung(kampungBerikut(kampung + baru, null), a, b))
        }
        kampung = kampung + baru
        baru.forEach { ratakan(it.x, it.y, LetakKampung.JARI_TANAH) }
        null
    }

    fun buangKampung(nomor: Int) = langkah { kampung = kampung.filterIndexed { i, _ -> i != nomor } }

    /** Ganti kampung [nomor] dengan kampung lain yang hasilnya berbeda. */
    fun gantiKampung(nomor: Int) = langkah {
        val lama = kampung[nomor]
        kampung = kampung.mapIndexed { i, k -> if (i == nomor) k.copy(kode = kampungBerikut(kampung.filter { it !== lama }, lama.kode)) else k }
    }

    /** Kampung yang belum dipakai, bergantian hasilnya, sesudah [sesudah] di daftar. */
    private fun kampungBerikut(terpakai: List<TitikKampung>, sesudah: String?): String {
        val dipakai = terpakai.mapTo(HashSet()) { it.kode }
        val mulai = if (sesudah == null) 0 else URUTAN_KAMPUNG.indexOf(sesudah) + 1
        return URUTAN_KAMPUNG.indices.map { URUTAN_KAMPUNG[(mulai + it) % URUTAN_KAMPUNG.size] }.first { it !in dipakai && it != sesudah }
    }

    private fun jauh(ax: Int, ay: Int, bx: Int, by: Int) = hypot((ax - bx).toFloat(), (ay - by).toFloat())

    private fun ratakan(x: Int, y: Int, r: Int) {
        for (dy in -r..r) for (dx in -r..r) if (diPeta(x + dx, y + dy)) tulis(x + dx, y + dy, Ubin.TANAH)
        rapikanPantai(x - r - 1, y - r - 1, x + r + 1, y + r + 1)
    }

    // ---- Melengkapi yang kurang ----

    /**
     * Penuhi syarat minimum yang bisa dipenuhi sendiri: titik muncul, tanah kering, lahan, pohon, dan bahan
     * lain. Yang tersisa hanya jarak antar titik dan titik yang terkurung, karena itu pilihan pembuatnya.
     */
    fun lengkapi() = langkah {
        val asal = cermin
        cermin = Cermin.TIDAK
        while (titik.size < StandarPeta.TITIK_MIN) if (!titikBaru()) break
        for (t in titik) {
            ratakan(t.x, t.y, StandarPeta.JARI_KERING)
            luaskan(t)
            for (s in listOf(Ubin.SEMAK, Ubin.EMAS, Ubin.BATU)) taburi(t, s)
            tanamiHutan(t)
        }
        cermin = asal
    }

    /** Tempat yang paling jauh dari titik lain dan paling lapang. */
    private fun titikBaru(): Boolean {
        val tepi = StandarPeta.TEPI + 4
        var terbaik: Titik? = null
        var nilai = -1f
        for (y in tepi until tinggi - tepi step 4) for (x in tepi until lebar - tepi step 4) {
            if (titik.any { jauh(it.x, it.y, x, y) < StandarPeta.JARAK_TITIK } || kampung.any { jauh(it.x, it.y, x, y) < StandarPeta.JAUH_KOTA }) continue
            var lapang = 0
            for (dy in -12..12 step 3) for (dx in -12..12 step 3) if (ubin(x + dx, y + dy).let { it == Ubin.TANAH || it == Ubin.HUTAN }) lapang++
            // Yang pertama di pojok, supaya yang kedua bisa jauh darinya.
            val jarak = titik.minOfOrNull { jauh(it.x, it.y, x, y) } ?: jauh(x, y, lebar / 2, tinggi / 2)
            val n = lapang * 2f + minOf(jarak, 90f) + Peta.acak(x, y) % 100 * 0.01f
            if (n > nilai) { nilai = n; terbaik = Titik(x, y) }
        }
        return terbaik != null && taruhTitik(terbaik.x, terbaik.y) == null
    }

    private fun urut(t: Titik, dari: Float, sampai: Float, benih: Int): List<Pair<Int, Int>> {
        val hasil = ArrayList<Pair<Int, Int>>()
        StandarPeta.sekitar(t, StandarPeta.JARI) { x, y ->
            if (x in 2 until lebar - 2 && y in 2 until tinggi - 2 && jauh(x, y, t.x, t.y).let { it >= dari && it <= sampai }) hasil.add(x to y)
        }
        return hasil.sortedBy { (x, y) -> Peta.acak(x + benih, y + 29) }
    }

    private fun hitung(t: Titik, cocok: (Ubin, Int, Int) -> Boolean): Int {
        var n = 0
        StandarPeta.sekitar(t, StandarPeta.JARI) { x, y -> if (ubin(x, y)?.let { cocok(it, x, y) } == true) n++ }
        return n
    }

    private fun luaskan(t: Titik) {
        var kurang = StandarPeta.LAHAN + 40 - hitung(t) { u, _, _ -> u.medan == Medan.DATARAN || u.medan == Medan.HUTAN }
        if (kurang <= 0) return
        for ((x, y) in urut(t, 0f, StandarPeta.JARI.toFloat(), 0).sortedBy { (x, y) -> jauh(x, y, t.x, t.y) }) {
            if (kurang <= 0) break
            val u = ubin(x, y)!!
            if (u == Ubin.GUNUNG || u.medan == Medan.LAUT || u == Ubin.PANTAI) { tulis(x, y, Ubin.TANAH); kurang-- }
        }
        val r = StandarPeta.JARI + 1
        rapikanPantai(t.x - r, t.y - r, t.x + r, t.y + r)
    }

    private fun tanamiHutan(t: Titik) {
        var pohon = hitung(t) { u, x, y -> u == Ubin.HUTAN && !dijaga(x, y) }
        for ((x, y) in urut(t, 10f, 15.5f, 3)) {
            if (pohon >= StandarPeta.BAHAN.getValue(Sumber.KAYU) + 20) break
            for (dy in -2..2) for (dx in -2..2) {
                if (dx * dx + dy * dy > 5 || ubin(x + dx, y + dy) != Ubin.TANAH || dijaga(x + dx, y + dy)) continue
                // Tepi sungai dan endapan tetap lapang.
                if ((-1..1).any { b -> (-1..1).any { a -> ubin(x + dx + a, y + dy + b).let { it == Ubin.SUNGAI || it?.endapan != null } } }) continue
                tulis(x + dx, y + dy, Ubin.HUTAN)
                pohon++
            }
        }
    }

    private fun taburi(t: Titik, u: Ubin) {
        val s = u.endapan!!
        var kurang = StandarPeta.BAHAN.getValue(s) - hitung(t) { v, x, y -> !dijaga(x, y) && StandarPeta.sumber(v, x, y) == s }
        // Pertama di tanah lapang; bila hutannya terlalu rapat, pohonnya mengalah.
        for (boleh in listOf(setOf(Ubin.TANAH, Ubin.HUTAN), setOf(Ubin.TANAH, Ubin.HUTAN, Ubin.PANTAI, Ubin.GUNUNG))) for ((x, y) in urut(t, 9.5f, 17f, 7 + u.ordinal * 13)) {
            if (kurang <= 0) return
            if (ubin(x, y).let { it != Ubin.TANAH && it != Ubin.HUTAN } || dijaga(x, y)) continue
            if (!(-1..1).all { dy -> (-1..1).all { dx -> ubin(x + dx, y + dy) in boleh } }) continue
            for (dy in -1..1) for (dx in -1..1) if (ubin(x + dx, y + dy) == Ubin.HUTAN) tulis(x + dx, y + dy, Ubin.TANAH)
            tulis(x, y, u)
            kurang--
        }
    }

    // ---- Dari dan ke peta jadi ----

    internal fun isiDari(p: PetaBuatan) {
        for (i in petak.indices) pasang(i, p.ubin(i).ordinal.toByte())
        titik = p.titik
        kampung = p.kampung
        kanvas.berubah.clear()
    }

    fun jadi(kode: String = PetaBuatan.LOKAL, judul: String = "", pembuat: String = "") =
        PetaBuatan(kode, PetaBuatan.rapikan(judul, PetaBuatan.PANJANG_JUDUL), PetaBuatan.rapikan(pembuat, PetaBuatan.PANJANG_PEMBUAT), lebar, tinggi, petak.copyOf(), titik, kampung)

    internal companion object {
        private const val LANGKAH_MAKS = 60

        /** Semua kampung, disusun supaya yang berurutan berbeda hasilnya. */
        val URUTAN_KAMPUNG: List<String> by lazy {
            val kelompok = Nusantara.kampung.groupBy { it.sumber?.name ?: "BERKAH" }.toSortedMap().values.map { it.toMutableList() }
            buildList { while (kelompok.any { it.isNotEmpty() }) for (k in kelompok) k.removeFirstOrNull()?.let { add(it.kode) } }
        }
    }
}
