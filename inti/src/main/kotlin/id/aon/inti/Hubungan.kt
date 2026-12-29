package id.aon.inti

/** Kubu yang dipilih sebelum mulai atau terbentuk karena perdamaian. Nomor 0 = netral, melawan semua. */
object Tim {
    const val NETRAL = 0
    /** Banyaknya tim yang bisa dipilih sebelum mulai; yang terbentuk karena damai boleh lebih. */
    const val BANYAK = 8

    fun nama(tim: Int) = if (tim <= NETRAL) dwi("Netral", "Neutral") else dwi("Tim ${huruf(tim)}", "Team ${huruf(tim)}")
    fun huruf(tim: Int) = if (tim <= NETRAL) "" else ('A' + (tim - 1) % 26).toString()
}

/** Sebab sebuah kerajaan yang dijalankan komputer menolak damai; [teks] menyambung nama kerajaannya. */
enum class Penolakan(teks: Dwi) {
    TERAKHIR("tidak mau berdamai dengan lawan terakhirnya" en "will not make peace with its last enemy"),
    DENDAM("belum lupa perdamaian yang pernah kauingkari" en "has not forgotten the peace you once broke"),
    KUAT("merasa cukup kuat tanpa sekutu" en "feels strong enough without allies"),
    BANYAK_SEKUTU("menganggap persekutuannya sudah cukup besar" en "thinks its alliance is already big enough");

    val teks by teks
}

/**
 * Siapa berdamai dengan siapa. Damai selalu berlaku dua arah dan disetujui keduanya; bermusuhan cukup
 * dinyatakan satu pihak, dan baru berlaku [LAMA_RETAK] detik kemudian. Yang berdamai tidak saling
 * menyerang, saling membukakan gerbang, dan berbagi pandangan.
 *
 * [tim] hanya sebutannya: yang setim pasti saling berdamai, tetapi yang berdamai belum tentu setim.
 */
internal class Hubungan(private val p: Permainan) {
    private val n = p.pihak.size
    /** Satu bit untuk tiap kerajaan yang berdamai dengan pihak itu, termasuk dirinya sendiri. */
    val kawan = IntArray(n) { a -> var bit = 0; for (b in 0 until n) if (a == b || setim(a, b)) bit = bit or (1 shl b); bit }
    val tim = IntArray(n) { p.susunan.peserta[it].tim }
    /** Sisa detik tawaran damai, sisa detik sebelum permusuhan yang dinyatakan berlaku, dan jeda sebelum boleh mengajukan lagi; dari a kepada b di [a * n + b]. */
    val tawaran = FloatArray(n * n)
    val retak = FloatArray(n * n)
    val jeda = FloatArray(n * n)
    /** Kapan a dan b berdamai di tengah permainan, dan kapan a terakhir mengingkari damainya dengan b; kurang dari nol = tidak pernah. */
    val sejak = FloatArray(n * n) { -1f }
    val ingkar = FloatArray(n * n) { -1f }
    /** Pernah ada yang bermusuhan: tanpa itu tidak ada yang bisa dimenangkan. */
    var bersaing = adaMusuh()

    private fun setim(a: Int, b: Int) = p.susunan.peserta.let { it[a].tim > 0 && it[a].tim == it[b].tim }

    private fun adaMusuh() = kawan.any { it != (1 shl n) - 1 }

    fun damai(a: Int, b: Int) = a == b || a in 0 until n && b in 0 until n && kawan[a] ushr b and 1 != 0

    private fun berdiri(a: Int) = a in 0 until n && !p.pihak[a].kalah

    fun alasanTidakBisaDamai(a: Int, b: Int): String? = when {
        !p.susunan.aturan.gantiTim -> TETAP
        a == b || !berdiri(a) || !berdiri(b) -> dwi("Kerajaannya sudah runtuh", "That kingdom has already fallen")
        damai(a, b) && retakAntara(a, b) <= 0f -> dwi("Sudah berdamai", "Already at peace")
        tawaran[a * n + b] > 0f -> dwi("Menunggu jawabannya", "Waiting for their answer")
        // Yang sudah ditawari tinggal menyetujuinya.
        tawaran[b * n + a] <= 0f && jeda[a * n + b] > 0f -> dwi("Bisa diajukan lagi dalam ${lamaMain(jeda[a * n + b] + 1f)}", "Can be offered again in ${lamaMain(jeda[a * n + b] + 1f)}")
        else -> null
    }

    fun alasanTidakBisaMusuh(a: Int, b: Int): String? = when {
        !p.susunan.aturan.gantiTim -> TETAP
        a == b || !berdiri(a) || !berdiri(b) -> dwi("Kerajaannya sudah runtuh", "That kingdom has already fallen")
        !damai(a, b) -> dwi("Sudah bermusuhan", "Already at war")
        retakAntara(a, b) > 0f -> dwi("Permusuhannya sudah dinyatakan", "War has already been declared")
        else -> null
    }

    /** Sisa detik sampai [a] dan [b] kembali bermusuhan, siapa pun yang menyatakannya; 0 = tidak ada. */
    fun retakAntara(a: Int, b: Int) = maxOf(retak[a * n + b], retak[b * n + a])

    /** [a] menawarkan damai kepada [b]; bila [b] sudah lebih dulu menawarkannya, langsung berlaku. */
    fun ajukan(a: Int, b: Int): Boolean {
        if (p.hasil != null || alasanTidakBisaDamai(a, b) != null) return false
        if (tawaran[b * n + a] > 0f) return jawab(a, b, true)
        tawaran[a * n + b] = LAMA_TAWARAN
        catat(Bunyi.DAMAI_DIAJUKAN, a, b)
        return true
    }

    /** [a] menjawab tawaran damai dari [b]. */
    fun jawab(a: Int, b: Int, terima: Boolean, sebab: Penolakan? = null): Boolean {
        if (p.hasil != null || a == b || !berdiri(a) || !berdiri(b) || tawaran[b * n + a] <= 0f) return false
        tawaran[b * n + a] = 0f
        if (terima) damaikan(a, b)
        else {
            jeda[b * n + a] = JEDA_DITOLAK
            catat(Bunyi.DAMAI_DITOLAK, a, b, sebab)
        }
        return true
    }

    /** [a] menyatakan bermusuhan dengan [b]. */
    fun musuhi(a: Int, b: Int): Boolean {
        if (p.hasil != null || alasanTidakBisaMusuh(a, b) != null) return false
        retak[a * n + b] = LAMA_RETAK
        ingkar[a * n + b] = p.waktu
        catat(Bunyi.DAMAI_RETAK, a, b)
        return true
    }

    fun majukan(detik: Float) {
        if (!p.susunan.aturan.gantiTim) return
        for (i in jeda.indices) if (jeda[i] > 0f) jeda[i] = maxOf(0f, jeda[i] - detik)
        for (a in 0 until n) for (b in 0 until n) {
            val i = a * n + b
            if (tawaran[i] > 0f) {
                tawaran[i] = maxOf(0f, tawaran[i] - detik)
                if (tawaran[i] <= 0f) { jeda[i] = JEDA_DITOLAK; catat(Bunyi.DAMAI_DITOLAK, b, a) }
            }
            if (retak[i] > 0f) {
                retak[i] = maxOf(0f, retak[i] - detik)
                if (retak[i] <= 0f) pecah(a, b)
            }
        }
    }

    private fun damaikan(a: Int, b: Int) {
        kawan[a] = kawan[a] or (1 shl b)
        kawan[b] = kawan[b] or (1 shl a)
        for (i in intArrayOf(a * n + b, b * n + a)) { tawaran[i] = 0f; retak[i] = 0f; jeda[i] = 0f; sejak[i] = p.waktu }
        satukan(a, b)
        catat(Bunyi.DAMAI, a, b)
        p.hubunganBerubah(a, b)
    }

    private fun pecah(a: Int, b: Int) {
        kawan[a] = kawan[a] and (1 shl b).inv()
        kawan[b] = kawan[b] and (1 shl a).inv()
        for (i in intArrayOf(a * n + b, b * n + a)) { retak[i] = 0f; tawaran[i] = 0f; sejak[i] = -1f }
        bersaing = true
        if (tim[a] != Tim.NETRAL && tim[a] == tim[b]) {
            // Yang mengingkari keluar dari timnya; tim yang tinggal seorang bubar.
            val lama = tim[a]
            tim[a] = Tim.NETRAL
            if (tim.count { it == lama } == 1) tim[tim.indexOf(lama)] = Tim.NETRAL
        }
        catat(Bunyi.BERMUSUHAN, a, b)
        p.hubunganBerubah(a, b)
    }

    private fun setimDengan(a: Int) = if (tim[a] == Tim.NETRAL) listOf(a) else (0 until n).filter { tim[it] == tim[a] && (it == a || berdiri(it)) }

    /** Dua kerajaan yang baru berdamai menjadi satu tim bila semua anggota keduanya sudah saling berdamai. */
    private fun satukan(a: Int, b: Int) {
        if (tim[a] != Tim.NETRAL && tim[a] == tim[b]) return
        val semua = setimDengan(a) + setimDengan(b)
        if (semua.any { x -> semua.any { y -> !damai(x, y) } }) return
        val baru = listOf(tim[a], tim[b]).filter { it != Tim.NETRAL }.minOrNull() ?: (1..n + Tim.BANYAK).first { it !in tim }
        val lama = setOf(tim[a], tim[b]) - Tim.NETRAL
        for (i in 0 until n) if (i == a || i == b || tim[i] in lama) tim[i] = baru
    }

    /** Semua yang masih berdiri sudah saling berdamai, sesudah ada yang bermusuhan: perangnya selesai. */
    fun usai(): Boolean {
        val hidup = (0 until n).filter(::berdiri)
        return bersaing && hidup.isNotEmpty() && hidup.all { a -> hidup.all { b -> a == b || damai(a, b) && retakAntara(a, b) <= 0f } }
    }

    /** Kerajaan [nomor] runtuh: tawaran dan pernyataannya tidak berlaku lagi, dan ia tidak lagi menghalangi yang lain bersatu. */
    fun lepaskan(nomor: Int) {
        for (o in 0 until n) for (i in intArrayOf(nomor * n + o, o * n + nomor)) { tawaran[i] = 0f; retak[i] = 0f }
        for (a in 0 until n) for (b in a + 1 until n) if (berdiri(a) && berdiri(b) && damai(a, b)) satukan(a, b)
    }

    private fun catat(bunyi: Bunyi, a: Int, b: Int, sebab: Penolakan? = null) = p.pihak[a].candi.let { p.catat(bunyi, it.x.toFloat(), it.y.toFloat(), a, b, sebab) }

    fun tulis(k: Penulis) {
        for (i in 0 until n) { k.bulat(kawan[i]); k.bulat(tim[i]) }
        k.benar(bersaing)
        if (!p.susunan.aturan.gantiTim) return
        for (isi in arrayOf(tawaran, retak, jeda, sejak, ingkar)) for (v in isi) k.pecahan(v)
    }

    fun baca(k: Pembaca) {
        for (i in 0 until n) { kawan[i] = k.bulat(); tim[i] = k.bulat() }
        bersaing = k.benar()
        if (!p.susunan.aturan.gantiTim) return
        for (isi in arrayOf(tawaran, retak, jeda, sejak, ingkar)) for (i in isi.indices) isi[i] = k.pecahan()
    }

    companion object {
        /** Tawaran damai yang tidak dijawab selama ini dianggap ditolak. */
        const val LAMA_TAWARAN = 60f
        /** Jeda sejak permusuhan dinyatakan sampai berlaku, supaya pasukan yang bertamu tidak menyerang tiba-tiba. */
        const val LAMA_RETAK = 30f
        const val JEDA_DITOLAK = 90f
        val TETAP get() = dwi("Tim tidak bisa diubah di permainan ini", "Teams cannot change in this game")
    }
}

/** Kerajaan [a] dan [b] boleh saling menyerang. Hewan liar bermusuhan dengan semuanya. */
fun Permainan.bermusuhan(a: Int, b: Int) = !hubungan.damai(a, b)

/** Tim kerajaan [nomor] sekarang, lihat [Tim]. */
fun Permainan.tim(nomor: Int = sudut) = hubungan.tim[nomor]

/** Lawan kerajaan [nomor] yang masih berdiri. */
fun Permainan.lawanDari(nomor: Int = sudut): List<Int> = (0 until banyakPihak).filter { bermusuhan(nomor, it) && !kalah(it) }

/** Kerajaan [nomor] termasuk pemenangnya. Yang sudah runtuh ikut menang bila timnya menang. */
fun Permainan.menang(nomor: Int): Boolean {
    if (hasil == null) return false
    if (!kalah(nomor)) return true
    val t = tim(nomor)
    return t != Tim.NETRAL && (0 until banyakPihak).any { !kalah(it) && tim(it) == t }
}

/** Kerajaan [a] sedang menunggu jawaban damai dari [b]: sisa detiknya, atau 0. */
fun Permainan.tawaranDamai(a: Int, b: Int) = if (a == b) 0f else hubungan.tawaran[a * banyakPihak + b]

/** Sisa detik sampai damai antara [a] dan [b] berakhir; 0 bila tidak ada yang mengingkarinya. */
fun Permainan.sisaDamai(a: Int, b: Int) = if (a == b) 0f else hubungan.retakAntara(a, b)

/** null bila kerajaan [nomor] bisa menawarkan damai kepada [ke] (atau menyetujui tawarannya); selain itu alasannya. */
fun Permainan.alasanTidakBisaDamai(ke: Int, nomor: Int = sudut) = hubungan.alasanTidakBisaDamai(nomor, ke)

/** null bila kerajaan [nomor] bisa menyatakan bermusuhan dengan [ke]; selain itu alasannya. */
fun Permainan.alasanTidakBisaMusuh(ke: Int, nomor: Int = sudut) = hubungan.alasanTidakBisaMusuh(nomor, ke)

/** Berdamai dengan [ke] mengakhiri permainan: tidak ada lagi yang bermusuhan sesudahnya. */
fun Permainan.damaiMengakhiri(ke: Int, nomor: Int = sudut): Boolean {
    val hidup = (0 until banyakPihak).filter { !kalah(it) }
    return hidup.all { a -> hidup.all { b -> a == b || a == nomor && b == ke || a == ke && b == nomor || !bermusuhan(a, b) && sisaDamai(a, b) <= 0f } }
}

/** Keadaan satu kerajaan untuk layar statistik. */
class Statistik internal constructor(p: Permainan, val nomor: Int) {
    private val s = p.pihak[nomor]
    private val hidup = s.unit.filter { it.nyawa > 0 && !it.pegawai }
    val kalah = s.kalah
    val zaman = s.zaman
    val sedangNaik = s.naik >= 0f && !kalah
    /** Tempat unit yang terisi dan yang tersedia dari rumah dan istananya. */
    val penduduk = if (kalah) 0 else s.penduduk
    val kapasitas = if (kalah) 0 else s.kapasitas
    val warga = hidup.count { !it.prajurit }
    val pasukan = hidup.count { (it.tempur || it.jenis.khusus) && !it.jenis.laut }
    val kapal = hidup.count { it.jenis.laut }
    val bangunan = s.gedung.count { it.selesai && !it.runtuh && !it.jenis.dinding }
    val kampung = p.kampung.count { it.pemegang == nomor }
    val kekuatan = p.kekuatan(nomor)
    val tim = p.tim(nomor)
}

fun Permainan.statistik(nomor: Int) = Statistik(this, nomor)
