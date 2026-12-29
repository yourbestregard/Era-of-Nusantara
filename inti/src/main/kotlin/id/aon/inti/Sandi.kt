package id.aon.inti

import kotlin.math.floor
import kotlin.math.roundToInt

/** Yang dilakukan telik sandi di dalam bangunan lawan. */
enum class Siasat {
    /** Mengambil sebagian emas yang disimpan di sana. */
    CURI,
    /** Bangunannya berhenti bekerja sebentar. */
    KACAU,
    /** Melihat semua yang dilihat kerajaan itu. */
    INTIP,
}

/**
 * Telik sandi dan anjing penjaga. Telik sandi tampak seperti prajurit kerajaan yang didekatinya,
 * sehingga tidak diserang siapa pun, sampai penyamarannya terbongkar: diendus anjing, berlama-lama di
 * dekat menara, atau diperiksa pasukan dari dekat. Di samping bangunan lawan ia menyusup masuk dan
 * tidak kembali.
 */
internal class Sandi(private val p: Permainan) {

    fun majukan(detik: Float) {
        for (s in p.pihak) {
            for (b in s.gedung) if (b.kacau > 0f) b.kacau = maxOf(0f, b.kacau - detik)
            for (i in s.mengintip.indices) if (s.mengintip[i] > 0f) s.mengintip[i] = maxOf(0f, s.mengintip[i] - detik)
        }
        for (s in p.pihak) for (w in s.unit) if (w.jenis == JenisUnit.TELIK_SANDI && w.nyawa > 0 && !w.tidur) awasi(w, detik)
        val sedetik = floor(p.waktu) != floor(p.waktu - detik)
        for (s in p.pihak) for (w in s.unit) w.memeriksa?.let { if (w.jenis == JenisUnit.TABIB) p.pengobatan.ikuti(w, it, sedetik) else datangi(w, it, sedetik) }
    }

    /** [w] mendatangi [o] yang mencurigakan, mengikutinya bila ia berjalan, lalu menyerangnya begitu dikenali. */
    private fun datangi(w: Warga, o: Warga, sedetik: Boolean) {
        if (o.nyawa <= 0 || !p.bermusuhan(w.pihak, o.pihak)) { w.memeriksa = null; return }
        val jarak = hypot(o.x - w.x, o.y - w.y)
        if (jarak <= JARAK_PERIKSA) bongkar(o, w.pihak)
        if (o.terbongkar) { p.suruhSerang(listOf(w), o, null); return }
        val (tx, ty) = w.jalur.lastOrNull() ?: (w.x to w.y)
        if (!sedetik || hypot(o.x - tx, o.y - ty) <= 2f) return
        p.berangkatkan(listOf(w), floor(o.x).toInt(), floor(o.y).toInt())
        w.memeriksa = o
    }

    /** Anjing, menara, dan penjaga di sekitar telik sandi [w]. */
    private fun awasi(w: Warga, detik: Float) {
        val anjing = pengendus(w)
        if (anjing != null) return bongkar(w, anjing.pihak)
        if (w.terbongkar) return
        var curiga = 0f
        var oleh = -1
        for (s in p.pihak) {
            if (s.kalah || !p.bermusuhan(s.nomor, w.pihak)) continue
            val laju = when {
                s.gedung.any { it.jenis == JenisBangunan.MENARA && it.selesai && !it.runtuh && it.kacau <= 0f && jarak(w, it) <= JARI_MENARA } -> 1f
                !s.manusia && s.kesulitan.curiga > 0f && dijaga(w, s) -> LAMA_MENARA / s.kesulitan.curiga
                else -> 0f
            }
            if (laju > curiga) { curiga = laju; oleh = s.nomor }
        }
        if (oleh < 0) { w.tersorot = maxOf(0f, w.tersorot - detik * PUDAR); return }
        w.tersorot += detik * curiga
        if (w.tersorot >= LAMA_MENARA) bongkar(w, oleh)
    }

    private fun jarak(w: Warga, b: Bangunan) = hypot(b.x + 0.5f - w.x, b.y + 0.5f - w.y)

    /** Anjing lawan terdekat yang mencium [w]. */
    private fun pengendus(w: Warga): Warga? {
        var hasil: Warga? = null
        var dekat = JARAK_ENDUS
        p.sekitar(w.x, w.y, JARAK_ENDUS) { o ->
            if (o.jenis == JenisUnit.ANJING && o.nyawa > 0 && !o.tidur && p.bermusuhan(o.pihak, w.pihak)) {
                val jarak = hypot(o.x - w.x, o.y - w.y)
                if (jarak <= dekat && (jarak < dekat || hasil == null || o.id < hasil!!.id)) { dekat = jarak; hasil = o }
            }
        }
        return hasil
    }

    /** Komputer yang cermat ikut curiga: [w] di dalam kota [s] dan ada pasukannya yang melihat. */
    private fun dijaga(w: Warga, s: Pihak): Boolean {
        if (s.gedung.none { !it.runtuh && !it.jenis.dinding && jarak(w, it) <= JARI_KOTA }) return false
        p.sekitar(w.x, w.y, JARI_PENJAGA) { o ->
            if (o.pihak == s.nomor && o.berbaris && o.nyawa > 0 && !o.tidur && hypot(o.x - w.x, o.y - w.y) <= JARI_PENJAGA) return true
        }
        return false
    }

    /** Pasukan [regu] mendatangi [w] yang mencurigakan; true = cukup dekat untuk mengenalinya. */
    fun periksa(regu: List<Warga>, w: Warga): Boolean {
        val o = regu.firstOrNull { it.tempur && it.nyawa > 0 && hypot(it.x - w.x, it.y - w.y) <= JARAK_PERIKSA } ?: return false
        bongkar(w, o.pihak)
        return true
    }

    /** Penyamaran [w] terbongkar oleh kerajaan [oleh]; sesudah [LAMA_TERBONGKAR] detik ia menyamar lagi. */
    fun bongkar(w: Warga, oleh: Int) {
        if (!w.terbongkar) p.catat(Kejadian(Bunyi.TELIK_TERBONGKAR, w.x, w.y, w.pihak, oleh, satuan = w.jenis))
        w.ketahuan = LAMA_TERBONGKAR
        w.tersorot = 0f
    }

    // ---------- menyusup ----------

    /** null bila [b] tidak bisa disusupi. */
    fun siasat(b: Bangunan): Siasat? = when (b.jenis) {
        JenisBangunan.CANDI, JenisBangunan.LUMBUNG, JenisBangunan.PASAR -> Siasat.CURI
        JenisBangunan.BARAK, JenisBangunan.DERMAGA, JenisBangunan.BENGKEL, JenisBangunan.BALAI_TABIB, JenisBangunan.MENARA, JenisBangunan.KANDANG_KUDA -> Siasat.KACAU
        JenisBangunan.ISTANA, JenisBangunan.RUMAH -> Siasat.INTIP
        else -> null
    }

    fun bisaMasuk(w: Warga, b: Bangunan) = p.bermusuhan(w.pihak, b.pihak) && b.selesai && !b.runtuh && siasat(b) != null && !p.terhalang(w, b)

    /** [w] sudah di samping [b] dan masuk. Selagi penyamarannya terbongkar pintunya dijaga: ia harus menunggu. */
    fun susup(w: Warga, b: Bangunan) {
        val siasat = siasat(b)
        if (siasat == null || !b.selesai || !p.bermusuhan(w.pihak, b.pihak)) { p.batalkan(w); return }
        if (w.terbongkar) return
        val s = p.pihak[w.pihak]
        val korban = p.pihak[b.pihak]
        var jumlah = 0
        when (siasat) {
            Siasat.CURI -> {
                val emas = Sumber.EMAS.ordinal
                jumlah = minOf(CURIAN_TERBANYAK, korban.stok[emas].coerceAtLeast(0) * PERSEN_CURIAN / 100)
                korban.stok[emas] -= jumlah
                s.stok[emas] += jumlah
                s.catatan.curian += jumlah
            }
            Siasat.KACAU -> { b.kacau = LAMA_KACAU; jumlah = LAMA_KACAU.toInt() }
            Siasat.INTIP -> { s.mengintip[b.pihak] = LAMA_INTIP; jumlah = LAMA_INTIP.toInt() }
        }
        p.catat(Kejadian(Bunyi.SUSUP, b.x + 0.5f, b.y + 0.5f, b.pihak, w.pihak, siasat, jumlah, w.jenis, b.jenis))
        w.menyusup = true
        w.nyawa = 0
        w.jalur.clear()
        w.incaranGedung = null
    }

    // ---------- anjing penjaga ----------

    /** Anjing [w] baru saja melihat sasarannya. */
    fun gonggong(w: Warga) {
        val o = w.incaran
        if (w.jenis != JenisUnit.ANJING || o == null || w.jedaGonggong > 0f) return
        w.jedaGonggong = JEDA_GONGGONG
        // Yang mengendap-endap atau menyamar disebutkan, supaya pemiliknya tahu apa yang datang.
        val tersembunyi = o.jenis == JenisUnit.TELIK_SANDI || o.padam
        p.catat(Kejadian(Bunyi.GONGGONG, w.x, w.y, w.pihak, o.pihak, jumlah = if (tersembunyi) 1 else 0, satuan = o.jenis))
    }

    companion object {
        /** Anjing mencium telik sandi dan pasukan tanpa obor sejauh ini, dan melihat lawan lain sejauh [PANDANG_ANJING]. */
        const val JARAK_ENDUS = 6f
        const val PANDANG_ANJING = 6.5f
        private const val JEDA_GONGGONG = 7f
        /** Anjing tidak mengejar lebih jauh dari ini dari pos jaganya. */
        const val JARAK_KEJAR = 10f
        /** Selama sekian detik di dalam jarak ini dari menara, telik sandi terbongkar; kecurigaannya memudar di luarnya. */
        const val JARI_MENARA = 5f
        const val LAMA_MENARA = 3f
        private const val PUDAR = 0.5f
        /** Sekian detik ia dikenali semua orang, lalu menyamar lagi. */
        const val LAMA_TERBONGKAR = 8f
        /** Pasukan yang disuruh memeriksanya mengenalinya dari sedekat ini. */
        const val JARAK_PERIKSA = 4f
        private const val JARI_KOTA = 6f
        private const val JARI_PENJAGA = 6f
        const val PERSEN_CURIAN = 15
        const val CURIAN_TERBANYAK = 250
        const val LAMA_KACAU = 45f
        const val LAMA_INTIP = 60f
    }
}

/** Kerajaan yang pakaiannya ditiru telik sandi [w]: musuhnya yang kotanya paling dekat. */
fun Permainan.samaran(w: Warga): Int = pihak.filter { !it.kalah && bermusuhan(it.nomor, w.pihak) }
    .minWithOrNull(compareBy<Pihak> { hypot(it.candi.x + 0.5f - w.x, it.candi.y + 0.5f - w.y) }.thenBy { it.nomor })?.nomor ?: w.pihak

/** Pemilik [w] menurut mata kerajaan [nomor]: telik sandi lawan yang menyamar tampak sebagai prajurit kerajaan yang ditirunya. Sekutunya dan penonton melihat yang sebenarnya. */
fun Permainan.pemilikTampak(w: Warga, nomor: Int = sudut) = if (w.tersamar(nomor) && bermusuhan(w.pihak, nomor) && !penonton && !kalah(nomor)) samaran(w) else w.pihak

/** Nyawa dan nyawa penuh [w] menurut mata kerajaan [nomor]; yang menyamar tampak sekuat prajurit kerajaan yang ditirunya. */
fun Permainan.nyawaTampak(w: Warga, nomor: Int = sudut): Pair<Int, Int> {
    val tiruan = pemilikTampak(w, nomor)
    if (tiruan == w.pihak) return w.nyawa to w.nyawaPenuh
    val penuh = JenisUnit.PRAJURIT.let { (it.nyawa + it.nyawaZaman * pihak[tiruan].zaman.ordinal) * pihak[tiruan].kelebihan.nyawa(it) }.roundToInt()
    return maxOf(1, penuh * w.nyawa / w.nyawaPenuh) to penuh
}

/** Seberapa dekat penyamaran [w] dengan terbongkar, 0..1. */
fun Permainan.curiga(w: Warga) = if (w.jenis == JenisUnit.TELIK_SANDI) (w.tersorot / Sandi.LAMA_MENARA).coerceIn(0f, 1f) else 0f

/** Telik sandi [w] bisa menyusup ke [b] sekarang; false juga bila semua jalannya tertutup pagar. */
fun Permainan.bisaMenyusup(w: Warga, b: Bangunan) = w.jenis == JenisUnit.TELIK_SANDI && sandi.bisaMasuk(w, b)

/** Yang dilakukan telik sandi bila menyusup ke [b]; null = tidak bisa disusupi. */
fun Permainan.siasat(b: Bangunan): Siasat? = sandi.siasat(b)

/** Kerajaan yang sedang diintip kerajaan [nomor], beserta sisa detiknya. */
fun Permainan.diintip(nomor: Int = sudut): List<Pair<Int, Float>> =
    pihak.filter { pihak[nomor].mengintip[it.nomor] > 0f && !it.kalah }.map { it.nomor to pihak[nomor].mengintip[it.nomor] }

/** Persediaan kerajaan [nomor]; hanya untuk ditampilkan kepada yang mengintipnya. */
fun Permainan.stokMilik(nomor: Int, jenis: Sumber) = pihak[nomor].stok[jenis.ordinal]
