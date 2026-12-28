package id.aon.inti

import kotlin.math.abs

/**
 * Komputer memagari inti kotanya, beberapa petak sekali bangun, mulai dari yang menghadap lawan. Ruas yang
 * dijebol atau yang baru terbuka karena pohonnya ditebang ditutup lagi di putaran berikutnya.
 */
internal class JuruPagar(private val permainan: Permainan, private val s: Pihak) {
    private val tingkat get() = s.kesulitan
    /** Detik permainan saat pagarnya diperiksa lagi. */
    var berikut = 0f
    /** Tepi kotak yang dipagari: kiri, atas, kanan, bawah. Ditetapkan sekali, saat mulai memagari. */
    var kotak: List<Int> = emptyList()
    /** Petak yang terkepung pohon dan pagar: tidak bisa didatangi tukang, dan memang tidak perlu dipagari. */
    val terkepung = LinkedHashSet<Int>()

    /** Fondasi pagar yang terbengkalai dikerjakan lagi, oleh satu regu saja. */
    fun lanjutkan(tukang: (Int, Int) -> List<Warga>) {
        val sisa = s.gedung.filter { it.jenis.dinding && !it.selesai && !it.runtuh }
        if (sisa.isEmpty() || s.unit.any { it.proyek?.jenis?.dinding == true }) return
        for (b in sisa.take(PERCOBAAN)) {
            if (permainan.suruhLanjutkan(tukang(b.x, b.y), b) > 0) return
            if (terbuka(b)) continue
            terkepung.add(b.y * permainan.peta.lebar + b.x)
            permainan.suruhBongkar(s, b)
        }
    }

    /** Ada petak di sebelah [b] yang tersambung dengan kotanya. */
    private fun terbuka(b: Bangunan): Boolean {
        val cari = permainan.pencari[s.nomor]
        val kota = permainan.kota.pintu(s.candi)?.let(cari::nomorDaratan) ?: return true
        return (-1..1).any { dy -> (-1..1).any { dx -> (dx != 0 || dy != 0) && cari.bisa(b.x + dx, b.y + dy) && cari.nomorDaratan((b.y + dy) * permainan.peta.lebar + b.x + dx) == kota } }
    }

    /** true = ada pagar yang baru dirancang. [hemat] = kayunya sedang dikumpulkan untuk hal lain. */
    fun pikir(lawan: Pihak, hemat: Boolean, tukang: (Int, Int) -> List<Warga>): Boolean {
        if (tingkat.pagar <= 0f || permainan.waktu < maxOf(berikut, tingkat.seranganPertama * tingkat.pagar) || s.terancam > 0f) return false
        berikut = permainan.waktu + SELANG
        if (hemat || s.gedung.any { it.jenis.dinding && !it.selesai && !it.runtuh }) return false
        if (kotak.isEmpty()) kotak = ukur()
        val bata = tingkat.imbangi && s.zaman >= JenisBangunan.BENTENG.zaman
        // Seluruhnya berpagar kayu dulu, lalu ditingkatkan menjadi bata bila batunya berlebih.
        for (jenis in listOfNotNull(JenisBangunan.PAGAR, JenisBangunan.BENTENG.takeIf { bata })) for (sisi in urutan(lawan)) {
            val (x0, y0, x1, y1) = garis(sisi)
            val semua = permainan.pertahanan.rencana(s, jenis, x0, y0, x1, y1, SELANG_GERBANG)
                .let { r -> if (terkepung.isEmpty()) r else RencanaPagar(r.jenis, r.ruas.filter { it.y * permainan.peta.lebar + it.x !in terkepung }) }
            if (semua.ruas.isEmpty()) continue
            val r = terbeli(semua) ?: return false
            val awal = r.ruas.first()
            return permainan.pertahanan.bangun(s, r, tukang(awal.x, awal.y))
        }
        return false
    }

    /** Bagian awal [r] yang bahannya cukup; null bila terlalu sedikit untuk dikerjakan. */
    private fun terbeli(r: RencanaPagar): RencanaPagar? {
        val kayu = permainan.punya(s, Sumber.KAYU) - SISA_KAYU
        val batu = permainan.punya(s, Sumber.BATU) - SISA_BATU
        return (minOf(SEKALI, r.ruas.size) downTo minOf(SEDIKITNYA, r.ruas.size)).map(r::sebagian).firstOrNull { it.kayu <= kayu && (it.batu == 0 || it.batu <= batu) }
    }

    /** Kotak yang memuat bangunan-bangunan di sekitar pusat kota, dengan ruang untuk berjalan di dalamnya. */
    private fun ukur(): List<Int> {
        val c = s.candi
        val inti = s.gedung.filter { !it.runtuh && !it.jenis.pertahanan && !it.jenis.pesisir && maxOf(abs(it.x - c.x), abs(it.y - c.y)) <= JARI_MAKS }
        fun jauh(pilih: (Bangunan) -> Int) = (inti.maxOf(pilih) + LUANG).coerceIn(JARI_MIN, JARI_MAKS)
        return listOf(c.x - jauh { c.x - it.x + it.setengahX }, c.y - jauh { c.y - it.y + it.setengahY }, c.x + jauh { it.x - c.x + it.setengahX }, c.y + jauh { it.y - c.y + it.setengahY })
    }

    /** Sisi 0 = kiri, 1 = atas, 2 = kanan, 3 = bawah; yang menghadap [lawan] lebih dulu. */
    private fun urutan(lawan: Pihak): List<Int> {
        val dx = lawan.candi.x - s.candi.x
        val dy = lawan.candi.y - s.candi.y
        val mendatar = if (dx < 0) 0 else 2
        val tegak = if (dy < 0) 1 else 3
        val depan = if (abs(dx) >= abs(dy)) listOf(mendatar, tegak) else listOf(tegak, mendatar)
        return depan + depan.map { (it + 2) % 4 }
    }

    private fun garis(sisi: Int): List<Int> {
        val (kiri, atas, kanan, bawah) = kotak
        return when (sisi) {
            0 -> listOf(kiri, atas, kiri, bawah)
            1 -> listOf(kiri, atas, kanan, atas)
            2 -> listOf(kanan, atas, kanan, bawah)
            else -> listOf(kiri, bawah, kanan, bawah)
        }
    }

    companion object {
        private const val SELANG = 10f
        /** Petak yang dirancang sekaligus, supaya kayunya tidak perlu ditabung lama. */
        private const val SEKALI = 12
        private const val SEDIKITNYA = 4
        private const val SELANG_GERBANG = 11
        private const val PERCOBAAN = 4
        private const val LUANG = 3
        private const val JARI_MIN = 9
        private const val JARI_MAKS = 18
        private const val SISA_KAYU = 25
        private const val SISA_BATU = 50
    }
}
