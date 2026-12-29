package id.aon.inti

/**
 * Letak tombol silang dan ceklis di samping bangunan yang sedang ditempatkan: silang di kirinya, ceklis di
 * kanannya. Semua dalam piksel layar; keduanya selalu utuh di dalam [ruang], juga bila bangunannya di tepi
 * atau di luar layar, dan tidak pernah saling menutupi.
 */
class TombolRancangan(val xSilang: Float, val xCeklis: Float, val y: Float) {
    /** Persegi di layar. */
    class Kotak(val kiri: Float, val atas: Float, val kanan: Float, val bawah: Float)

    companion object {
        /**
         * [benda] = tapak bangunan atau garis pagarnya di layar, [jari] = setengah sisi tombol, [celah] = jaraknya
         * ke benda dan ke tombol lain. [kananDi] = tepi kanan yang bebas untuk tombol yang bertengah di ketinggian
         * itu, mis. karena ada peta kecil. [ujungBebas] = bila tidak muat di samping, tombolnya turun ke bawah
         * benda supaya kedua ujungnya tetap bisa ditarik.
         */
        fun atur(benda: Kotak, ruang: Kotak, jari: Float, celah: Float, ujungBebas: Boolean = false, kananDi: (Float) -> Float = { ruang.kanan }): TombolRancangan {
            fun tinggi(y: Float) = y.coerceIn(ruang.atas + jari, maxOf(ruang.atas + jari, ruang.bawah - jari))
            var y = tinggi((benda.atas + benda.bawah) / 2)
            val kiri = benda.kiri - celah - jari
            val kanan = benda.kanan + celah + jari
            if (ujungBebas && (kiri < ruang.kiri + jari || kanan > kananDi(y) - jari)) {
                val turun = benda.bawah + celah + jari
                y = tinggi(if (turun <= ruang.bawah - jari) turun else benda.atas - celah - jari)
            }
            val palingKiri = ruang.kiri + jari
            val palingKanan = maxOf(palingKiri + 2 * jari + celah, kananDi(y) - jari)
            val jarak = 2 * jari + celah
            // Bangunan di luar layar menekan keduanya ke tepi yang sama: yang satu mengalah.
            val silang = kiri.coerceIn(palingKiri, palingKanan - jarak)
            val ceklis = kanan.coerceIn(silang + jarak, palingKanan)
            return TombolRancangan(silang, ceklis, y)
        }
    }
}
