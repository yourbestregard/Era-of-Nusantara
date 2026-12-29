package id.aon.inti

/**
 * Dukun mengendalikan satu orang lawan. Selama dukunnya hidup orang itu menjadi milik kerajaan si
 * dukun dan bisa diperintahnya; begitu dukunnya gugur ia langsung kembali ke kerajaannya sendiri.
 */
internal class Sihir(private val p: Permainan) {
    /** Mantra yang selesai pada langkah ini. Dilaksanakan sesudah semua orang bergerak; tidak disimpan. */
    private val selesai = ArrayList<Pair<Warga, Warga>>()

    /** Dukun [d] bisa mengendalikan [o]. */
    fun bisa(d: Warga, o: Warga) = o.nyawa > 0 && !o.tidur && !o.pegawai && !o.jenis.laut && !o.jenis.liar && o.jenis != JenisUnit.DATU && o.jenis != JenisUnit.DUKUN &&
        o.asal < 0 && p.bermusuhan(d.pihak, o.pihak) && !kebal(o)

    /** Di dekat tabib atau balai tabib kerajaannya sendiri orang tidak mempan disihir. */
    fun kebal(o: Warga) = p.kebal(o.pihak) || p.pengobatan.didampingi(o) || p.pihak[o.pihak].gedung.any {
        it.jenis == JenisBangunan.BALAI_TABIB && it.selesai && !it.runtuh && it.kacau <= 0f && hypot(it.x + 0.5f - o.x, it.y + 0.5f - o.y) <= Permainan.JARI_TABIB
    }

    /** Makin besar, makin ingin dikendalikan; dipakai dukun yang memilih sendiri sasarannya. */
    fun harga(o: Warga): Float = if (!o.tempur) 0f else o.nyawa + 8f * o.daya / o.jedaSerang

    /** Mantra [d] kepada [o] selesai dibaca. */
    fun rapal(d: Warga, o: Warga) {
        selesai.add(d to o)
        d.incaran = null
        d.menyerang = false
    }

    fun majukan(detik: Float) {
        for ((d, o) in selesai) if (d.nyawa > 0 && bisa(d, o)) kendalikan(d, o)
        selesai.clear()
        var lepas: ArrayList<Warga>? = null
        for (s in p.pihak) for (w in s.unit) {
            val d = w.pengendali ?: continue
            if (p.pengobatan.ditahan(w)) {
                w.bebas += detik
                p.pengobatan.rawat(w, w.asal)
                if (w.incaranGedung?.pihak == w.asal) p.batalkan(w)
            } else w.bebas = maxOf(0f, w.bebas - detik)
            // Sesudah kedua kerajaan berdamai, orangnya dikembalikan.
            if (w.bebas >= Pengobatan.LAMA_BEBAS || d.nyawa <= 0 || d.kendalian !== w || p.pihak[d.pihak].kalah || !p.bermusuhan(d.pihak, w.asal)) (lepas ?: ArrayList<Warga>().also { lepas = it }).add(w)
        }
        lepas?.forEach(::lepaskan)
    }

    private fun kendalikan(d: Warga, o: Warga) {
        val asal = o.pihak
        // Yang lama dilepas pada pemeriksaan sesudah ini, sebab dukunnya sudah mengendalikan orang lain.
        pindahkan(o, d.pihak)
        o.asal = asal
        o.pengendali = d
        d.kendalian = o
        o.menyerbu = d.menyerbu
        o.posX = d.posX
        o.posY = d.posY
        p.catat(Kejadian(Bunyi.SIHIR, o.x, o.y, asal, d.pihak, satuan = o.jenis))
        val s = p.pihak[asal]
        if (!s.manusia) p.panggil(s, d.x, d.y, d)
    }

    private fun lepaskan(w: Warga) {
        // Yang gugur selagi dikendalikan tetap tercatat sebagai orang kerajaan asalnya.
        if (w.nyawa <= 0) return
        val asal = w.asal
        val dari = w.pihak
        val olehTabib = w.bebas >= Pengobatan.LAMA_BEBAS
        w.asal = -1
        w.bebas = 0f
        w.pengendali?.let { if (it.kendalian === w) it.kendalian = null }
        w.pengendali = null
        val s = p.pihak[asal]
        // Kerajaannya sudah runtuh: tidak ada tempat untuk kembali.
        if (s.kalah) { w.nyawa = 0; w.menyusup = true; return }
        pindahkan(w, asal)
        if (!s.manusia) {
            w.posX = s.candi.x + 0.5f
            w.posY = s.candi.y + s.candi.setengahY + 1.5f
            if (w.jenis.dagang) w.niaga = -1
        }
        p.catat(Kejadian(Bunyi.SIHIR_LEPAS, w.x, w.y, asal, dari, jumlah = if (olehTabib) 1 else 0, satuan = w.jenis))
    }

    /** [w] berganti kerajaan dan melupakan semua tugasnya. Tidak boleh dipanggil selagi daftar unit sedang ditelusuri. */
    private fun pindahkan(w: Warga, ke: Int) {
        p.batalkan(w)
        w.jalur.clear()
        p.pihak[w.pihak].unit.remove(w)
        w.pihak = ke
        p.pihak[ke].unit.add(w)
        w.terpilih = false
        w.regu = 0
        w.menyerbu = false
        w.mundur = false
        w.muatan = 0
        w.jenisMuatan = null
        w.mengantar = false
        w.tampakOleh = -1
        w.dikenal = w.dikenal or (1 shl ke)
        w.posX = w.x
        w.posY = w.y
    }
}

/** Orang [o] sedang kebal dari mantra karena dekat dengan tabib atau balai tabib kerajaannya. */
fun Permainan.kebalSihir(o: Warga) = !o.jenis.liar && sihir.kebal(o)
