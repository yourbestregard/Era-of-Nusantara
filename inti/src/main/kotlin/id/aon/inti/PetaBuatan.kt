package id.aon.inti

import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.DataFormatException
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.Inflater

/** Isi satu petak peta buatan: medannya dan yang ada di atasnya. [huruf] dipakai di berkas dan di server, jadi tidak boleh diubah. */
enum class Ubin(val huruf: Char, nama: Dwi, val medan: Medan, val endapan: Sumber? = null) {
    TANAH('D', "Tanah lapang" en "Open ground", Medan.DATARAN),
    HUTAN('H', "Hutan" en "Forest", Medan.HUTAN),
    GUNUNG('G', "Gunung" en "Mountain", Medan.GUNUNG),
    SUNGAI('S', "Sungai" en "River", Medan.SUNGAI),
    LAUT('L', "Laut" en "Sea", Medan.LAUT),
    PANTAI('P', "Pantai" en "Beach", Medan.PANTAI),
    SEMAK('M', "Semak makanan" en "Berry bush", Medan.DATARAN, Sumber.MAKANAN),
    EMAS('E', "Emas" en "Gold", Medan.DATARAN, Sumber.EMAS),
    BATU('B', "Batu" en "Stone", Medan.DATARAN, Sumber.BATU),
    IKAN('I', "Ikan" en "Fish", Medan.LAUT, Sumber.MAKANAN);

    val nama by nama
    val air get() = medan == Medan.LAUT || medan == Medan.SUNGAI

    companion object {
        private val menurutHuruf = values().associateBy { it.huruf }
        fun dari(huruf: Char) = menurutHuruf[huruf]
    }
}

/** Tempat sebuah kerajaan muncul, yang boleh dipilih kerajaan mana pun: petak pusat kotanya. */
data class Titik(val x: Int, val y: Int)

/** Kampung merdeka di peta buatan; [kode] menunjuk ke [Nusantara.kampung], tempat nama dan hasilnya ditulis. */
data class TitikKampung(val kode: String, val x: Int, val y: Int) {
    /** Nama, hasil, dan bangunannya. */
    val letak: LetakKampung get() = Nusantara.kampung.first { it.kode == kode }.copy(x = x, y = y)
}

/**
 * Peta buatan pemain (atau bawaan game) yang bisa dimainkan sebagai ganti peta Nusantara. Isinya tidak
 * berubah lagi; yang disunting di editor adalah [Rancangan].
 *
 * [kode] membedakan peta: berawalan [BAWAAN] untuk buatan game, [LOKAL] untuk yang hanya ada di HP
 * pembuatnya, selain itu kode dari server.
 */
class PetaBuatan internal constructor(
    val kode: String, val judul: String, val pembuat: String,
    val lebar: Int, val tinggi: Int,
    private val petak: ByteArray,
    val titik: List<Titik>, val kampung: List<TitikKampung>,
) {
    fun ubin(x: Int, y: Int) = if (x in 0 until lebar && y in 0 until tinggi) UBIN[petak[y * lebar + x].toInt()] else Ubin.LAUT
    internal fun ubin(p: Int) = UBIN[petak[p].toInt()]

    val bawaan get() = kode.startsWith(BAWAAN)
    val lokal get() = kode.startsWith(LOKAL)

    fun dengan(kode: String = this.kode, judul: String = this.judul, pembuat: String = this.pembuat) =
        PetaBuatan(kode, judul, pembuat, lebar, tinggi, petak, titik, kampung)

    /** Seluruh isinya selain judul dan pembuat, dimampatkan menjadi teks. Sama di HP, di simpanan, dan di server. */
    val isi: String by lazy {
        val k = StringBuilder()
        k.append(FORMAT).append(';').append(lebar).append(';').append(tinggi).append(';')
        titik.joinTo(k, " ") { "${it.x},${it.y}" }
        k.append(';')
        kampung.joinTo(k, " ") { "${it.kode},${it.x},${it.y}" }
        k.append(';')
        var i = 0
        while (i < petak.size) {
            var j = i + 1
            while (j < petak.size && petak[j] == petak[i]) j++
            if (j - i > 1) k.append(j - i)
            k.append(UBIN[petak[i].toInt()].huruf)
            i = j
        }
        val hasil = ByteArrayOutputStream()
        val d = Deflater(Deflater.BEST_COMPRESSION)
        DeflaterOutputStream(hasil, d).use { it.write(k.toString().toByteArray(Charsets.US_ASCII)) }
        d.end()
        Base64.getEncoder().encodeToString(hasil.toByteArray())
    }

    /**
     * Peta permainan dengan kota tiap kerajaan di [letak] (kode kerajaan ke nomor titik). Titik yang tidak
     * dipakai tetap menjadi tanah lapang dengan bahan di sekitarnya, jadi petanya sama siapa pun yang bermain.
     */
    fun peta(letak: Map<String, Int>): Peta {
        val medan = Array(petak.size) { ubin(it).medan }
        val endapan = HashMap<Int, Sumber>()
        for (p in petak.indices) ubin(p).endapan?.let { endapan[p] = it }
        val semua = titik.mapIndexed { i, t -> Kerajaan(dwi("Titik ${i + 1}", "Point ${i + 1}"), t.x.toFloat(), t.y.toFloat(), "titik$i") }
        for (k in semua) {
            TataKota.lapangkan(medan, lebar, k, 3)
            val r = StandarPeta.JARI_KERING
            for (y in k.y.toInt() - r..k.y.toInt() + r) for (x in k.x.toInt() - r..k.x.toInt() + r) endapan.remove(y * lebar + x)
        }
        endapan.putAll(TataKota.dekat(medan, lebar, semua))
        val kerajaan = letak.map { (kode, n) -> titik[n].let { Kerajaan(DaftarKerajaan.nama(kode), it.x.toFloat(), it.y.toFloat(), kode) } }
        val benda = kerajaan.flatMap(TataKota::benda)
        for (b in benda) for (dy in -1..1) for (dx in -1..1) medan[(b.y + dy) * lebar + b.x + dx] = Medan.DATARAN
        val alun = kerajaan.mapNotNull { TataKota.alun(medan, lebar, it) }
        val desa = kampung.map { it.letak }
        val r = LetakKampung.JARI_TANAH
        for (d in desa) for (y in d.y - r..d.y + r) for (x in d.x - r..d.x + r) {
            val p = y * lebar + x
            if (medan[p] != Medan.PANTAI) medan[p] = Medan.DATARAN
            endapan.remove(p)
        }
        return Peta(lebar, tinggi, medan, kerajaan, benda, endapan, alun, desa)
    }

    /** Judul untuk ditampilkan, lihat [PetaBawaan.judul]. */
    val sebutan get() = PetaBawaan.judul(kode, judul)

    private val wilayah by lazy { StandarPeta.wilayah(this) }

    /** Kedua titik di daratan yang sama, jadi bisa saling didatangi dengan berjalan kaki. */
    fun sedaratan(a: Int, b: Int) = wilayah[a].pulau == wilayah[b].pulau

    /** Bisa disunting lagi di editor. */
    fun rancangan() = Rancangan(lebar, tinggi).also { r ->
        r.isiDari(this)
    }

    companion object {
        const val BAWAAN = "bawaan-"
        const val LOKAL = "lokal-"
        const val PANJANG_JUDUL = 28
        const val PANJANG_PEMBUAT = 20
        private const val FORMAT = "1"
        /** Jauh di atas peta terbesar yang paling rumit; isinya datang dari HP orang lain. */
        private const val ISI_MAKS = 256 * 1024
        /** Paling banyak berapa huruf [isi] yang diterima server. */
        const val KIRIMAN_MAKS = 30_000
        internal val UBIN = Ubin.values()

        /** Satu baris tanpa huruf kendali dan spasi berlebih, paling panjang [maks]. */
        fun rapikan(tulisan: String, maks: Int) = tulisan.replace(Regex("[\\p{Cc}\\p{Cf}\\s]+"), " ").trim().take(maks).trim()

        /**
         * Kebalikan [PetaBuatan.isi]. null bila rusak atau ukurannya di luar batas; isinya belum tentu
         * memenuhi [StandarPeta].
         */
        fun dari(kode: String, judul: String, pembuat: String, isi: String): PetaBuatan? = try {
            val ruas = kembangkan(isi).split(';')
            require(ruas.size == 6 && ruas[0] == FORMAT)
            val lebar = ruas[1].toInt()
            val tinggi = ruas[2].toInt()
            require(StandarPeta.ukuranSah(lebar) && StandarPeta.ukuranSah(tinggi))
            fun daftar(t: String) = if (t.isEmpty()) emptyList() else t.split(' ').map { it.split(',') }
            val titik = daftar(ruas[3]).map { (x, y) -> Titik(x.toInt(), y.toInt()) }
            require(titik.size <= StandarPeta.TITIK_MAKS)
            val tepi = StandarPeta.TEPI
            require(titik.all { it.x in tepi until lebar - tepi && it.y in tepi until tinggi - tepi })
            val kampung = daftar(ruas[4]).map { (k, x, y) -> TitikKampung(k, x.toInt(), y.toInt()) }
            val r = LetakKampung.JARI_TANAH
            require(kampung.size <= StandarPeta.KAMPUNG_MAKS && kampung.all { d ->
                d.x in r until lebar - r && d.y in r until tinggi - r && Nusantara.kampung.any { it.kode == d.kode }
            })
            require(kampung.map { it.kode }.toSet().size == kampung.size)
            val petak = ByteArray(lebar * tinggi)
            var i = 0
            var banyak = 0
            for (c in ruas[5]) {
                if (c in '0'..'9') { banyak = banyak * 10 + (c - '0'); require(banyak <= petak.size); continue }
                val u = requireNotNull(Ubin.dari(c)).ordinal.toByte()
                val n = maxOf(1, banyak)
                petak.fill(u, i, i + n)
                i += n
                banyak = 0
            }
            require(i == petak.size && banyak == 0)
            PetaBuatan(kode, judul, pembuat, lebar, tinggi, petak, titik, kampung)
        } catch (e: RuntimeException) {
            null
        } catch (e: DataFormatException) {
            null
        }

        private fun kembangkan(isi: String): String {
            val mentah = Base64.getDecoder().decode(isi)
            val i = Inflater()
            try {
                i.setInput(mentah)
                val hasil = ByteArrayOutputStream()
                val potong = ByteArray(8192)
                while (!i.finished()) {
                    val n = i.inflate(potong)
                    require(n > 0) { "terpotong" }
                    hasil.write(potong, 0, n)
                    require(hasil.size() <= ISI_MAKS) { "terlalu besar" }
                }
                return String(hasil.toByteArray(), Charsets.US_ASCII)
            } finally {
                i.end()
            }
        }
    }
}
