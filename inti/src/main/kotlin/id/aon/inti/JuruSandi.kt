package id.aon.inti

/**
 * Komputer memakai telik sandi, anjing penjaga, dan dukun, serta melawan dukun lawannya. Ia hanya
 * memakai yang dilihatnya sendiri: bangunan yang pernah tampak, dan orang yang sedang tampak.
 */
internal class JuruSandi(private val permainan: Permainan, private val s: Pihak) {
    /** Kapan telik sandi berikutnya boleh dilatih, dalam detik permainan, dan banyaknya yang sudah dikirim. */
    var berikut = 0f
    var dikirim = 0

    private val tingkat get() = s.kesulitan

    /** [hemat] = uangnya sedang ditabung atau pasukannya belum cukup: tidak melatih apa-apa. */
    fun pikir(lawan: Pihak?, hemat: Boolean) {
        if (tingkat.anjing == 0) return
        if (tingkat.imbangi) incarDukun()
        aturDukun()
        for (w in s.unit) if (w.jenis == JenisUnit.TELIK_SANDI && w.nyawa > 0 && w.asal < 0) kirim(w, lawan)
        tempatkanAnjing()
        if (!hemat && permainan.waktu >= tingkat.seranganPertama) latih(lawan)
    }

    private fun gedung(jenis: JenisBangunan) = s.gedung.firstOrNull { it.jenis == jenis && it.selesai && !it.runtuh }

    private fun latih(lawan: Pihak?) {
        fun kurang(l: Latihan, banyak: Int) = permainan.dimiliki(s, l) < banyak
        if (kurang(Latihan.ANJING, tingkat.anjing)) gedung(JenisBangunan.BARAK)?.let { if (it.antrean < 3 && permainan.latih(it, Latihan.ANJING)) return }
        if (kurang(Latihan.DUKUN, tingkat.dukun)) gedung(JenisBangunan.BALAI_TABIB)?.let { if (permainan.latih(it, Latihan.DUKUN)) return }
        if (lawan == null || permainan.waktu < berikut || !permainan.sedaratan(s, lawan) || !kurang(Latihan.TELIK_SANDI, 1) || sasaran(lawan, null) == null) return
        gedung(JenisBangunan.BARAK)?.let { if (it.antrean < 3 && permainan.latih(it, Latihan.TELIK_SANDI)) berikut = permainan.waktu + tingkat.telik }
    }

    // ---------- telik sandi ----------

    /** Bangunan [lawan] yang pernah dilihatnya: bergantian mencuri, mengacau, lalu mengintip. */
    private fun sasaran(lawan: Pihak, w: Warga?): Bangunan? {
        val urut = GILIRAN[dikirim % GILIRAN.size]
        return lawan.gedung.filter { b ->
            permainan.sandi.siasat(b) != null && b.selesai && !b.runtuh && permainan.tampak(b, s.nomor) &&
                (w == null || permainan.sandi.bisaMasuk(w, b)) && !(tingkat.imbangi && berbahaya(b))
        }.minWithOrNull(compareBy<Bangunan> { if (permainan.sandi.siasat(it) == urut) 0 else 1 }
            .thenBy { if (w == null) 0f else hypot(it.x - w.x, it.y - w.y) }.thenBy { it.id })
    }

    /** Ada menara yang pernah dilihatnya atau anjing yang sedang tampak di dekat [b]. */
    private fun berbahaya(b: Bangunan): Boolean {
        for (o in permainan.pihak) {
            if (!permainan.bermusuhan(s.nomor, o.nomor)) continue
            if (o.gedung.any { it !== b && it.jenis == JenisBangunan.MENARA && !it.runtuh && permainan.tampak(it, s.nomor) && hypot(it.x - b.x + 0f, it.y - b.y + 0f) <= Sandi.JARI_MENARA + 1f }) return true
            if (o.unit.any { it.jenis == JenisUnit.ANJING && it.nyawa > 0 && hypot(it.x - b.x, it.y - b.y) <= Sandi.JARAK_ENDUS + 2f && permainan.tampak(it, s.nomor) }) return true
        }
        return false
    }

    private fun kirim(w: Warga, lawan: Pihak?) {
        if (w.incaranGedung != null || w.berjalan || w.diKapal != null) return
        val b = lawan?.let { sasaran(it, w) } ?: return
        if (permainan.suruhSerang(listOf(w), null, b) > 0) dikirim++
    }

    // ---------- anjing ----------

    /** Tiap anjing menjaga satu tempat: bangunan pusat, istana, lalu barak. */
    private fun tempatkanAnjing() {
        var i = 0
        for (w in s.unit) {
            if (w.jenis != JenisUnit.ANJING || w.asal >= 0 || w.nyawa <= 0) continue
            val b = POS[i++ % POS.size].let { if (it == JenisBangunan.CANDI) s.candi else gedung(it) } ?: s.candi
            val x = b.x + 0.5f
            val y = b.y + b.setengahY + 2.5f
            if (hypot(w.posX - x, w.posY - y) <= GESER_POS) continue
            val t = permainan.cari(w).tujuanSekitar(x.toInt(), y.toInt(), permainan.daratan(w), 1).firstOrNull() ?: continue
            w.posX = t % permainan.peta.lebar + 0.5f
            w.posY = t / permainan.peta.lebar + 0.5f
        }
    }

    // ---------- dukun ----------

    /** Dukunnya membela kota, atau berjalan di belakang gelombang yang berangkat lewat darat. */
    private fun aturDukun() {
        for (d in s.unit) {
            if (d.jenis != JenisUnit.DUKUN || d.nyawa <= 0 || d.tidur || d.incaran != null) continue
            if (d.kendalian == null) {
                val korban = calonKorban(d)
                if (korban != null && permainan.suruhSerang(listOf(d), korban, null) > 0) continue
            }
            val depan = s.unit.filter { it.menyerbu && it.berbaris && it.nyawa > 0 && it.diKapal == null && it.asal < 0 && permainan.daratan(it) == permainan.daratan(d) }
                .minWithOrNull(compareBy<Warga> { hypot(it.x - d.x, it.y - d.y) }.thenBy { it.id })
            d.menyerbu = depan != null
            if (depan == null || d.berjalan || hypot(depan.x - d.x, depan.y - d.y) <= JARAK_IRING) continue
            permainan.berangkatkan(listOf(d), depan.x.toInt(), depan.y.toInt())
            d.menyerbu = true
        }
        // Yang dikendalikan ikut ke mana pun dukunnya pergi.
        for (w in s.unit) w.pengendali?.let { w.menyerbu = it.menyerbu; if (!it.menyerbu) { w.posX = it.posX; w.posY = it.posY } }
    }

    /** Orang lawan yang paling berharga di sekitar dukun [d]. */
    private fun calonKorban(d: Warga): Warga? {
        var hasil: Warga? = null
        var nilai = 0f
        permainan.lawanSekitar(s.nomor, d.x, d.y, JARI_KORBAN) { o, jarak ->
            if (o.tempur && permainan.bisaMelawan(d, o) && s.unit.none { it !== d && it.jenis == JenisUnit.DUKUN && it.incaran === o }) {
                val n = permainan.sihir.harga(o) - jarak * 5f
                if (n > nilai || n == nilai && hasil != null && o.id < hasil!!.id) { nilai = n; hasil = o }
            }
        }
        return hasil
    }

    /** Dukun lawan yang tampak didahulukan: orang yang dikendalikannya kembali begitu ia gugur. */
    private fun incarDukun() {
        for (o in permainan.pihak) {
            if (o.kalah || !permainan.bermusuhan(s.nomor, o.nomor)) continue
            for (d in o.unit) {
                if (d.jenis != JenisUnit.DUKUN || d.nyawa <= 0 || d.tidur || d.tersembunyi(s.nomor) || !permainan.tampak(d, s.nomor)) continue
                if (s.unit.count { it.incaran === d } >= PEMBURU_DUKUN) continue
                val w = s.unit.filter {
                    it.berbaris && it.nyawa > 0 && !it.tidur && !it.mundur && it.naikKe == null && it.incaran?.jenis != JenisUnit.DUKUN &&
                        hypot(it.x - d.x, it.y - d.y) <= JARI_BURU && permainan.bisaMelawan(it, d)
                }.minWithOrNull(compareBy<Warga> { hypot(it.x - d.x, it.y - d.y) - if (it.jenis.jarakJauh) JARI_BURU else 0f }.thenBy { it.id }) ?: continue
                val menyerbu = w.menyerbu
                permainan.suruhSerang(listOf(w), d, null)
                w.menyerbu = menyerbu
            }
        }
    }

    private companion object {
        val GILIRAN = arrayOf(Siasat.CURI, Siasat.KACAU, Siasat.CURI, Siasat.INTIP)
        val POS = arrayOf(JenisBangunan.CANDI, JenisBangunan.ISTANA, JenisBangunan.BARAK)
        const val GESER_POS = 4f
        const val JARI_KORBAN = 9f
        /** Dukun berjalan sejauh ini di belakang pasukannya. */
        const val JARAK_IRING = 5f
        const val PEMBURU_DUKUN = 4
        const val JARI_BURU = 12f
    }
}
