package id.aon.game

import id.aon.inti.JenisUnit

/**
 * Besar badan satuan darat di layar, dalam setengah lebar petak: [tengah] badannya, setengah [lebar]
 * lingkaran pilihannya, dan [tinggi] puncak kepalanya. [langkah] = cepatnya kaki berayun tiap petak.
 */
enum class Postur(val tengah: Float, val lebar: Float, val tinggi: Float, val langkah: Float) {
    ORANG(0.22f, 0.25f, 0.68f, 14f),
    DATU(0.26f, 0.3f, 0.86f, 14f),
    /** Langkah gajah dan derap kuda panjang, jadi kakinya berayun lebih pelan. */
    GAJAH(0.6f, 0.55f, 1.55f, 7f),
    BERKUDA(0.5f, 0.42f, 1.25f, 7f),
    HARIMAU(0.32f, 0.42f, 0.7f, 13f),
    /** Selalu berlari, jadi satu putaran kakinya panjang. */
    ANJING(0.2f, 0.3f, 0.56f, 6.5f),
    /** Tingginya sampai puncak tongkatnya. */
    DUKUN(0.24f, 0.27f, 0.98f, 14f),
    /** Empat orang yang memanggul balok pendobrak. */
    REGU(0.28f, 0.62f, 0.72f, 14f);

    companion object {
        fun dari(j: JenisUnit) = when {
            j.khas?.berkuda == true -> BERKUDA
            j == JenisUnit.PENDOBRAK -> REGU
            j == JenisUnit.GAJAH -> GAJAH
            j == JenisUnit.DATU -> DATU
            j == JenisUnit.HARIMAU -> HARIMAU
            j == JenisUnit.ANJING -> ANJING
            j == JenisUnit.DUKUN -> DUKUN
            else -> ORANG
        }

        /** Arah hadap yang paling jelas untuk ikon: kapal dari samping, kuda, anjing, dan balok serong, yang lain dari depan. */
        fun arahIkon(j: JenisUnit) = if (j.laut) 7 else when (dari(j)) { BERKUDA, REGU, ANJING -> 0; else -> 1 }
    }
}

/** Yang melayang ke sasaran; [panjang] dan [tebal] dalam setengah lebar petak. */
enum class Lemparan(val panjang: Float, val tebal: Float) {
    PANAH(0.3f, 0.035f), LEMBING(0.55f, 0.04f), DAMAK(0.14f, 0.022f);

    companion object {
        /** Menurut satuan yang melepasnya; null = menara. */
        fun dari(j: JenisUnit?) = when (j) {
            JenisUnit.PUHAWANG, JenisUnit.PENUNGGANG_LEMBING, JenisUnit.WARGA -> LEMBING
            JenisUnit.PENYUMPIT -> DAMAK
            else -> PANAH
        }
    }
}
