package id.aon.inti.jaringan

import id.aon.inti.DaftarKerajaan
import id.aon.inti.Tim

/**
 * Tim tiap kerajaan di room, dititipkan di antara pilihan permainan yang diteruskan server: satu nama
 * untuk tiga kerajaan menurut urutannya di [DaftarKerajaan], sebab servernya membatasi banyaknya
 * pilihan (16) dan nilainya (1000). Servernya sendiri tidak perlu mengenal tim.
 */
object TimRoom {
    private const val NAMA = "tim"
    private const val SEKALI = 3
    private const val DASAR = Tim.BANYAK + 1

    /** Pilihan yang berubah bila tim sebagian kerajaan di [ubah] diganti dari keadaan [lama]. */
    fun tulis(lama: Map<String, Int>, ubah: Map<String, Int>): Map<String, Int> {
        val semua = DaftarKerajaan.semua.map { it.kode }
        return semua.chunked(SEKALI).withIndex().filter { (_, isi) -> isi.any { it in ubah } }.associate { (i, isi) ->
            "$NAMA$i" to isi.foldRight(0) { kode, n -> n * DASAR + (ubah[kode] ?: lama[kode] ?: Tim.NETRAL).coerceIn(0, Tim.BANYAK) }
        }
    }

    /** Kebalikan [tulis]: hanya yang bertim. [nilai] mengembalikan null bagi yang tidak diatur. */
    fun baca(nilai: (String) -> Int?): Map<String, Int> {
        val hasil = LinkedHashMap<String, Int>()
        DaftarKerajaan.semua.chunked(SEKALI).forEachIndexed { i, isi ->
            var n = maxOf(0, nilai("$NAMA$i") ?: 0)
            for (p in isi) { if (n % DASAR != 0) hasil[p.kode] = n % DASAR; n /= DASAR }
        }
        return hasil
    }
}
