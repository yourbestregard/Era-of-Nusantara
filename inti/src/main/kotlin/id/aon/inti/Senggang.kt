package id.aon.inti

import kotlin.math.floor

/*
 * Warga yang menganggur: kembali ke pekerjaan sebelumnya sesudah membangun, dan mencari kerja sendiri sesudah
 * semenit bila pemainnya mengizinkan ([Pihak.cariKerja]). Komputer mengatur warganya sendiri, lihat [Komputer].
 */

/** Banyak pengumpul tiap [Sumber] di kerajaan [nomor], termasuk penggarap ladang, perahu nelayan, dan yang sedang mengantar hasilnya. */
fun Permainan.pengumpul(nomor: Int = sudut): IntArray {
    val hasil = IntArray(Sumber.values().size)
    for (w in pihak[nomor].unit) if (w.nyawa > 0) w.tugas?.let { hasil[it.ordinal]++ }
    return hasil
}

/** Pilihan pemain di layar ini: warganya yang semenit menganggur mencari kerja sendiri. */
val Permainan.cariKerja get() = pihak[sudut].cariKerja

/** Baru selesai membangun dan sebentar lagi kembali ke pekerjaan sebelumnya. */
internal fun akanKembali(w: Warga) = w.usaiBangun && w.kerjaLama != null

/** Jedanya memberi pemain waktu memberi perintah sendiri. */
internal fun Permainan.pekerjakanYangDiam(detik: Float) {
    for (s in pihak) if (s.manusia) for (w in s.unit) {
        if (!tanpaTugas(w)) { w.lamaDiam = 0f; continue }
        val kembali = akanKembali(w)
        if (!kembali && !s.cariKerja) { w.lamaDiam = 0f; continue }
        if (!kembali && malam) continue
        w.lamaDiam += detik
        if (w.lamaDiam < if (kembali) Permainan.DETIK_KEMBALI else Permainan.DETIK_DIAM) continue
        w.lamaDiam = 0f
        if (!beriKerja(s, w, kembali)) w.usaiBangun = false
        // Seorang tiap langkah: mencarinya berat, dan yang berikutnya perlu menghitung yang ini.
        break
    }
}

/**
 * Bangunan yang belum jadi, pekerjaan lamanya, sumber terdekat, lalu yang paling diperlukan. Yang [kembali] sesudah
 * membangun tidak ikut memperbaiki. Bila pemainnya memilih warganya diam, hanya pekerjaan lamanya yang diteruskan.
 */
private fun Permainan.beriKerja(s: Pihak, w: Warga, kembali: Boolean) =
    s.cariKerja && bantuMembangun(s, w, perbaiki = !kembali) || kembaliBekerja(s, w) ||
        s.cariKerja && (kumpulTerdekat(w) || kumpulYangPerlu(s, w))

private fun Permainan.bantuMembangun(s: Pihak, w: Warga, perbaiki: Boolean) =
    s.gedung.filter { !it.runtuh && (!it.selesai || perbaiki && it.rusak) }
        .sortedWith(compareBy<Bangunan> { it.selesai }.thenBy { hypot(it.x - w.x, it.y - w.y) })
        .any { suruhLanjutkan(listOf(w), it) > 0 }

/** Ke ladang atau sumber lamanya; bila habis, ke jenis yang sama di sekitar sana, lalu di sekitarnya sendiri. */
private fun Permainan.kembaliBekerja(s: Pihak, w: Warga): Boolean {
    val jenis = w.kerjaLama ?: return false
    val ladang = w.ladangLama
    if (ladang != null && bisaDidatangi(w, ladang) && suruhGarap(listOf(w), ladang) > 0) return true
    if (mulaiKumpul(w, jenis, w.petakLama, w.buruLama)) return true
    return jenis == Sumber.MAKANAN && garapYangKosong(s, w, Permainan.JARI_BANTU + 0f) || kumpulTerdekat(w, jenis)
}

/** Ladang terdekat yang belum ada penggarapnya, sejauh paling banyak [jari]. */
private fun Permainan.garapYangKosong(s: Pihak, w: Warga, jari: Float = Float.MAX_VALUE): Boolean {
    val b = s.gedung.filter { it.selesai && !it.runtuh && it.jenis.panen > 0f && hypot(it.x + 0.5f - w.x, it.y + 0.5f - w.y) <= jari && pekerjaDi(it) == 0 && bisaDidatangi(w, it) }
        .minByOrNull { hypot(it.x + 0.5f - w.x, it.y + 0.5f - w.y) } ?: return false
    return suruhGarap(listOf(w), b) > 0
}

/** Sumber [jenis] terdekat dengan [w]; null = apa pun jenisnya. */
private fun Permainan.kumpulTerdekat(w: Warga, jenis: Sumber? = null): Boolean {
    val wx = floor(w.x).toInt()
    val wy = floor(w.y).toInt()
    val dekat = ArrayList<Pair<Int, Int>>()
    for (y in wy - Permainan.JARI_BANTU..wy + Permainan.JARI_BANTU) for (x in wx - Permainan.JARI_BANTU..wx + Permainan.JARI_BANTU) {
        if (x !in 0 until peta.lebar || y !in 0 until peta.tinggi) continue
        val ada = peta.sumberDi(x, y) ?: continue
        if (jenis == null || ada == jenis) dekat.add(x to y)
    }
    dekat.sortBy { (x, y) -> hypot(x + 0.5f - w.x, y + 0.5f - w.y) }
    return dekat.take(DICOBA).any { (x, y) -> suruhKumpul(listOf(w), x, y) > 0 }
}

/** Yang paling diperlukan kerajaannya, di mana pun di sekitar kota, asal tempatnya sudah pernah dilihat. */
private fun Permainan.kumpulYangPerlu(s: Pihak, w: Warga): Boolean {
    for (jenis in urutanPerlu(s)) {
        if (jenis == Sumber.MAKANAN && garapYangKosong(s, w)) return true
        val (x, y) = cariSumber(s, jenis, w) { tx, ty -> !peta.ikanDi(tx, ty) && dikenal(tx + 0.5f, ty + 0.5f, s.nomor) } ?: continue
        if (suruhKumpul(listOf(w), x, y) > 0) return true
    }
    return false
}

/**
 * Sumber daya menurut perlunya: persediaannya paling sedikit dibanding kebutuhannya lebih dulu. Tiap pengumpulnya
 * dihitung seperti [PER_PENGUMPUL] satuan persediaan, supaya beberapa warga tidak menyerbu satu jenis bersamaan.
 */
internal fun Permainan.urutanPerlu(s: Pihak): List<Sumber> {
    val pekerja = pengumpul(s.nomor)
    return Sumber.values().sortedBy { (punya(s, it) + PER_PENGUMPUL * pekerja[it.ordinal]) / bobot(it, s.zaman) }
}

/** Kayu dan makanan dipakai hampir semuanya, emas sejak Kedatuan sama perlunya, batu hanya untuk beberapa bangunan. */
private fun bobot(j: Sumber, zaman: Zaman) = when (j) {
    Sumber.KAYU, Sumber.MAKANAN -> 3f
    Sumber.EMAS -> if (zaman == Zaman.WANUA) 2f else 3f
    Sumber.BATU -> 1f
}

private const val PER_PENGUMPUL = 25
private const val DICOBA = 12
