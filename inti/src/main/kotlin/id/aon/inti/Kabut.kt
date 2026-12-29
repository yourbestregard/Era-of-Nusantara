package id.aon.inti

/**
 * Yang diketahui tiap kerajaan tentang sekitarnya. Yang berdamai berbagi pandangan. Satu bit per kerajaan di tiap petak: [terang] =
 * sedang terlihat, [didatangi] = pernah terlihat. Dihitung ulang tiap [SELANG] detik permainan untuk
 * semua kerajaan, sebab komputer dan pasukan yang mengendap-endap memakainya juga.
 *
 * Malam hari pandangan menyempit. Orang yang membawa obor tetap tampak dari jauh ([jauh]); yang
 * memadamkan obornya baru ketahuan dari dekat, atau di dekat cahaya obor kota dan menara lawannya.
 */
class Kabut internal constructor(private val p: Permainan) {
    private val lebar = p.peta.lebar
    private val tinggi = p.peta.tinggi
    private var terang = IntArray(lebar * tinggi)
    private var jauh = terang
    private val didatangi = IntArray(lebar * tinggi)
    internal var jeda = 0f
    /** Bertambah tiap kali pandangannya dihitung ulang, supaya layar tahu kapan menggambar ulang. */
    var urutan = 0
        private set

    /** Petak (x, y) sedang terlihat kerajaan [nomor]. */
    fun terlihat(x: Int, y: Int, nomor: Int) = ada(terang, x, y, nomor)
    /** Petak (x, y) sudah pernah terlihat kerajaan [nomor]. */
    fun pernah(x: Int, y: Int, nomor: Int) = ada(didatangi, x, y, nomor)
    internal fun tampakDariJauh(x: Int, y: Int, nomor: Int) = ada(jauh, x, y, nomor)

    private fun ada(isi: IntArray, x: Int, y: Int, nomor: Int) =
        x in 0 until lebar && y in 0 until tinggi && isi[y * lebar + x] and (1 shl nomor) != 0

    /** Sejak awal tiap kerajaan mengenal tanah di sekitar kotanya. */
    internal fun mulai() {
        for (s in p.pihak) if (s.gedung.isNotEmpty()) sorot(didatangi, s.candi.x, s.candi.y, JARI_KENAL, p.hubungan.kawan[s.nomor])
        hitung()
        catatDidatangi()
    }

    internal fun majukan(detik: Float) {
        jeda += detik
        if (jeda < SELANG) return
        jeda -= SELANG
        hitung()
        catatDidatangi()
        for (s in p.pihak) {
            for (w in s.unit) kenali(w)
            for (b in s.gedung) kenali(b)
        }
    }

    /** Pandangan semua kerajaan menurut letak orang dan bangunannya sekarang. */
    internal fun hitung() {
        urutan++
        terang.fill(0)
        val gelap = p.malam
        jauh = if (!gelap) terang else if (jauh === terang) IntArray(terang.size) else jauh.also { it.fill(0) }
        for (s in p.pihak) {
            if (s.kalah) continue
            // Yang berdamai melihat apa pun yang ia lihat, begitu pula yang mengintipnya lewat telik sandi.
            var bit = p.hubungan.kawan[s.nomor]
            for (o in p.pihak) if (!o.kalah && o.mengintip[s.nomor] > 0f) bit = bit or p.hubungan.kawan[o.nomor]
            fun lihat(x: Int, y: Int, jari: Int) {
                sorot(jauh, x, y, jari, bit)
                if (gelap) sorot(terang, x, y, (jari * MALAM + 0.5f).toInt(), bit)
            }
            for (w in s.unit) if (w.nyawa > 0 && !w.tidur) lihat(w.x.toInt(), w.y.toInt(), jari(w))
            for (b in s.gedung) if (!b.runtuh) lihat(b.x, b.y, jari(b))
        }
        for (k in p.kampung) if (k.pemegang >= 0) sorot(terang, k.x.toInt(), k.y.toInt(), JARI_KAMPUNG, p.hubungan.kawan[k.pemegang])
    }

    private fun catatDidatangi() { for (i in terang.indices) if (terang[i] != 0) didatangi[i] = didatangi[i] or terang[i] }

    private fun sorot(isi: IntArray, x: Int, y: Int, jari: Int, bit: Int) {
        val baris = SETENGAH[jari]
        for (dy in -jari..jari) {
            val ty = y + dy
            if (ty !in 0 until tinggi) continue
            val r = baris[if (dy < 0) -dy else dy]
            for (i in ty * lebar + maxOf(0, x - r)..ty * lebar + minOf(lebar - 1, x + r)) isi[i] = isi[i] or bit
        }
    }

    private fun kenali(b: Bangunan) {
        for (dy in -b.setengahY..b.setengahY) for (dx in -b.setengahX..b.setengahX) {
            val x = b.x + dx
            val y = b.y + dy
            if (x in 0 until lebar && y in 0 until tinggi) b.dikenal = b.dikenal or terang[y * lebar + x]
        }
    }

    private fun kenali(w: Warga) {
        if (w.tidur || w.nyawa <= 0) return
        val i = w.y.toInt() * lebar + w.x.toInt()
        if (!w.padam) {
            w.dikenal = w.dikenal or jauh[i]
            return
        }
        w.tampakOleh = if (w.ketahuan > 0f) SEMUA else penglihat(w)
        w.tersorot = if (w.tampakOleh and p.hubungan.kawan[w.pihak].inv() == 0) 0f else w.tersorot + SELANG
        w.dikenal = w.dikenal or w.tampakOleh
    }

    /** Kerajaan mana saja yang memergoki [w] yang berjalan tanpa obor. */
    private fun penglihat(w: Warga): Int {
        var hasil = p.hubungan.kawan[w.pihak]
        p.sekitar(w.x, w.y, Sandi.JARAK_ENDUS) { o ->
            // Anjing menciumnya dari jauh, walaupun gelap.
            if (o.nyawa > 0 && !o.tidur && hypot(o.x - w.x, o.y - w.y) <= if (o.jenis == JenisUnit.ANJING) Sandi.JARAK_ENDUS else JARAK_PERGOK) hasil = hasil or p.hubungan.kawan[o.pihak]
        }
        for (s in p.pihak) {
            val bit = p.hubungan.kawan[s.nomor]
            if (hasil and bit == bit || s.kalah) continue
            if (p.kota.oborMilik(s).any { it.nyala && hypot(it.x - w.x, it.y - w.y) <= CAHAYA_OBOR } ||
                s.gedung.any { it.jenis == JenisBangunan.MENARA && it.selesai && !it.runtuh && hypot(it.x + 0.5f - w.x, it.y + 0.5f - w.y) <= CAHAYA_MENARA }
            ) hasil = hasil or bit
        }
        return hasil
    }

    /** Petak yang sudah didatangi, dipadatkan: petak yang bersebelahan biasanya bernilai sama. */
    internal fun tulis(k: Penulis) {
        k.pecahan(jeda)
        var i = 0
        while (i < didatangi.size) {
            var j = i + 1
            while (j < didatangi.size && didatangi[j] == didatangi[i]) j++
            k.bulat(j - i)
            k.bulat(didatangi[i])
            i = j
        }
    }

    internal fun baca(k: Pembaca) {
        jeda = k.pecahan()
        var i = 0
        while (i < didatangi.size) {
            val n = k.bulat()
            val isi = k.bulat()
            if (n <= 0) return
            didatangi.fill(isi, i, minOf(didatangi.size, i + n))
            i += n
        }
    }

    companion object {
        const val SELANG = 0.5f
        /** Bagian jarak pandang yang tersisa di malam hari. */
        const val MALAM = 0.65f
        /** Pasukan tanpa obor ketahuan sedekat ini, atau sedekat ini dari obor dan menara lawannya. */
        const val JARAK_PERGOK = 3f
        const val CAHAYA_OBOR = 3.5f
        const val CAHAYA_MENARA = 6f
        private const val JARI_KENAL = 24
        private const val JARI_KAMPUNG = 8
        private const val SEMUA = -1

        /** Setengah lebar lingkaran di tiap barisnya, untuk tiap jari-jari. */
        private val SETENGAH = Array(JARI_KENAL + 1) { r ->
            IntArray(r + 1) { dy ->
                var x = 0
                while ((x + 1) * (x + 1) + dy * dy <= r * r + r) x++
                x
            }
        }

        /** Jarak pandang di siang hari, dalam petak. */
        fun jari(w: Warga) = when {
            w.jenis.laut -> if (w.jenis == JenisUnit.PERAHU) 7 else 10
            w.jenis.khas?.berkuda == true || w.jenis == JenisUnit.ANJING -> 10
            w.jenis.jarakJauh -> 9
            w.tempur -> 8
            else -> 7
        }

        fun jari(b: Bangunan) = if (!b.selesai) 3 else when (b.jenis) {
            JenisBangunan.CANDI -> 13
            JenisBangunan.MENARA -> 13
            JenisBangunan.ISTANA, JenisBangunan.DERMAGA -> 10
            else -> if (b.jenis.dinding) 2 else 7
        }
    }
}

/** Kerajaan [nomor] melihat semuanya: kabutnya dimatikan, permainannya usai, ia hanya menonton, atau memakai cheat. */
fun Permainan.tanpaKabut(nomor: Int = sudut) = !susunan.aturan.kabut || penonton || hasil != null || kalah(nomor) || pihak[nomor].nyala(Cheat.PETA)

/** Kerajaan [nomor] sedang melihat orang, kapal, atau hewan [w]. */
fun Permainan.tampak(w: Warga, nomor: Int = sudut): Boolean {
    if (w.pihak == nomor || penonton) return true
    if (w.tersembunyi(nomor)) return false
    if (tanpaKabut(nomor)) return true
    return if (w.jenis.liar) kabut.terlihat(w.x.toInt(), w.y.toInt(), nomor) else kabut.tampakDariJauh(w.x.toInt(), w.y.toInt(), nomor)
}

/** Kerajaan [nomor] sudah pernah melihat bangunan [b]. */
fun Permainan.tampak(b: Bangunan, nomor: Int = sudut) = b.pihak == nomor || b.dikenal and (1 shl nomor) != 0 || tanpaKabut(nomor)

/** Kerajaan [nomor] sedang melihat titik (x, y). */
fun Permainan.terlihat(x: Float, y: Float, nomor: Int = sudut) = tanpaKabut(nomor) || kabut.terlihat(x.toInt(), y.toInt(), nomor)

/** Kerajaan [nomor] sudah pernah melihat titik (x, y). */
fun Permainan.dikenal(x: Float, y: Float, nomor: Int = sudut) = tanpaKabut(nomor) || kabut.pernah(x.toInt(), y.toInt(), nomor)

/** Obor hanya dibawa sejak hari mulai gelap. */
val Permainan.bisaPadamkanObor get() = saatObor

/** Padamkan atau nyalakan lagi obor pasukan [regu]; mengembalikan banyaknya yang berubah. */
internal fun Permainan.padamkan(regu: List<Warga>, padam: Boolean): Int {
    if (!bisaPadamkanObor) return 0
    var n = 0
    for (w in regu) if (w.tempur && !w.pegawai && w.jenis != JenisUnit.ANJING && w.padam != padam) {
        w.padam = padam
        // Yang sedang dilihat lawannya tetap terlihat sampai pandangan dihitung lagi.
        w.tampakOleh = -1
        w.tersorot = Sergapan.TERLAMBAT
        n++
    }
    return n
}

/** Menyergap dari gelap. */
object Sergapan {
    /** Pengali laju pasukan yang berjalan tanpa obor. */
    const val LAJU = 0.8f
    /** Pengali serangan pertama yang datang dari gelap. */
    const val DAYA = 1.5f
    /** Sesudah menyerang, ia terlihat selama sekian detik. */
    const val KETAHUAN = 5f
    /** Serangannya masih mengejutkan bila baru sekian detik terlihat. */
    const val TERLAMBAT = 3f
}
