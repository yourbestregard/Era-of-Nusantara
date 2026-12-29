package id.aon.inti

import kotlin.math.roundToInt

/**
 * Bangunan yang terbakar. Tiap obor juru api memperbesar apinya sampai [Bangunan.api] = 1, dan makin
 * besar makin cepat merusak; sesudah itu obor tambahan percuma, jadi lebih baik menyulut bangunan lain.
 * Apinya mengecil sendiri, jauh lebih cepat di musim hujan, dan warga yang memperbaiki memadamkannya
 * lebih dulu. Bangunan pusat dan yang dari bata tidak terbakar ([JenisBangunan.mudahTerbakar]).
 */
internal class Kebakaran(private val p: Permainan) {
    private val hujan get() = p.musim == Musim.HUJAN

    /** Sebuah obor pihak [oleh] jatuh di atap [b]. */
    fun sulut(b: Bangunan, oleh: Int) {
        if (!b.jenis.mudahTerbakar || p.kebal(b.pihak)) return
        b.api = minOf(1f, b.api + if (hujan) SEOBOR_HUJAN else SEOBOR)
        b.disulut = oleh
    }

    /** Sekali tiap detik: apinya merusak, lalu mengecil. */
    fun majukan(detik: Float) {
        if (p.waktu.toInt() == (p.waktu - detik).toInt()) return
        val reda = if (hujan) REDA_HUJAN else REDA
        for (s in p.pihak) {
            // Daftar bangunannya bisa berubah bila ada yang roboh.
            val terbakar = s.gedung.filter { it.api > 0f && !it.runtuh }
            for (b in terbakar) {
                val oleh = p.pihak[b.disulut]
                if (!p.kebal(s.nomor)) b.nyawa = maxOf(0, b.nyawa - maxOf(1, luka(b, oleh)))
                b.api = maxOf(0f, b.api - reda)
                if (!b.runtuh) continue
                oleh.catatan.merobohkan++
                p.runtuhkan(b)
            }
        }
    }

    private fun luka(b: Bangunan, oleh: Pihak) =
        (b.api * daya(oleh.zaman) * p.kesaktian.tahanan(b.pihak, b.x + 0.5f, b.y + 0.5f)).roundToInt()

    /** Seorang warga menyiram [b] selama [kerja] detik. */
    fun siram(b: Bangunan, kerja: Float) { b.api = maxOf(0f, b.api - SIRAM * kerja) }

    companion object {
        /** Tambahan api tiap obor, dan berkurangnya tiap detik. */
        const val SEOBOR = 0.34f
        const val SEOBOR_HUJAN = 0.17f
        const val REDA = 0.03f
        const val REDA_HUJAN = 0.12f
        /** Yang dipadamkan seorang warga tiap detik. */
        const val SIRAM = 0.1f

        /** Nyawa bangunan yang hilang tiap detik selama apinya penuh, menurut zaman penyulutnya. */
        fun daya(zaman: Zaman) = 10f + 3f * zaman.ordinal
    }
}
