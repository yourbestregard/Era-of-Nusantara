package id.aon.inti

import kotlin.math.abs

/**
 * Syarat minimum sebuah peta buatan supaya bisa dimainkan dan dikirim ke komunitas. Server memeriksa
 * syarat yang sama di `server/nusantara/peta.js`; bila angkanya berubah, ubah keduanya.
 */
object StandarPeta {
    /** Sisi peta dalam petak, selalu kelipatan [KELIPATAN]. */
    const val SISI_MIN = 64
    const val SISI_MAKS = 200
    const val KELIPATAN = 8
    const val TITIK_MIN = 2
    const val TITIK_MAKS = 16
    /** Titik muncul paling dekat sekian petak dari tepi peta, dan dari titik muncul lain. */
    const val TEPI = 12
    const val JARAK_TITIK = 36
    /** Kotak di sekitar titik muncul yang tidak boleh ada airnya: tempat candi, rumah pertama, dan alun-alun. */
    const val JARI_KERING = 7
    /** Bahan di sekitar tiap titik dihitung sampai sejauh ini. */
    const val JARI = 18
    /** Petak lapang atau hutan di sekitar tiap titik, untuk membangun. */
    const val LAHAN = 450
    const val KAMPUNG_MAKS = 12
    /** Kampung merdeka paling dekat sejauh ini dari titik muncul dan dari kampung lain. */
    const val JAUH_KOTA = 23
    const val JAUH_KAMPUNG = 13
    /** Dermaga masih bisa didirikan sejauh ini dari titik muncul, asalkan lautnya seluas ini. */
    internal const val JARI_PESISIR = 24
    internal const val LAUT_MIN = 200

    /** Banyaknya petak tiap bahan di sekitar satu titik. */
    val BAHAN = linkedMapOf(Sumber.KAYU to 60, Sumber.MAKANAN to 6, Sumber.EMAS to 8, Sumber.BATU to 6)

    fun ukuranSah(sisi: Int) = sisi in SISI_MIN..SISI_MAKS && sisi % KELIPATAN == 0

    /** Satu syarat; [kurang] = nomor titik muncul (mulai dari 0) yang belum memenuhinya. */
    class Syarat(val nama: String, val terpenuhi: Boolean, val keterangan: String, val kurang: List<Int> = emptyList())

    fun lulus(p: PetaBuatan) = periksa(p).all { it.terpenuhi }

    fun periksa(p: PetaBuatan): List<Syarat> {
        val hasil = ArrayList<Syarat>()
        val t = p.titik
        fun tiapTitik(nama: String, beres: String, sah: (Titik) -> Boolean, keterangan: (Titik) -> String) {
            val kurang = t.indices.filter { !sah(t[it]) }
            hasil.add(Syarat(nama, kurang.isEmpty(), if (kurang.isEmpty()) beres else kurang.joinToString("; ") { "titik ${it + 1} ${keterangan(t[it])}" }, kurang))
        }
        hasil.add(Syarat(
            "Titik muncul", t.size in TITIK_MIN..TITIK_MAKS,
            if (t.size < TITIK_MIN) "Baru ${t.size}, paling sedikit $TITIK_MIN" else "${t.size} titik, untuk ${t.size} kerajaan",
        ))
        if (t.isEmpty()) return hasil
        val rapat = t.indices.filter { i -> t.indices.any { j -> i != j && jarak(t[i].x, t[i].y, t[j].x, t[j].y) < JARAK_TITIK } }
        hasil.add(Syarat(
            "Jarak antar titik", rapat.isEmpty(),
            if (rapat.isEmpty()) "Cukup berjauhan" else "Titik ${rapat.joinToString(", ") { "${it + 1}" }} terlalu dekat, paling dekat $JARAK_TITIK petak", rapat,
        ))
        tiapTitik("Tanah di titik muncul", "Kering dan tidak di tepi peta", { kering(p, it) }, { if (dalam(p, it)) "tergenang air" else "terlalu dekat tepi peta" })
        tiapTitik("Lahan membangun", "Cukup luas", { lahan(p, it) >= LAHAN }, { "sempit: ${lahan(p, it)} dari $LAHAN petak" })
        for ((s, n) in BAHAN) tiapTitik(
            if (s == Sumber.KAYU) "Pohon" else if (s == Sumber.MAKANAN) "Semak makanan" else s.nama, "Cukup di semua titik",
            { bahan(p, it, s) >= n }, { "baru ${bahan(p, it, s)} dari $n petak" },
        )
        val terpisah = terpisah(p)
        hasil.add(Syarat(
            "Saling terjangkau", terpisah.isEmpty(),
            if (terpisah.isEmpty()) "Semua titik bisa didatangi lewat darat atau laut"
            else "Titik ${terpisah.joinToString(", ") { "${it + 1}" }} tidak bisa didatangi dari titik 1. Buka jalan darat, atau laut yang sama di dekat keduanya", terpisah,
        ))
        if (p.kampung.isNotEmpty()) {
            val salah = p.kampung.count { d -> !kampungSah(p.titik, p.kampung.filter { it !== d }, d.x, d.y) }
            hasil.add(Syarat("Kampung merdeka", salah == 0, if (salah == 0) "${p.kampung.size} kampung" else "$salah kampung terlalu dekat dengan titik muncul atau kampung lain"))
        }
        return hasil
    }

    private fun jarak(ax: Int, ay: Int, bx: Int, by: Int) = hypot((ax - bx).toFloat(), (ay - by).toFloat())

    private fun dalam(p: PetaBuatan, t: Titik) = t.x in TEPI until p.lebar - TEPI && t.y in TEPI until p.tinggi - TEPI

    private fun kering(p: PetaBuatan, t: Titik) = dalam(p, t) &&
        (-JARI_KERING..JARI_KERING).all { dy -> (-JARI_KERING..JARI_KERING).all { dx -> !p.ubin(t.x + dx, t.y + dy).air } }

    internal inline fun sekitar(t: Titik, jari: Int, aksi: (Int, Int) -> Unit) {
        for (dy in -jari..jari) for (dx in -jari..jari) if (dx * dx + dy * dy <= jari * jari) aksi(t.x + dx, t.y + dy)
    }

    internal fun lahan(p: PetaBuatan, t: Titik): Int {
        var n = 0
        sekitar(t, JARI) { x, y -> if (p.ubin(x, y).let { it.medan == Medan.DATARAN || it.medan == Medan.HUTAN }) n++ }
        return n
    }

    /** Petak ber-[s] di sekitar titik [t], di luar tanah kotanya sendiri. */
    internal fun bahan(p: PetaBuatan, t: Titik, s: Sumber): Int {
        var n = 0
        sekitar(t, JARI) { x, y -> if (!(abs(x - t.x) <= JARI_KERING && abs(y - t.y) <= JARI_KERING) && sumber(p.ubin(x, y), x, y) == s) n++ }
        return n
    }

    /** Yang bisa diambil warga di petak ini; ikan tidak dihitung karena perlu dermaga. */
    internal fun sumber(u: Ubin, x: Int, y: Int): Sumber? = when (u) {
        Ubin.HUTAN -> Sumber.KAYU
        Ubin.GUNUNG -> if (gunungEmas(x, y)) Sumber.EMAS else Sumber.BATU
        Ubin.IKAN -> null
        else -> u.endapan
    }

    internal fun kampungSah(titik: List<Titik>, lain: List<TitikKampung>, x: Int, y: Int) =
        titik.none { jarak(it.x, it.y, x, y) < JAUH_KOTA } && lain.none { jarak(it.x, it.y, x, y) < JAUH_KAMPUNG }

    /** Nomor titik yang tidak bisa saling didatangi dengan titik pertama. */
    internal fun terpisah(p: PetaBuatan): List<Int> {
        val w = wilayah(p)
        return p.titik.indices.filter { i -> w[i].let { it.pulau != w[0].pulau && !(it.berpantai && w[0].berpantai) } }
    }

    /** Daratan tempat sebuah titik, dan apakah dari sana bisa didirikan dermaga ke laut terluas. */
    internal class Wilayah(val pulau: Int, val berpantai: Boolean)

    /** [Wilayah] tiap titik muncul, menurut urutannya. */
    internal fun wilayah(p: PetaBuatan): List<Wilayah> {
        val n = p.lebar * p.tinggi
        fun laut(i: Int) = p.ubin(i).medan == Medan.LAUT
        // Tambang dan semak menghalangi jalan selama belum habis.
        fun darat(i: Int) = p.ubin(i).let { it.medan != Medan.LAUT && it.medan != Medan.GUNUNG && it.endapan == null }
        val nomor = IntArray(n) { -1 }
        val antre = IntArray(n)
        /** Beri nomor semua petak yang tersambung dengan [awal] lewat keempat sisinya; mengembalikan luasnya. */
        fun isi(awal: Int, baru: Int, sama: (Int) -> Boolean): Int {
            var depan = 0
            var belakang = 0
            antre[belakang++] = awal
            nomor[awal] = baru
            while (depan < belakang) {
                val q = antre[depan++]
                val x = q % p.lebar
                for (d in intArrayOf(-1, 1, -p.lebar, p.lebar)) {
                    val r = q + d
                    if (r !in 0 until n || d == -1 && x == 0 || d == 1 && x == p.lebar - 1 || nomor[r] >= 0 || !sama(r)) continue
                    nomor[r] = baru
                    antre[belakang++] = r
                }
            }
            return belakang
        }
        var berikut = 0
        var samudra = -1
        var luas = LAUT_MIN - 1
        for (i in 0 until n) if (nomor[i] < 0) when {
            laut(i) -> isi(i, berikut, ::laut).let { if (it > luas) { luas = it; samudra = berikut }; berikut++ }
            darat(i) -> isi(i, berikut++, ::darat)
        }
        fun pulau(t: Titik) = nomor[t.y * p.lebar + t.x]
        // Kapal hanya berlayar di laut terluas, jadi hanya pantainya yang menyambung pulau.
        fun berpantai(t: Titik): Boolean {
            if (samudra < 0) return false
            sekitar(t, JARI_PESISIR) { x, y ->
                if (x in 1 until p.lebar - 1 && y in 1 until p.tinggi - 1 && nomor[y * p.lebar + x] == pulau(t)) {
                    val i = y * p.lebar + x
                    if (nomor[i - 1] == samudra || nomor[i + 1] == samudra || nomor[i - p.lebar] == samudra || nomor[i + p.lebar] == samudra) return true
                }
            }
            return false
        }
        val pesisir = p.titik.filter(::berpantai).mapTo(HashSet(), ::pulau)
        return p.titik.map { t -> pulau(t).let { Wilayah(it, it in pesisir) } }
    }
}
