package id.aon.inti

/**
 * Urusan komputer dengan kerajaan lain bila [Pilihan.GANTI_TIM] menyala: menjawab dan mengajukan damai,
 * sesekali mengingkarinya, dan mengirim pasukan membantu sekutu yang kotanya diserang.
 */
internal class JuruDamai(private val permainan: Permainan, private val s: Pihak) {
    private val tingkat get() = s.kesulitan
    /** Detik permainan saat ia menimbang lagi hendak berdamai atau bermusuhan dengan siapa. */
    var berikut = 0f
    /** Nomor sekutu yang kotanya sedang dijaga sebagian pasukannya; -1 = tidak ada. */
    var dibantu = -1

    /** Komputer yang menggantikan pemain terputus tidak mengubah hubungan yang ditinggalkannya. */
    private val berwenang get() = permainan.susunan.aturan.gantiTim && permainan.susunan.peserta[s.nomor].kendali == Kendali.KOMPUTER

    /** [siaga] = pasukan yang sedang tidak bertugas. */
    fun pikir(siaga: List<Warga>) {
        if (berwenang) {
            jawabTawaran()
            if (permainan.waktu >= maxOf(berikut, tingkat.seranganPertama + s.nomor * SELISIH)) {
                berikut = permainan.waktu + if (tawarkan() || ingkari()) SELANG_SESUDAH else SELANG
            }
        }
        bantu(siaga)
    }

    private fun lawan() = permainan.lawanDari(s.nomor)

    private fun jawabTawaran() {
        for (o in 0 until permainan.banyakPihak) {
            val sisa = permainan.tawaranDamai(o, s.nomor)
            if (sisa <= 0f || sisa > Hubungan.LAMA_TAWARAN - LAMA_MENIMBANG) continue
            val sebab = alasanMenolak(o)
            permainan.hubungan.jawab(s.nomor, o, sebab == null, sebab)
        }
    }

    /** null bila komputer ini mau berdamai dengan kerajaan [o]. */
    fun alasanMenolak(o: Int): Penolakan? {
        val lain = lawan().filter { it != o }
        if (lain.isEmpty()) return Penolakan.TERAKHIR
        val diingkari = permainan.hubungan.ingkar[o * permainan.banyakPihak + s.nomor]
        if (diingkari >= 0f && permainan.waktu - diingkari < LAMA_DENDAM) return Penolakan.DENDAM
        val kuat = permainan.kekuatan(s.nomor)
        val kuatnya = permainan.kekuatan(o)
        val terkuat = lain.maxOf(permainan::kekuatan)
        var mau = 0
        if (lain.size >= 2) mau++
        if (terkuat * 10 >= kuat * 12) mau++
        if (kuatnya * 10 >= kuat * 15) mau++
        if (kuatnya * 2 < kuat) mau--
        if (pengepung().any { it != o }) mau++
        if (s.komputer?.incaran == o && s.unit.any { it.menyerbu }) mau--
        if (tingkat == Kesulitan.MUDAH) mau++
        if (tingkat == Kesulitan.SANGAT_SULIT) mau--
        val hidup = (0 until permainan.banyakPihak).count { !permainan.kalah(it) }
        val sekutu = (0 until permainan.banyakPihak).count { !permainan.kalah(it) && !permainan.bermusuhan(it, s.nomor) }
        // Hampir semuanya sudah bersatu: tidak ada lagi yang diperebutkan.
        if ((sekutu + 1) * 3 > hidup * 2) return if (mau >= 3) null else Penolakan.BANYAK_SEKUTU
        return if (mau >= 1) null else Penolakan.KUAT
    }

    /** Kerajaan yang pasukannya sedang berada di kota ini. */
    private fun pengepung(kota: Pihak = s): Set<Int> = penyerang(kota).mapTo(LinkedHashSet()) { it.pihak }

    private fun penyerang(kota: Pihak): List<Warga> {
        val hasil = ArrayList<Warga>()
        permainan.lawanSekitar(kota.nomor, kota.candi.x + 0.5f, kota.candi.y + 0.5f, permainan.tanah.jangkauan(kota) + JARI_KOTA) { o, _ ->
            if (o.tempur && !o.jenis.laut && permainan.bermusuhan(o.pihak, s.nomor)) hasil.add(o)
        }
        return hasil
    }

    /** Terdesak: tawarkan damai kepada yang terkuat di antara yang mau diajaknya. */
    private fun tawarkan(): Boolean {
        val lawan = lawan()
        if (lawan.size < 2) return false
        val kuat = permainan.kekuatan(s.nomor)
        val terdesak = s.terancam > 0f && pengepung().any { permainan.kekuatan(it) > kuat } || lawan.any { permainan.kekuatan(it) >= kuat * 2 }
        if (!terdesak) return false
        val o = lawan.filter { permainan.alasanTidakBisaDamai(it, s.nomor) == null && alasanMenolak(it) == null }
            .maxWithOrNull(compareBy<Int> { permainan.kekuatan(it) }.thenByDescending { it }) ?: return false
        return permainan.hubungan.ajukan(s.nomor, o)
    }

    /** Yang cerdik mengingkari damai dengan sekutu yang sudah jauh lebih lemah, bila tidak ada lawan lain yang berarti. */
    private fun ingkari(): Boolean {
        if (!tingkat.imbangi || s.terancam > 0f) return false
        val kuat = permainan.kekuatan(s.nomor)
        if (lawan().any { permainan.kekuatan(it) * 10 >= kuat * 8 }) return false
        val o = (0 until permainan.banyakPihak).firstOrNull { o ->
            // Tim yang ditentukan sebelum mulai tidak pernah diingkari komputer.
            val sejak = permainan.hubungan.sejak[s.nomor * permainan.banyakPihak + o]
            sejak >= 0f && permainan.waktu - sejak >= LAMA_SETIA && permainan.alasanTidakBisaMusuh(o, s.nomor) == null && permainan.kekuatan(o) * 10 < kuat * 4
        } ?: return false
        return permainan.hubungan.musuhi(s.nomor, o)
    }

    /**
     * Separuh pasukan yang senggang menjaga kota sekutu sepulau yang diserang. Pos jaganya dipindahkan ke
     * sana, jadi mereka berangkat, bertahan, dan pulang sendiri.
     */
    private fun bantu(siaga: List<Warga>) {
        if (dibantu >= 0) {
            val o = permainan.pihak[dibantu]
            if (!o.kalah && !permainan.bermusuhan(dibantu, s.nomor) && s.terancam <= 0f && o.terancam > 0f) return
            val (x, y) = depan(o)
            val (rx, ry) = depan(s)
            for (w in s.unit) if (w.tempur && !w.jenis.laut && w.jenis != JenisUnit.DATU && hypot(w.posX - x, w.posY - y) <= JARI_POS) { w.posX = rx; w.posY = ry; if (w.incaran == null) w.jalur.clear() }
            dibantu = -1
        }
        if (!tingkat.membela || s.terancam > 0f || siaga.size < REGU) return
        val o = permainan.pihak.filter { it !== s && !it.kalah && it.terancam > 0f && !permainan.bermusuhan(it.nomor, s.nomor) && permainan.sedaratan(s, it) }
            .minWithOrNull(compareBy<Pihak> { hypot(it.candi.x - s.candi.x + 0f, it.candi.y - s.candi.y + 0f) }.thenBy { it.nomor }) ?: return
        val musuh = penyerang(o).size
        if (musuh == 0) return
        val (x, y) = depan(o)
        for (w in siaga.sortedWith(compareBy<Warga> { hypot(it.x - x, it.y - y) }.thenBy { it.id }).take(minOf(siaga.size / 2, musuh + 2))) { w.posX = x; w.posY = y }
        dibantu = o.nomor
    }

    private fun depan(o: Pihak) = o.candi.x + 0.5f to o.candi.y + o.candi.setengahY + 1.5f

    private companion object {
        /** Jawabannya tidak datang seketika. */
        const val LAMA_MENIMBANG = 4f
        const val SELANG = 20f
        const val SELANG_SESUDAH = 240f
        const val SELISIH = 7f
        const val LAMA_DENDAM = 600f
        const val LAMA_SETIA = 480f
        const val JARI_KOTA = 8f
        /** Pos jaga yang berdesakan bergeser sendiri sedikit. */
        const val JARI_POS = 8f
        const val REGU = 4
    }
}
