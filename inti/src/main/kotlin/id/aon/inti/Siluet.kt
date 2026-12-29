package id.aon.inti

import kotlin.math.sqrt

/** Garis tepi mengikuti bentuk sebuah gambar, untuk menandai benda yang dipilih pemain. */
object Siluet {
    /**
     * Pekatnya garis di tiap piksel, 0..1, selebar [tebal] piksel di luar bentuk [isi] yang lebarnya [lebar].
     * [isi] sudah diberi tepi kosong selebar garisnya. Rongga di dalam bentuk, mis. sela tiang rumah
     * panggung, tidak diberi garis supaya yang tampak hanya bentuk luarnya.
     */
    fun tepi(isi: BooleanArray, lebar: Int, tebal: Float): FloatArray {
        val jauh = jarak(isi, lebar)
        val luar = luar(isi, lebar)
        return FloatArray(isi.size) { if (luar[it]) (tebal + 1f - jauh[it]).coerceIn(0f, 1f) else 0f }
    }

    /** Piksel kosong yang tersambung ke tepi gambar, jadi bukan rongga di dalam bentuknya. */
    fun luar(isi: BooleanArray, lebar: Int): BooleanArray {
        val tinggi = isi.size / lebar
        val luar = BooleanArray(isi.size)
        val antre = IntArray(isi.size)
        var akhir = 0
        fun masuk(i: Int) { if (!isi[i] && !luar[i]) { luar[i] = true; antre[akhir++] = i } }
        for (x in 0 until lebar) { masuk(x); masuk((tinggi - 1) * lebar + x) }
        for (y in 0 until tinggi) { masuk(y * lebar); masuk(y * lebar + lebar - 1) }
        var awal = 0
        while (awal < akhir) {
            val i = antre[awal++]
            val x = i % lebar
            if (x > 0) masuk(i - 1)
            if (x < lebar - 1) masuk(i + 1)
            if (i >= lebar) masuk(i - lebar)
            if (i < isi.size - lebar) masuk(i + lebar)
        }
        return luar
    }

    /** Jarak tiap piksel ke piksel [isi] terdekat, dihitung sekali jalan menurun lalu mendatar. */
    fun jarak(isi: BooleanArray, lebar: Int): FloatArray {
        val tinggi = isi.size / lebar
        // Kolom demi kolom: jarak tegak ke isi terdekat.
        val tegak = IntArray(isi.size)
        for (x in 0 until lebar) {
            var n = JAUH
            for (y in 0 until tinggi) { val i = y * lebar + x; n = if (isi[i]) 0 else minOf(JAUH, n + 1); tegak[i] = n }
            n = JAUH
            for (y in tinggi - 1 downTo 0) { val i = y * lebar + x; n = if (isi[i]) 0 else minOf(JAUH, n + 1); tegak[i] = minOf(tegak[i], n) }
        }
        // Baris demi baris: sampul terbawah dari parabola tiap kolom (Felzenszwalb dan Huttenlocher).
        val hasil = FloatArray(isi.size)
        val puncak = IntArray(lebar)
        val batas = FloatArray(lebar + 1)
        for (y in 0 until tinggi) {
            val awal = y * lebar
            fun f(x: Int) = tegak[awal + x].toFloat().let { it * it }
            var k = 0
            puncak[0] = 0
            batas[0] = Float.NEGATIVE_INFINITY
            batas[1] = Float.POSITIVE_INFINITY
            for (q in 1 until lebar) {
                var s: Float
                while (true) {
                    val v = puncak[k]
                    s = (f(q) + q * q - f(v) - v * v) / (2f * (q - v))
                    if (s > batas[k]) break
                    k--
                }
                k++
                puncak[k] = q
                batas[k] = s
                batas[k + 1] = Float.POSITIVE_INFINITY
            }
            k = 0
            for (q in 0 until lebar) {
                while (batas[k + 1] < q) k++
                val dx = (q - puncak[k]).toFloat()
                hasil[awal + q] = sqrt(dx * dx + f(puncak[k]))
            }
        }
        return hasil
    }

    /** Lebih jauh dari tebal garis mana pun. */
    private const val JAUH = 1000
}
