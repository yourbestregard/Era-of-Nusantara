package id.aon.inti

/**
 * Pilihan Lindungi Datu: penguasa tiap kerajaan ikut turun ke medan. Ia menyemangati pasukan di
 * dekatnya, dan kerajaannya runtuh bila ia gugur walaupun bangunan pusatnya masih berdiri.
 */
object Datu {
    /** Pasukan sendiri sejauh ini darinya menyerang [SEMANGAT] kali lebih kuat. */
    const val JARI = 6f
    const val SEMANGAT = 1.2f
}

/** Komputer menjaga datunya: di dekat bangunan pusat, ikut membela kota selagi kuat, dan menghindar selagi lemah. */
internal class PengawalDatu(private val permainan: Permainan, private val s: Pihak) {
    /** Kapan terakhir kali ada lawan di dekatnya, dalam detik permainan. */
    var saatTerancam = -LAMA_BERLINDUNG

    fun pikir() {
        val d = s.datu?.takeIf { it.nyawa > 0 && it.diKapal == null } ?: return
        var lawan = 0
        permainan.lawanSekitar(s.nomor, d.x, d.y, JARI_WASPADA) { o, _ -> if (o.tempur) lawan++ }
        val waktu = permainan.waktu
        if (lawan > 0) saatTerancam = waktu
        d.didalam?.let { if (waktu - saatTerancam >= LAMA_BERLINDUNG) permainan.pertahanan.keluar(d) }
        if (d.didalam != null || d.masukKe != null) return
        val kawan = s.unit.count { it !== d && it.tempur && !it.jenis.laut && it.nyawa > 0 && hypot(it.x - d.x, it.y - d.y) <= JARI_WASPADA }
        val lemah = d.nyawa < d.nyawaPenuh * NYAWA_AMAN || lawan > kawan + 1
        val c = s.candi
        val jauh = hypot(d.x - c.x - 0.5f, d.y - c.y - 0.5f)
        if (lawan > 0 && lemah) {
            val tempat = s.gedung.filter { (it === s.candi || it.jenis == JenisBangunan.MENARA) && it.selesai && !it.runtuh }.sortedBy { hypot(it.x - d.x, it.y - d.y) }
            if (tempat.any { permainan.suruhIsi(listOf(d), it) > 0 }) return
        }
        // Datu tidak mengejar sampai ke luar kota.
        if (jauh > JARI_KOTA || lawan > 0 && lemah && jauh > JARI_PULANG) {
            if (d.mundur) return
            d.incaran = null
            d.incaranGedung = null
            d.jalur.clear()
            d.mundur = true
        }
    }

    private companion object {
        const val JARI_WASPADA = 9f
        const val JARI_KOTA = 14f
        const val JARI_PULANG = 5f
        const val NYAWA_AMAN = 0.6f
        /** Ia keluar lagi sesudah sekian detik tidak ada lawan di dekatnya. */
        const val LAMA_BERLINDUNG = 12f
    }
}
