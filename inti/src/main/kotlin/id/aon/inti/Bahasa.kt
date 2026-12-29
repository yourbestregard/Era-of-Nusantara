package id.aon.inti

import kotlin.reflect.KProperty

/**
 * Bahasa tulisan di game. Suara orang tetap berbahasa Indonesia di semua pilihan.
 *
 * Bahasa hanya pilihan tampilan di HP ini: tidak boleh memengaruhi hitungan permainan, dan tidak ikut
 * ditulis ke simpanan, sidik jari, atau pesan ke server. Jadi jangan menyimpan hasil [dwi] di keadaan
 * permainan; simpan kodenya, lalu terjemahkan saat ditampilkan.
 */
enum class Bahasa(val kode: String, val nama: String) {
    INDONESIA("id", "Bahasa Indonesia"),
    INGGRIS("en", "English");

    companion object {
        /** Yang sedang dipakai; diatur layar Pengaturan. */
        @Volatile
        var kini = INDONESIA

        fun dari(kode: String?) = values().firstOrNull { it.kode == kode } ?: INDONESIA
    }
}

/** Teks untuk pemain menurut [Bahasa.kini]. Setiap teks baru ditulis dalam kedua bahasa; `BahasaTest` menagihnya. */
fun dwi(indonesia: String, inggris: String) = if (Bahasa.kini == Bahasa.INGGRIS) inggris else indonesia

/** Untuk kalimat Inggris saja: `1 villager`, `3 villagers`. */
fun jamak(n: Int, satu: String) = if (n == 1) "1 $satu" else "$n ${jamakInggris(satu)}"

private fun jamakInggris(satu: String) = when {
    satu.endsWith("man") -> satu.dropLast(2) + "en"
    satu.endsWith("y") -> satu.dropLast(1) + "ies"
    else -> satu + "s"
}

/**
 * Teks tetap dalam dua bahasa, untuk enum dan daftar yang hanya dibuat sekali. Tulis `"Kayu" en "Wood"`,
 * lalu `val nama by nama` di kelasnya supaya yang membaca `nama` mendapat bahasa yang sedang dipakai.
 */
class Dwi(val indonesia: String, val inggris: String) {
    val teks get() = dwi(indonesia, inggris)
    operator fun getValue(pemilik: Any?, sifat: KProperty<*>) = teks
}

infix fun String.en(inggris: String) = Dwi(this, inggris)
