package id.aon.inti

/**
 * Urusan luar kota kerajaan yang dijalankan komputer: merangkul kampung dengan upeti atau pasukan,
 * merebutnya dari kerajaan lain, dan mengirim pedagang ke sana.
 */
internal class Perantau(private val permainan: Permainan, private val s: Pihak) {
    private val tingkat get() = s.kesulitan
    /** Detik permainan saat kampung diperiksa lagi. */
    var berikut = 0f
    /** Nomor kampung yang sedang didatangi pasukannya; -1 = tidak ada. */
    var tujuan = -1

    private val milik get() = permainan.kampung.filter { it.pemegang == s.nomor }

    private fun jauh(k: Kampung) = hypot(k.x - s.candi.x, k.y - s.candi.y)

    private fun terdekat(syarat: (Kampung) -> Boolean) = permainan.kampung.filter(syarat).minWithOrNull(compareBy<Kampung> { jauh(it) }.thenBy { it.nomor })

    /** Jaraknya, ditambah keengganan bila hasilnya belum berguna baginya. */
    private fun enggan(k: Kampung) = jauh(k) + when (k.letak.berkah) {
        null -> if (k.letak.sumber == Sumber.EMAS) -EMAS_LEBIH_MENARIK else 0f
        Berkah.KAPAL -> if (s.gedung.any { it.jenis.pesisir && !it.runtuh }) 30f else 200f
        Berkah.BESI -> if (s.berbengkel) 20f else 90f
        Berkah.GAJAH -> if (s.zaman >= Zaman.KEDATUAN) 20f else 90f
        Berkah.OBAT -> 40f
    }

    /** Kampung sahabat yang bisa didatangi pedagang lewat darat, dan yang hanya lewat laut. */
    private fun niagaDarat() = milik.count { permainan.lewatDarat(s, it) }
    private fun niagaLaut() = milik.count { !permainan.lewatDarat(s, it) && it.pelabuhan >= 0 }

    fun perluPasar() = tingkat.pedagang > 0 && niagaDarat() > 0

    /** Kampung sudah bersahabat dan perangnya sudah berjalan: kayunya disisihkan untuk pasar. */
    fun menungguPasar() = permainan.waktu >= tingkat.seranganPertama * SAAT_PASAR && perluPasar() &&
        s.gedung.none { it.jenis == JenisBangunan.PASAR && !it.runtuh }

    /** [berhemat] = emasnya sedang dikumpulkan untuk hal lain. [siaga] = pasukan yang tidak sedang disuruh. */
    fun pikir(berhemat: Boolean, siaga: List<Warga>) {
        if (permainan.kampung.isEmpty() || permainan.waktu < berikut) return
        berikut = permainan.waktu + SELANG
        if (!berhemat) { upeti(siaga); latih() }
        if (tingkat.membela) kirimPasukan(siaga)
    }

    /** Pasukan pertama didahulukan: emasnya baru dipakai untuk upeti sesudah kotanya terjaga. */
    private fun upeti(siaga: List<Warga>) {
        if (siaga.size < tingkat.gelombangPertama || s.terancam > 0f) return
        val nomor = s.nomor
        if (permainan.kampung.count { it.pemegang == nomor || it.utusan[nomor] >= 0f } >= tingkat.kampung) return
        if (permainan.punya(s, Sumber.EMAS) < permainan.hargaUpeti(nomor) + CADANGAN_EMAS) return
        val k = permainan.kampung.filter { enggan(it) <= JAUH_UPETI && permainan.alasanTidakBisaUpeti(it, nomor) == null }
            .minWithOrNull(compareBy<Kampung> { enggan(it) }.thenBy { it.nomor }) ?: return
        permainan.kirimUpeti(s, k)
    }

    private fun latih() {
        latih(JenisBangunan.PASAR, Latihan.PEDAGANG, minOf(tingkat.pedagang, 2 * niagaDarat()))
        // Kapal dagang yang khas kerajaannya didahulukan begitu zamannya tiba.
        val kapal = Latihan.semuaKhas(s.kerajaan.kode).firstOrNull { it.unit.dagang && s.zaman >= it.zaman } ?: Latihan.KAPAL_DAGANG
        latih(JenisBangunan.DERMAGA, kapal, minOf((tingkat.pedagang + 1) / 2, niagaLaut()))
    }

    private fun latih(tempat: JenisBangunan, l: Latihan, perlu: Int) {
        val b = s.gedung.firstOrNull { it.jenis == tempat && it.selesai && !it.runtuh && it.antrean == 0 } ?: return
        if (s.unit.count { it.jenis.golongan == l.unit.golongan } >= perlu) return
        if (permainan.biayaLatih(l, s.nomor).any { (jenis, n) -> permainan.punya(s, jenis) < n + SISA_BAHAN }) return
        permainan.latih(b, l)
    }

    /**
     * Beberapa prajurit mendatangi kampung sendiri yang sedang direbut, kampung lawan, atau yang masih
     * merdeka. Pos jaganya dipindahkan ke sana, jadi mereka berangkat dan menjaganya sendiri.
     */
    private fun kirimPasukan(siaga: List<Warga>) {
        val lama = permainan.kampung.getOrNull(tujuan)
        if (lama != null) {
            val selesai = lama.pemegang >= 0 && !permainan.bermusuhan(lama.pemegang, s.nomor) && lama.perebut < 0
            val regu = s.unit.filter { it.tempur && it.jenis != JenisUnit.DATU && hypot(it.posX - lama.x, it.posY - lama.y) <= Kampung.JARI }
            if (!selesai && s.terancam <= 0f && regu.isNotEmpty()) return
            for (w in regu) { w.posX = s.candi.x + 0.5f; w.posY = s.candi.y + s.candi.setengahY + 1.5f }
            tujuan = -1
        }
        if (s.terancam > 0f || permainan.waktu < tingkat.seranganPertama * SAAT_PASUKAN || siaga.size < REGU + PENJAGA) return
        fun bisa(k: Kampung) = permainan.lewatDarat(s, k)
        val penuh = milik.size >= tingkat.kampung
        val k = terdekat { bisa(it) && it.pemegang == s.nomor && it.perebut >= 0 }
            ?: terdekat { bisa(it) && jauh(it) <= JAUH_PASUKAN && it.pemegang >= 0 && permainan.bermusuhan(it.pemegang, s.nomor) }
            ?: (if (penuh) null else terdekat { bisa(it) && jauh(it) <= JAUH_PASUKAN / 2 && it.pemegang < 0 && it.utusan[s.nomor] < 0f })
            ?: return
        var musuh = 0
        permainan.lawanSekitar(s.nomor, k.x, k.y, Kampung.JARI + 2f) { o, _ -> if (o.tempur) musuh++ }
        val banyak = maxOf(REGU, musuh + 2)
        if (siaga.size < banyak + PENJAGA) return
        for (w in siaga.sortedWith(compareBy<Warga> { hypot(it.x - k.x, it.y - k.y) }.thenBy { it.id }).take(banyak)) { w.posX = k.x + DEPAN_BALAI; w.posY = k.y }
        tujuan = k.nomor
    }

    companion object {
        private const val SELANG = 4f
        /** Kelipatan waktu serangan pertama ketika regu pertama boleh berangkat, dan ketika kayu disisihkan untuk pasar. */
        private const val SAAT_PASUKAN = 1f
        private const val SAAT_PASAR = 2f
        private const val CADANGAN_EMAS = 60
        private const val SISA_BAHAN = 20
        private const val JAUH_UPETI = 130f
        private const val JAUH_PASUKAN = 90f
        private const val EMAS_LEBIH_MENARIK = 15f
        /** Balainya sendiri tertutup: berkumpulnya di depannya. */
        private const val DEPAN_BALAI = 2f
        private const val REGU = 4
        private const val PENJAGA = 2
    }
}
