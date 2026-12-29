package id.aon.inti

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Lima macam tuah. Nama dan rupanya berbeda di tiap kerajaan ([Tuah]), tetapi cara kerjanya salah satu
 * dari ini. [jari] = jari-jari daerahnya dalam petak, [lama] = detik bekerjanya, [selang] = detik antara
 * dua kali pengaruhnya terasa (0 = berlaku terus selama bekerja).
 */
enum class JenisTuah(val nama: String, val arti: String, val jari: Float, val lama: Float, internal val selang: Float, val merugikanLawan: Boolean) {
    KUTUKAN("kutukan", "lawan di daerah itu menyerang 40% lebih lemah dan berjalan lebih lambat selama 30 detik", 7f, 30f, 0f, true),
    AMUK("amukan", "kawanan liar menerjang satu jalur: orang lawan luka parah, pagar jebol, dan bangunan lain rusak hampir separuhnya", 2.2f, 8.75f, 0.25f, true),
    PERISAI("perisai", "orang dan bangunanmu di daerah itu hanya menerima 40% kerusakan selama 30 detik", 8f, 30f, 0f, false),
    PEMULIHAN("pemulihan", "orang dan kapalmu di daerah itu mendapat kembali hampir tiga perempat nyawanya dalam 12 detik", 7f, 12f, 1f, false),
    BADAI("badai", "kapal, orang, dan bangunan lawan di daerah itu diterpa badai selama 20 detik; kapal yang paling parah", 7f, 20f, 1f, true);

    companion object {
        /** Panjang jalur yang diterjang [AMUK] dan tebal kawanannya, dalam petak, serta lajunya tiap detik. */
        const val PANJANG = 32f
        const val TEBAL = 3f
        const val LAJU = 4f
    }
}

/** Kekuatan pamungkas satu kerajaan. [kisah] = dari mana namanya. */
class Tuah private constructor(val kode: String, val nama: String, val jenis: JenisTuah, val kisah: String) {
    companion object {
        /** Detik pengisiannya, dihitung sejak kerajaannya masuk [ZAMAN]; terisi lagi sesudah dipakai. */
        const val LAMA_ISI = 360f
        val ZAMAN = Zaman.KEMAHARAJAAN
        /** Sesudah dilepas ada aba-aba sekian detik, supaya yang di sana sempat menyingkir. */
        const val ABA_ABA = 4f

        val semua = listOf(
            Tuah("pasai", "Angin Barat Samudera", JenisTuah.BADAI, "Musim angin barat menutup pelayaran di Selat Malaka dan mengurung kapal di bandar."),
            Tuah("melayu", "Amuk Gajah Rimba", JenisTuah.AMUK, "Kawanan gajah liar turun dari rimba hulu Batanghari."),
            Tuah("sriwijaya", "Kutukan Telaga Batu", JenisTuah.KUTUKAN, "Prasasti Telaga Batu yang berhias tujuh kepala naga mengutuk siapa pun yang mendurhaka kepada raja."),
            Tuah("pajajaran", "Kabuyutan Pakuan", JenisTuah.PERISAI, "Amanat Galunggung berpesan supaya kabuyutan, tempat keramat Sunda, dijaga jangan sampai direbut."),
            Tuah("mataram", "Penjaga Seribu Candi", JenisTuah.PERISAI, "Dongeng Prambanan bercerita tentang makhluk halus yang membangun seribu candi dalam semalam."),
            Tuah("majapahit", "Sumpah Palapa", JenisTuah.PEMULIHAN, "Gajah Mada bersumpah tidak akan amukti palapa sebelum Nusantara bersatu."),
            Tuah("bali", "Tirta Empul", JenisTuah.PEMULIHAN, "Mata air suci di Tampaksiring, dipakai menyucikan diri sejak abad ke-10."),
            Tuah("selaparang", "Tameng Rinjani", JenisTuah.PERISAI, "Gunung Rinjani dihormati orang Sasak sebagai penjaga pulaunya."),
            Tuah("bima", "Derap Jara Mbojo", JenisTuah.AMUK, "Jara adalah kuda dalam bahasa Mbojo. Kuda Bima dikirim ke banyak pulau."),
            Tuah("umalulu", "Lari Kuda Sandel", JenisTuah.AMUK, "Kuda sandel dari padang Sumba, dinamai menurut cendana."),
            Tuah("larantuka", "Arus Gonsalu", JenisTuah.BADAI, "Arus deras di selat sempit antara Larantuka dan Adonara."),
            Tuah("wehali", "Lulik Wehali", JenisTuah.KUTUKAN, "Lulik berarti keramat dan terlarang dalam bahasa Tetun."),
            Tuah("tanjungpura", "Kabut Ipoh", JenisTuah.KUTUKAN, "Getah pohon ipoh dipakai sebagai racun sumpit di Kalimantan."),
            Tuah("dipa", "Pagar Ulin Candi Agung", JenisTuah.PERISAI, "Ulin, kayu besi Kalimantan, tidak lapuk di air."),
            Tuah("kutai", "Kawanan Waprakeswara", JenisTuah.AMUK, "Di tanah suci Waprakeswara, Mulawarman menyedekahkan dua puluh ribu ekor sapi."),
            Tuah("gowa", "Benteng Somba Opu", JenisTuah.PERISAI, "Benteng bata berdinding tebal yang menjaga ibu kota Gowa."),
            Tuah("luwu", "Pamor Sawerigading", JenisTuah.PERISAI, "Sawerigading adalah tokoh kisah La Galigo; besi berpamor Luwu dianggap bertuah."),
            Tuah("ternate", "Badai Gapi", JenisTuah.BADAI, "Gapi adalah nama lama pulau Ternate."),
            Tuah("jailolo", "Orom Sasadu", JenisTuah.PEMULIHAN, "Makan bersama di rumah adat sasadu, lambang persaudaraan orang Sahu."),
            Tuah("sahulau", "Bisik Nunusaku", JenisTuah.KUTUKAN, "Nunusaku, pohon beringin asal-usul orang Seram dalam tuturan negeri-negeri Maluku."),
            Tuah("onin", "Badai Teluk Berau", JenisTuah.BADAI, "Teluk Berau memisahkan Semenanjung Onin dari Kepala Burung."),
        )

        private val menurutKode = semua.associateBy { it.kode }
        fun dari(kode: String): Tuah? = menurutKode[kode]
    }
}

/**
 * Tuah pihak [pihak] yang sudah dilepas ke (x, y). [umur] = detik sejak mulai bekerja; kurang dari nol
 * selama aba-aba. ([ux], [uy]) = arah lari kawanan [JenisTuah.AMUK], dari kota pemiliknya ke tempat itu.
 */
class TuahAktif internal constructor(val pihak: Int, val jenis: JenisTuah, val x: Float, val y: Float, val ux: Float, val uy: Float) {
    var umur = -Tuah.ABA_ABA
        internal set
    /** Berapa kali pengaruhnya sudah terasa. */
    internal var pulsa = 0
    /** Kerajaan yang komputernya sudah melihatnya dan menyingkir; satu bit tiap kerajaan. */
    internal var disadari = 0
    val bekerja get() = umur >= 0f
    val selesai get() = umur >= jenis.lama
    /** Sejauh mana kawanan [JenisTuah.AMUK] sudah berlari dari ujung jalurnya, dalam petak. */
    val muka get() = umur * JenisTuah.LAJU

    /** Arah hadap kawanannya, 0..7 seperti arah orang. */
    val arah get() = arahKe(ux, uy)

    /** Sejauh mana titik itu dari ujung jalur, dalam petak, dihitung sepanjang arah larinya. */
    fun sepanjang(px: Float, py: Float) = (px - x) * ux + (py - y) * uy + JenisTuah.PANJANG / 2

    /** Titik itu di dalam daerahnya; [lebih] = kelonggaran dalam petak. */
    fun mencakup(px: Float, py: Float, lebih: Float = 0f): Boolean {
        if (jenis != JenisTuah.AMUK) return hypot(px - x, py - y) <= jenis.jari + lebih
        return abs((px - x) * uy - (py - y) * ux) <= jenis.jari + lebih && sepanjang(px, py) in -lebih..JenisTuah.PANJANG + lebih
    }

    /** Titik itu sedang terkena sekarang: di daerahnya, dan kawanannya sedang lewat di sana. */
    internal fun mengenai(px: Float, py: Float, lebih: Float = 0f) = bekerja && mencakup(px, py, lebih) &&
        (jenis != JenisTuah.AMUK || sepanjang(px, py) in muka - JenisTuah.TEBAL - lebih..muka + lebih)
}

/**
 * Mengisi dan menjalankan tuah semua kerajaan. Tuah membantu memenangkan pertempuran, bukan menjatuhkan
 * kota: bangunan pusat dan datu tidak pernah habis nyawanya karenanya.
 */
internal class Kesaktian(private val p: Permainan) {
    val aktif = ArrayList<TuahAktif>()

    fun majukan(detik: Float) {
        if (!p.susunan.aturan.tuah) return
        for (s in p.pihak) {
            if (s.kalah || s.zaman < Tuah.ZAMAN || s.tuah >= Tuah.LAMA_ISI || Tuah.dari(s.kerajaan.kode) == null) continue
            s.tuah = if (s.nyala(Cheat.TUAH)) Tuah.LAMA_ISI else minOf(Tuah.LAMA_ISI, s.tuah + detik)
            if (s.tuah >= Tuah.LAMA_ISI) p.catat(Bunyi.TUAH_SIAP, s.candi.x.toFloat(), s.candi.y.toFloat(), s.nomor)
        }
        for (t in aktif) {
            val menunggu = !t.bekerja
            t.umur += detik
            if (!t.bekerja) continue
            if (menunggu) p.catat(bunyi(t.jenis), t.x, t.y, t.pihak)
            if (t.jenis.selang <= 0f) continue
            val ke = (minOf(t.umur, t.jenis.lama) / t.jenis.selang).toInt()
            while (t.pulsa < ke) { t.pulsa++; terasa(t) }
        }
        aktif.removeAll { it.selesai }
    }

    /** null bila pihak [s] bisa melepas tuahnya sekarang. */
    fun alasanTidakBisa(s: Pihak): String? = when {
        !p.susunan.aturan.tuah || Tuah.dari(s.kerajaan.kode) == null -> "Tuah tidak dipakai di permainan ini"
        s.kalah -> "Kerajaannya sudah runtuh"
        s.zaman < Tuah.ZAMAN -> "Tuah terbuka di Zaman ${Tuah.ZAMAN.nama}"
        s.tuah < Tuah.LAMA_ISI -> "Tuah siap ${lamaMain(ceil(Tuah.LAMA_ISI - s.tuah))} lagi"
        else -> null
    }

    /** null bila tuah pihak [s] boleh diarahkan ke (x, y). */
    fun alasanTidakBisaDi(s: Pihak, x: Int, y: Int): String? = when {
        x !in 0 until p.peta.lebar || y !in 0 until p.peta.tinggi -> "Di luar peta"
        !p.dikenal(x + 0.5f, y + 0.5f, s.nomor) -> "Daerah itu belum pernah didatangi"
        Tuah.dari(s.kerajaan.kode)?.jenis == JenisTuah.AMUK && p.peta.medan(x, y) == Medan.LAUT -> "Kawanan tidak bisa berlari di laut"
        else -> null
    }

    fun lepaskan(s: Pihak, x: Int, y: Int): Boolean {
        if (p.hasil != null || alasanTidakBisa(s) != null || alasanTidakBisaDi(s, x, y) != null) return false
        val tuah = Tuah.dari(s.kerajaan.kode) ?: return false
        aktif.add(rancang(s, tuah, x + 0.5f, y + 0.5f))
        s.tuah = 0f
        p.catat(Bunyi.TUAH_DILEPAS, x + 0.5f, y + 0.5f, s.nomor)
        return true
    }

    /** Tuah [s] seandainya dilepas ke (x, y). */
    fun rancang(s: Pihak, tuah: Tuah, x: Float, y: Float): TuahAktif {
        val dx = x - s.candi.x - 0.5f
        val dy = y - s.candi.y - 0.5f
        val jauh = hypot(dx, dy)
        return if (jauh < 1f) TuahAktif(s.nomor, tuah.jenis, x, y, 1f, 0f) else TuahAktif(s.nomor, tuah.jenis, x, y, dx / jauh, dy / jauh)
    }

    private fun terasa(t: TuahAktif) {
        for (s in p.pihak) {
            if (s.kalah || p.bermusuhan(s.nomor, t.pihak) != t.jenis.merugikanLawan) continue
            for (w in s.unit) {
                if (w.nyawa <= 0 || w.tidur || !t.mengenai(w.x, w.y)) continue
                when (t.jenis) {
                    JenisTuah.PEMULIHAN -> {
                        w.racun = 0f
                        w.racunDari = null
                        if (w.nyawa < w.nyawaPenuh) w.nyawa = minOf(w.nyawaPenuh, w.nyawa + maxOf(1, (w.nyawaPenuh * PULIH).roundToInt()))
                    }
                    JenisTuah.AMUK -> if (!w.jenis.laut) p.lukaiOlehTuah(w, minOf(w.nyawaPenuh * TERJANG, TERJANG_TERBESAR), t.pihak)
                    JenisTuah.BADAI -> p.lukaiOlehTuah(w, w.nyawaPenuh * if (w.jenis.laut) TERPA_KAPAL else TERPA_ORANG, t.pihak)
                    else -> {}
                }
            }
            val gempur = when (t.jenis) { JenisTuah.AMUK -> TERJANG_GEDUNG; JenisTuah.BADAI -> TERPA_GEDUNG; else -> continue }
            for (b in s.gedung.toList()) {
                if (b.runtuh || !t.mengenai(b.x + 0.5f, b.y + 0.5f, b.setengahX.toFloat()) || t.jenis == JenisTuah.AMUK && b.jenis.pesisir) continue
                val bagian = if (t.jenis == JenisTuah.AMUK && b.jenis.dinding) JEBOL else if (b.jenis == JenisBangunan.CANDI) gempur * PUSAT else gempur
                p.gempurOlehTuah(b, b.nyawaPenuh * bagian, t.pihak)
            }
        }
    }

    /** Pengali serangan milik pihak [nomor] di (x, y): lemah selama terkutuk. */
    fun serangan(nomor: Int, x: Float, y: Float) = if (kena(JenisTuah.KUTUKAN, nomor, x, y)) LEMAH else 1f

    /** Pengali kerusakan yang diterima milik pihak [nomor] di (x, y). */
    fun tahanan(nomor: Int, x: Float, y: Float) = if (kena(JenisTuah.PERISAI, nomor, x, y)) TERLINDUNG else 1f

    /** Pengali laju orang dan kapal pihak [nomor] di (x, y). */
    fun laju(nomor: Int, x: Float, y: Float) = if (aktif.isEmpty()) 1f else if (kena(JenisTuah.BADAI, nomor, x, y)) LAJU_BADAI else if (kena(JenisTuah.KUTUKAN, nomor, x, y)) LAJU_KUTUKAN else 1f

    private fun kena(jenis: JenisTuah, nomor: Int, x: Float, y: Float): Boolean {
        for (i in aktif.indices) aktif[i].let { t -> if (t.jenis == jenis && p.bermusuhan(t.pihak, nomor) == jenis.merugikanLawan && t.mengenai(x, y)) return true }
        return false
    }

    private fun bunyi(j: JenisTuah) = when (j) {
        JenisTuah.KUTUKAN -> Bunyi.TUAH_KUTUKAN
        JenisTuah.AMUK -> Bunyi.TUAH_AMUK
        JenisTuah.PERISAI -> Bunyi.TUAH_PERISAI
        JenisTuah.PEMULIHAN -> Bunyi.TUAH_PEMULIHAN
        JenisTuah.BADAI -> Bunyi.TUAH_BADAI
    }

    companion object {
        const val LEMAH = 0.6f
        const val LAJU_KUTUKAN = 0.7f
        const val LAJU_BADAI = 0.6f
        const val TERLINDUNG = 0.4f
        /** Bagian nyawa penuh yang kembali atau hilang tiap kali terasa. Kawanan terasa tiga kali selagi lewat. */
        const val PULIH = 0.06f
        const val TERJANG = 0.22f
        /** Gajah dan pendobrak terlalu besar untuk diterjang habis-habisan. */
        const val TERJANG_TERBESAR = 34f
        const val TERPA_KAPAL = 0.04f
        const val TERPA_ORANG = 0.03f
        const val TERJANG_GEDUNG = 0.12f
        const val JEBOL = 0.4f
        const val TERPA_GEDUNG = 0.015f
        /** Bangunan pusat jauh lebih tahan. */
        const val PUSAT = 0.25f
    }
}

/** Tuah kerajaan [nomor]; null bila pilihannya dimatikan. */
fun Permainan.tuah(nomor: Int = sudut): Tuah? = if (susunan.aturan.tuah) Tuah.dari(kerajaanDari(nomor).kode) else null

/** Detik sampai tuah kerajaan [nomor] siap, 0 bila sudah; null bila belum terbuka atau tidak dipakai. */
fun Permainan.sisaTuah(nomor: Int = sudut): Float? =
    if (tuah(nomor) == null || kalah(nomor) || zaman(nomor) < Tuah.ZAMAN) null else Tuah.LAMA_ISI - pihak[nomor].tuah

/** null bila tuah kerajaanmu bisa dilepas sekarang; selain itu alasannya. */
fun Permainan.alasanTidakBisaTuah(): String? = kesaktian.alasanTidakBisa(pihak[sudut])

/** null bila tuahmu boleh diarahkan ke petak (x, y). */
fun Permainan.alasanTidakBisaTuah(x: Int, y: Int): String? = kesaktian.alasanTidakBisaDi(pihak[sudut], x, y)

/** Daerah yang akan terkena bila tuahmu dilepas ke petak (x, y), untuk digambar sebelum dipastikan. */
fun Permainan.rancanganTuah(x: Int, y: Int): TuahAktif? = tuah()?.let { kesaktian.rancang(pihak[sudut], it, x + 0.5f, y + 0.5f) }

/** Tuah yang sudah dilepas dan belum selesai, milik siapa pun. */
val Permainan.tuahAktif: List<TuahAktif> get() = kesaktian.aktif

fun Permainan.lepaskanTuah(x: Int, y: Int): Boolean = kesaktian.lepaskan(pihak[sudut], x, y)

/** Pengaruh tuah pada [w] sekarang, untuk tandanya; null bila tidak ada. */
fun Permainan.pengaruhTuah(w: Warga): JenisTuah? = tuahAktif.firstOrNull { t -> t.jenis != JenisTuah.AMUK && bermusuhan(t.pihak, w.pihak) == t.jenis.merugikanLawan && !w.jenis.liar && t.mengenai(w.x, w.y) }?.jenis
