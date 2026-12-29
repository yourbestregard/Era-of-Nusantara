package id.aon.inti

/** Musim berganti tiap [HARI] hari permainan, dimulai dari kemarau. */
enum class Musim(nama: Dwi, pengaruh: Dwi) {
    KEMARAU("Kemarau" en "Dry season", "sungai surut dan bisa direnangi" en "rivers run low and can be swum across"),
    HUJAN("Hujan" en "Rainy season", "sawah dipanen lebih cepat, tetapi sungai meluap: lewatlah jembatan" en "rice fields are harvested faster, but rivers flood: use the bridges");

    val nama by nama
    val pengaruh by pengaruh

    companion object {
        const val HARI = 2
        const val LAMA = HARI * (Permainan.DETIK_SIANG + Permainan.DETIK_MALAM)
        /** Pengali laju panen sawah selama musim hujan. */
        const val PANEN_SAWAH = 1.35f
        /** Pengali laju berenang di sungai yang meluap, dan nyawa yang hilang tiap detik (tidak sampai gugur). */
        const val LAJU_RENANG = 0.4f
        const val LUKA_ARUS = 2
        /** Hujan turun dan reda bergantian selama musimnya, tiap sekian detik. */
        private const val BABAK = 60f
        private const val PERALIHAN = 8f
        private const val PELUANG = 65

        fun saat(waktu: Float) = values()[(waktu / LAMA).toInt() % 2]

        /** Lebat hujan 0..1. Hujan pertama turun begitu musimnya tiba. */
        fun lebat(waktu: Float): Float {
            val ini = (waktu / BABAK).toInt()
            val peralihan = ((waktu - ini * BABAK) / PERALIHAN).coerceIn(0f, 1f)
            val tadi = babak(ini - 1)
            return tadi + (babak(ini) - tadi) * peralihan
        }

        private fun babak(n: Int): Float {
            val mulai = n * BABAK
            if (n < 0 || saat(mulai) != HUJAN) return 0f
            val acak = Peta.acak(n, 41) % 100
            return if (mulai.mod(LAMA) < BABAK) 1f else if (acak < PELUANG) 0.55f + acak / 100f * 0.7f else 0f
        }
    }
}

val Permainan.musim get() = Musim.saat(waktu)

/** Lebat hujan yang sedang turun, 0..1; hanya untuk tampilan dan bunyinya. */
val Permainan.hujan get() = Musim.lebat(waktu)

/** Detik sampai musim berganti. */
val Permainan.sisaMusim get() = Musim.LAMA - waktu.mod(Musim.LAMA)
