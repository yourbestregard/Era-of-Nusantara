package id.aon.inti

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/** Kemudahan yang diberikan kampung tertentu kepada kerajaan yang dirangkulnya, selain sumber daya. */
enum class Berkah(keterangan: Dwi) {
    GAJAH("pasukan gajah dan pendobrak ${persenLebihMurah(Kampung.HARGA_GAJAH)}% lebih murah" en "war elephants and rams cost ${persenLebihMurah(Kampung.HARGA_GAJAH)}% less"),
    OBAT("pasukan yang terluka pulih ${((Kampung.LAJU_PULIH - 1f) * 100).roundToInt()}% lebih cepat" en "wounded troops recover ${((Kampung.LAJU_PULIH - 1f) * 100).roundToInt()}% faster"),
    BESI("menempa di bengkel ${persenLebihMurah(Kampung.HARGA_TEMPA)}% lebih murah dan lebih cepat" en "forging at the smithy is ${persenLebihMurah(Kampung.HARGA_TEMPA)}% cheaper and faster"),
    KAPAL("semua kapal ${persenLebihMurah(Kampung.HARGA_KAPAL)}% lebih murah" en "all ships cost ${persenLebihMurah(Kampung.HARGA_KAPAL)}% less");

    val keterangan by keterangan
}

private fun persenLebihMurah(pengali: Float) = ((1f - pengali) * 100).roundToInt()

/**
 * Letak satu kampung merdeka di peta. (x, y) = petak tengah balainya. Hasilnya [semenit] satuan [sumber]
 * tiap menit, atau satu [berkah]. [barang] = yang membuat kampung itu dikenal.
 */
data class LetakKampung(
    val kode: String, val nama: String, val x: Int, val y: Int, private val barangnya: Dwi,
    val sumber: Sumber? = null, val semenit: Int = 0, val berkah: Berkah? = null,
    /** Kerajaan terdekat: rumah kampung mengikuti rupa daerahnya. */
    val rupa: String = "",
) {
    val barang get() = barangnya.teks

    /** Balai di tengah dan rumah-rumah di sekelilingnya. */
    val benda: List<Benda> get() = TAPAK.map { it.copy(x = x + it.x, y = y + it.y) }

    val hasil get() = if (sumber != null) dwi("$semenit ${sumber.nama.lowercase()} tiap menit", "$semenit ${sumber.nama.lowercase()} per minute") else berkah!!.keterangan

    /** Tanah kampung: tidak bisa dibangun kerajaan mana pun. */
    fun berisi(tx: Int, ty: Int) = abs(tx - x) <= JARI_TANAH && abs(ty - y) <= JARI_TANAH

    companion object {
        const val JARI_TANAH = 4
        /** Letaknya relatif terhadap petak tengah kampung. */
        private val TAPAK = listOf(
            Benda("balai", 0, 0, 1, 1),
            Benda("rumah_0", 1, -4, 1, 0), Benda("rumah_1", -3, 3, 1, 0), Benda("rumah_2", -3, -3, 1, 0),
            Benda("barang", 3, 3, 0, 0),
        )
    }
}

/** Keadaan satu kampung selama permainan. */
class Kampung internal constructor(val letak: LetakKampung, val nomor: Int, banyakPihak: Int) {
    val x get() = letak.x + 0.5f
    val y get() = letak.y + 0.5f
    /** Nomor kerajaan yang dirangkulnya; -1 = masih merdeka. */
    var pemegang = -1
        internal set
    /** Kerajaan yang pasukannya sedang menguasainya, dan kemajuannya 0..1. */
    var perebut = -1
        internal set
    var kemajuan = 0f
        internal set
    /** Pasukan lebih dari satu kerajaan sedang berebut di sini. */
    var bentrok = false
        internal set
    /** Detik sampai utusan tiap kerajaan tiba; kurang dari nol = tidak mengirim. */
    internal val utusan = FloatArray(banyakPihak) { -1f }
    /** Emas yang dibawanya, dikembalikan bila kampungnya keburu dirangkul kerajaan lain. */
    internal val upeti = IntArray(banyakPihak)
    /** Hasil yang belum genap satu satuan. */
    internal var sisaHasil = 0f
    /** Petak laut tempat kapal dagang merapat; -1 = jauh dari laut. */
    var pelabuhan = -1
        internal set

    /** Detik sampai utusan kerajaan [nomor] tiba; null bila tidak ada yang sedang di jalan. */
    fun sisaUtusan(nomor: Int): Float? = utusan[nomor].takeIf { it >= 0f }

    companion object {
        /** Pasukan sejauh ini dari balai sudah dihitung menguasai kampungnya. */
        const val JARI = 6f
        /** Detik untuk menguasai kampung dengan [REGU] orang; lebih banyak lebih cepat, sampai batasnya. */
        const val LAMA_REBUT = 20f
        const val REGU = 5
        /** Upeti kampung pertama dalam emas, dan tambahannya tiap kampung yang sudah dirangkul. */
        const val UPETI = 80
        const val UPETI_TAMBAH = 40
        /** Utusan berangkat sesudah sekian detik, lalu menempuh sekian petak tiap detik. */
        private const val SIAP_UTUSAN = 15f
        private const val LAJU_UTUSAN = 2.2f
        /** Kapal dagang merapat paling jauh sekian petak dari balai. */
        internal const val JAUH_PELABUHAN = 11f
        const val HARGA_GAJAH = 0.6f
        const val HARGA_TEMPA = 0.65f
        const val HARGA_KAPAL = 0.7f
        const val LAJU_PULIH = 1.6f

        internal fun lamaUtusan(jarak: Float) = SIAP_UTUSAN + jarak / LAJU_UTUSAN
    }
}

/** Mengurus semua kampung: siapa yang menguasainya, utusan yang datang, dan hasilnya. */
internal class Perkampungan(private val p: Permainan) {
    val semua = p.peta.kampung.mapIndexed { i, l -> Kampung(l, i, p.pihak.size) }
    private val hadir = IntArray(p.pihak.size)
    /** Pasukan di kampung diperiksa berkala, tidak tiap langkah. */
    var jeda = 0f

    init {
        for (k in semua) {
            val t = p.perairan.tujuanSekitar(k.letak.x, k.letak.y, p.perairan.utama, 1).firstOrNull() ?: continue
            if (hypot(t % p.peta.lebar + 0.5f - k.x, t / p.peta.lebar + 0.5f - k.y) <= Kampung.JAUH_PELABUHAN) k.pelabuhan = t
        }
    }

    fun majukan(detik: Float) {
        jeda += detik
        val periksa = jeda >= SELANG
        for (k in semua) {
            if (periksa) kuasai(k, jeda)
            for (n in k.utusan.indices) if (k.utusan[n] >= 0f) {
                k.utusan[n] = maxOf(0f, k.utusan[n] - detik)
                // Utusan tidak bisa masuk selama kampungnya dikuasai pasukan.
                if (k.utusan[n] <= 0f && k.perebut < 0) { rangkul(k, n, Bunyi.KAMPUNG_DIRANGKUL); break }
            }
            val jenis = k.letak.sumber
            if (jenis == null || k.pemegang < 0 || k.perebut >= 0) continue
            k.sisaHasil += k.letak.semenit * detik / 60f
            val n = k.sisaHasil.toInt()
            k.sisaHasil -= n
            p.pihak[k.pemegang].terima(jenis, n)
        }
        if (periksa) jeda = 0f
    }

    private fun kuasai(k: Kampung, detik: Float) {
        hadir.fill(0)
        p.sekitar(k.x, k.y, Kampung.JARI) { w ->
            if (w.nyawa > 0 && !w.tidur && !w.pegawai && w.tempur && !w.jenis.laut && !w.jenis.khusus && hypot(w.x - k.x, w.y - k.y) <= Kampung.JARI) hadir[w.pihak]++
        }
        k.bentrok = hadir.indices.any { a -> hadir[a] > 0 && hadir.indices.any { b -> hadir[b] > 0 && p.bermusuhan(a, b) } }
        if (k.bentrok) return
        // Pasukan yang bersahabat merebut bersama; kampungnya memihak yang memulai, atau yang terbanyak.
        val n = k.perebut.takeIf { it >= 0 && hadir[it] > 0 } ?: hadir.indices.filter { hadir[it] > 0 }.maxByOrNull { hadir[it] } ?: -1
        if (n < 0 || k.pemegang >= 0 && !p.bermusuhan(n, k.pemegang)) {
            // Penguasaannya luntur begitu pasukannya pergi.
            k.kemajuan -= detik / Kampung.LAMA_REBUT
            if (k.kemajuan <= 0f) { k.kemajuan = 0f; k.perebut = -1 }
            return
        }
        if (k.perebut != n) {
            k.perebut = n
            k.kemajuan = 0f
            if (k.pemegang >= 0) p.catat(Bunyi.KAMPUNG_DISERANG, k.x, k.y, k.pemegang)
        }
        k.kemajuan += detik / Kampung.LAMA_REBUT * (hadir.sum() / Kampung.REGU.toFloat()).coerceIn(LAJU_SEORANG, LAJU_RAMAI)
        if (k.kemajuan >= 1f) rangkul(k, n, Bunyi.KAMPUNG_DIREBUT)
    }

    private fun rangkul(k: Kampung, nomor: Int, bunyi: Bunyi) {
        val lama = k.pemegang
        k.pemegang = nomor
        p.pihak[nomor].catatan.kampung++
        k.perebut = -1
        k.kemajuan = 0f
        k.sisaHasil = 0f
        if (lama >= 0) p.catat(Bunyi.KAMPUNG_LEPAS, k.x, k.y, lama)
        p.catat(bunyi, k.x, k.y, nomor)
        for (n in k.utusan.indices) if (k.utusan[n] >= 0f) {
            if (n != nomor) p.pihak[n].stok[Sumber.EMAS.ordinal] += k.upeti[n]
            k.utusan[n] = -1f
            k.upeti[n] = 0
        }
    }

    /** Kerajaan [nomor] runtuh: kampung-kampungnya merdeka lagi. */
    fun lepaskan(nomor: Int) {
        for (k in semua) {
            if (k.pemegang == nomor) k.pemegang = -1
            if (k.perebut == nomor) { k.perebut = -1; k.kemajuan = 0f }
            k.utusan[nomor] = -1f
        }
    }

    companion object {
        private const val SELANG = 0.5f
        private const val LAJU_SEORANG = 0.4f
        private const val LAJU_RAMAI = 1.6f
    }
}

val Permainan.kampung: List<Kampung> get() = perkampungan.semua

/** Kampung yang tanahnya memuat petak (x, y). */
fun Permainan.kampungDi(x: Int, y: Int): Kampung? = kampung.firstOrNull { it.letak.berisi(x, y) }

internal fun Permainan.berkah(s: Pihak, b: Berkah) = perkampungan.semua.any { it.pemegang == s.nomor && it.letak.berkah == b }

/** Emas untuk merangkul satu kampung lagi: makin banyak kampung yang memihak, makin mahal. */
fun Permainan.hargaUpeti(nomor: Int = sudut) =
    Kampung.UPETI + Kampung.UPETI_TAMBAH * kampung.count { it.pemegang == nomor || it.utusan[nomor] >= 0f }

/** Detik perjalanan utusan kerajaan [nomor] ke kampung [k]. */
fun Permainan.lamaUtusan(k: Kampung, nomor: Int = sudut) = pihak[nomor].candi.let { Kampung.lamaUtusan(hypot(k.x - it.x - 0.5f, k.y - it.y - 0.5f)) }

internal fun Permainan.lewatDarat(s: Pihak, k: Kampung) = sekota(s, k.letak.x, k.letak.y)

/** null bila kerajaan [nomor] bisa mengirim upeti ke [k]; selain itu alasannya. */
fun Permainan.alasanTidakBisaUpeti(k: Kampung, nomor: Int = sudut): String? {
    val s = pihak[nomor]
    val harga = hargaUpeti(nomor)
    return when {
        k.pemegang == nomor -> dwi("Sudah bersahabat", "Already your friend")
        k.pemegang >= 0 && !bermusuhan(k.pemegang, nomor) -> dwi("Sahabat sekutumu, ${kerajaanDari(k.pemegang).nama}", "A friend of your ally, ${kerajaanDari(k.pemegang).nama}")
        k.pemegang >= 0 -> dwi("Memihak ${kerajaanDari(k.pemegang).nama}: rebut dengan pasukan", "Sides with ${kerajaanDari(k.pemegang).nama}: take it with troops")
        k.utusan[nomor] >= 0f -> dwi("Utusan sedang di jalan", "An envoy is on the way")
        !lewatDarat(s, k) && k.pelabuhan < 0 -> dwi("Kampung ini tidak bisa didatangi dari kotamu", "This village cannot be reached from your city")
        !lewatDarat(s, k) && s.gedung.none { it.jenis.pesisir && it.selesai && !it.runtuh } -> dwi("Di seberang laut: perlu dermaga", "Across the sea: needs a dock")
        punya(s, Sumber.EMAS) < harga -> dwi("Emas kurang (perlu $harga)", "Not enough gold (need $harga)")
        else -> null
    }
}

internal fun Permainan.kirimUpeti(s: Pihak, k: Kampung): Boolean {
    if (hasil != null || s.kalah || alasanTidakBisaUpeti(k, s.nomor) != null) return false
    val harga = hargaUpeti(s.nomor)
    bayar(s, Sumber.EMAS, harga)
    k.upeti[s.nomor] = if (s.takTerbatas) 0 else harga
    k.utusan[s.nomor] = lamaUtusan(k, s.nomor)
    return true
}

// ---------- pedagang ----------

/** Pedagang [w] bisa berdagang di [k]: kampungnya bersahabat dan bisa didatangi. */
fun Permainan.bisaBerdagang(w: Warga, k: Kampung): Boolean = k.pemegang == w.pihak && terjangkauNiaga(w, k)

private fun Permainan.terjangkauNiaga(w: Warga, k: Kampung) =
    if (w.jenis.laut) k.pelabuhan >= 0 && perairan.nomorDaratan(k.pelabuhan) == daratan(w)
    else tempatBerdiri(w, k.letak.x, k.letak.y, 1, 1, berbagi = true) != null

/** Pedagang berjenis [jenis] dari kota kerajaan [nomor] bisa sampai ke [k]. */
fun Permainan.bisaDidatangi(jenis: JenisUnit, k: Kampung, nomor: Int = sudut) = if (jenis.laut) k.pelabuhan >= 0 else lewatDarat(pihak[nomor], k)

/** null bila ada kampung bersahabat yang bisa didatangi [jenis] pedagang ini; selain itu alasannya. */
fun Permainan.alasanTanpaNiaga(jenis: JenisUnit, nomor: Int = sudut): String? {
    val s = pihak[nomor]
    val sahabat = kampung.filter { it.pemegang == nomor }
    return when {
        kampung.isEmpty() -> dwi("Tidak ada kampung di peta ini", "There are no villages on this map")
        sahabat.isEmpty() -> dwi("Belum ada kampung yang bersahabat", "No friendly villages yet")
        jenis.laut && sahabat.none { it.pelabuhan >= 0 } -> dwi("Kampung sahabatmu jauh dari laut", "Your friendly villages are far from the sea")
        !jenis.laut && sahabat.none { lewatDarat(s, it) } -> dwi("Kampung sahabatmu di seberang laut: pakai kapal dagang", "Your friendly villages are across the sea: use a trade ship")
        else -> null
    }
}

/** Emas sekali jalan dari bangunan [asal] ke [k]; makin jauh makin banyak. */
fun hasilNiaga(jenis: JenisUnit, asalX: Int, asalY: Int, k: Kampung): Int {
    val jarak = hypot(asalX + 0.5f - k.x, asalY + 0.5f - k.y)
    return if (jenis.laut) ((Niaga.POKOK_LAUT + jarak * Niaga.LAUT_SEPETAK) * (jenis.khas?.muatan ?: 1f)).roundToInt() else (Niaga.POKOK + jarak * Niaga.SEPETAK).roundToInt()
}

/** Para pedagang di [regu] berdagang ke [k], atau memilih sendiri bila null. */
internal fun Permainan.suruhNiaga(regu: List<Warga>, k: Kampung?): Int {
    val ikut = regu.filter { it.jenis.dagang && it.nyawa > 0 && (k == null || bisaBerdagang(it, k)) }
    for (w in ikut) {
        batalkan(w)
        w.jalur.clear()
        w.niaga = k?.nomor ?: -1
        w.jedaTengok = 0f
        w.mengantar = w.muatan > 0
    }
    return ikut.size
}

/** Langkah berikut seorang pedagang yang sedang berhenti: berangkat, memuat barang, pulang, atau menurunkannya. */
internal fun Permainan.berdagang(w: Warga, detik: Float) {
    if (w.niaga == Niaga.ISTIRAHAT) return
    val s = pihak[w.pihak]
    w.bekerja = false
    if (w.mengantar) {
        val b = tempatDagang(w, s) ?: return
        if (abs(floor(w.x).toInt() - b.x) > b.setengahX + 1 || abs(floor(w.y).toInt() - b.y) > b.setengahY + 1) {
            tempatBerdiri(w, b.x, b.y, b.setengahX, b.setengahY, berbagi = true)?.let { tuju(w, it) }
            return
        }
        w.lamaTaruh += detik
        if (w.lamaTaruh < Niaga.DETIK_BONGKAR) return
        w.lamaTaruh = 0f
        s.terima(Sumber.EMAS, w.muatan, niaga = true)
        w.muatan = 0
        w.jenisMuatan = null
        w.mengantar = false
        return
    }
    var k = kampung.getOrNull(w.niaga)
    if (k == null || k.pemegang != w.pihak) {
        w.jedaTengok -= detik
        if (w.jedaTengok > 0f) return
        w.jedaTengok = Niaga.JEDA_CARI
        k = kampungDagang(w, s)
        w.niaga = k?.nomor ?: -1
        if (k == null) {
            // Tidak ada yang bisa didatangi: menunggu di dekat pasar.
            val b = tempatDagang(w, s) ?: return
            if (hypot(w.x - b.x, w.y - b.y) > Niaga.JARI_TUNGGU) tempatBerdiri(w, b.x, b.y, b.setengahX, b.setengahY)?.let { tuju(w, it) }
            return
        }
    }
    val tiba = if (w.jenis.laut) hypot(k.pelabuhan % peta.lebar + 0.5f - w.x, k.pelabuhan / peta.lebar + 0.5f - w.y) <= Niaga.JARI_MERAPAT
    else abs(floor(w.x).toInt() - k.letak.x) <= 2 && abs(floor(w.y).toInt() - k.letak.y) <= 2
    if (!tiba) {
        val t = if (w.jenis.laut) tempatLapang(w, k.pelabuhan % peta.lebar, k.pelabuhan / peta.lebar, daratan(w))
        else tempatBerdiri(w, k.letak.x, k.letak.y, 1, 1, berbagi = true)
        if (t == null || !pergiKe(w, t)) w.niaga = -1
        return
    }
    w.bekerja = true
    w.arah = arahKe(k.x - w.x, k.y - w.y)
    w.lamaTaruh += detik
    if (w.lamaTaruh < Niaga.DETIK_MUAT) return
    w.lamaTaruh = 0f
    w.bekerja = false
    val b = tempatDagang(w, s) ?: return
    w.muatan = hasilNiaga(w.jenis, b.x, b.y, k)
    w.jenisMuatan = Sumber.EMAS
    w.mengantar = true
}

/** Pasar (atau dermaga bagi kapal) terdekat; bila pasarnya roboh, pusat kota. */
private fun tempatDagang(w: Warga, s: Pihak): Bangunan? =
    s.gedung.filter { it.selesai && !it.runtuh && it.jenis == if (w.jenis.laut) JenisBangunan.DERMAGA else JenisBangunan.PASAR }
        .minWithOrNull(compareBy<Bangunan> { hypot(it.x + 0.5f - w.x, it.y + 0.5f - w.y) }.thenBy { it.id })
        ?: s.candi.takeIf { !w.jenis.laut && !it.runtuh }

/** Kampung sahabat yang paling sedikit pedagangnya, lalu yang terdekat. */
private fun Permainan.kampungDagang(w: Warga, s: Pihak): Kampung? = perkampungan.semua.filter { it.pemegang == s.nomor && terjangkauNiaga(w, it) }
    .minWithOrNull(compareBy<Kampung> { k -> hypot(k.x - w.x, k.y - w.y) + Niaga.JARAK_RAMAI * s.unit.count { it !== w && it.jenis == w.jenis && it.niaga == k.nomor } }.thenBy { it.nomor })

object Niaga {
    /** Isi [Warga.niaga] sesudah pedagang disuruh ke tempat lain: menunggu sampai disuruh berdagang lagi. */
    internal const val ISTIRAHAT = -2
    /** Emas sekali jalan: pokoknya, lalu sekian tiap petak jaraknya. */
    const val POKOK = 12f
    const val SEPETAK = 0.75f
    const val POKOK_LAUT = 15f
    const val LAUT_SEPETAK = 0.9f
    internal const val DETIK_MUAT = 3f
    internal const val DETIK_BONGKAR = 1.5f
    internal const val JEDA_CARI = 2f
    internal const val JARI_TUNGGU = 5f
    internal const val JARI_MERAPAT = 3f
    /** Seorang pedagang lain di sebuah kampung dianggap sama dengan sekian petak lebih jauh. */
    internal const val JARAK_RAMAI = 25f
}
