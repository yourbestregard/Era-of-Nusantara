package id.aon.inti

import kotlin.math.abs
import kotlin.math.floor

/** Pihak bagi hewan liar: bukan milik kerajaan mana pun. */
internal const val ALAM = -1

/** Seekor hewan liar. [badan] dipakai supaya ia bisa diserang seperti yang lain. */
class Satwa internal constructor(val badan: Warga, internal val kawanan: Int = -1) {
    internal var jeda = 0f
    internal var jedaTengok = 0f
    /** Rusa sedang lari, dan sisa detik sampai ia sanggup lari lagi. */
    internal var lari = false
    internal var lelah = 0f
    /** Yang diincar harimau, berapa lama sudah dikejarnya, dan tempatnya keluar dari hutan. */
    internal var mangsa: Warga? = null
    internal var lamaKejar = 0f
    internal var asal = -1
    /** Sudah mengaum sejak keluar dari hutan. */
    internal var terdengar = false
    /** Sisa detik sampai harimau yang pulang ke hutan menghilang; kurang dari nol = belum pulang. */
    internal var pulang = -1f
    val berlari get() = badan.berjalan && (lari || mangsa != null || pulang >= 0f)
}

/** Sekawanan rusa yang merumput di sekitar petak ([x], [y]), di dekat kota pihak [pihak]. */
internal class Kawan(val pihak: Int, var x: Int, var y: Int) {
    /** Sisa detik sampai seekor lahir, atau sampai kawanan baru datang bila sudah habis diburu. */
    var jeda = Rimba.DETIK_BIAK
}

/**
 * Hewan liar. Rusa merumput berkelompok di dekat hutan sekitar tiap kota dan bisa diburu warga;
 * harimau keluar malam hari, mencari warga dan pedagang yang jauh dari api.
 */
class Rimba internal constructor(private val p: Permainan) {
    private val peta = p.peta
    private val isi = ArrayList<Satwa>()
    val satwa: List<Satwa> get() = isi
    internal val kawan = ArrayList<Kawan>()
    internal val acak = Acak(peta.lebar * 31 + p.pihak.size)
    /** Malam terakhir harimau sudah diberi kesempatan keluar. */
    internal var malamTerakhir = -1
    /** Hewan liar tidak bisa melewati gerbang siapa pun. */
    internal val pencari = p.pencariLiar()

    internal fun mulai() {
        for (s in p.pihak) if (s.gedung.isNotEmpty()) repeat(KAWANAN) {
            val (x, y) = padang(s) ?: return@repeat
            kawan.add(Kawan(s.nomor, x, y))
            repeat(SEKAWAN) { lahirkan(kawan.lastIndex) }
        }
    }

    internal fun berId(id: Int) = isi.firstOrNull { it.badan.id == id }?.badan

    private fun tambah(jenis: JenisUnit, petak: Int, kawanan: Int = -1): Satwa {
        val w = Warga(petak % peta.lebar + 0.5f, petak / peta.lebar + 0.5f, jenis, ALAM)
        w.id = p.idBerikut++
        w.arah = acak.nextInt(8)
        return Satwa(w, kawanan).also { isi.add(it) }
    }

    private fun lahirkan(nomor: Int) {
        val k = kawan[nomor]
        val petak = pencari.tujuanSekitar(k.x, k.y, pencari.nomorDaratan(k.y * peta.lebar + k.x), 12)
        if (petak.isEmpty()) return
        tambah(JenisUnit.RUSA, petak[acak.nextInt(petak.size)], nomor).jeda = acak.nextFloat() * 5f
    }

    private fun pohon(x: Int, y: Int, jari: Int) = (-jari..jari).sumOf { dy -> (-jari..jari).count { dx -> peta.adaPohon(x + dx, y + dy) } }

    /** Petak acak sejauh [dekat] sampai [jauh] petak dari candi [s], di daratan yang sama, dan memenuhi [cocok]. */
    private inline fun sekitarKota(s: Pihak, dekat: Int, jauh: Int, cocok: (Int, Int) -> Boolean): Pair<Int, Int>? {
        val nomor = p.kota.pintu(s.candi)?.let(pencari::nomorDaratan) ?: return null
        repeat(COBA) {
            val dx = acak.nextInt(-jauh, jauh + 1)
            val dy = acak.nextInt(-jauh, jauh + 1)
            val x = s.candi.x + dx
            val y = s.candi.y + dy
            val jarak = hypot(dx + 0f, dy + 0f)
            if (nomor < 0 || jarak < dekat || jarak > jauh || !pencari.bisa(x, y) || pencari.nomorDaratan(y * peta.lebar + x) != nomor) return@repeat
            if (cocok(x, y)) return x to y
        }
        return null
    }

    /**
     * Tempat merumput: tanah terbuka di tepi hutan, tidak di dalam kota mana pun, dan sebisanya tidak di
     * antara gunung supaya kawanannya mudah terlihat.
     */
    private fun padang(s: Pihak) = padang(s, 4) ?: padang(s, 0)

    private fun padang(s: Pihak, jauhGunung: Int) = sekitarKota(s, KAWANAN_TERDEKAT, KAWANAN_TERJAUH) { x, y ->
        peta.medan(x, y) != Medan.SUNGAI && !peta.diKampung(x, y) && pohon(x, y, 3) >= 3 &&
            (-jauhGunung..jauhGunung).none { dy ->
                (-jauhGunung..jauhGunung).any { dx -> jauhGunung > 0 && peta.medan(x + dx, y + dy) == Medan.GUNUNG }
            } &&
            (-2..2).none { dy -> (-2..2).any { dx -> peta.adaBangunan(x + dx, y + dy) } } &&
            kawan.none { hypot(it.x - x + 0f, it.y - y + 0f) < 8f } &&
            p.pihak.none { it.gedung.isNotEmpty() && hypot(it.candi.x - x + 0f, it.candi.y - y + 0f) < KAWANAN_TERDEKAT }
    }

    internal fun majukan(detik: Float) {
        // Yang keluar di tengah putaran baru bergerak pada langkah berikutnya.
        for (i in isi.indices) {
            val h = isi[i]
            val w = h.badan
            if (w.nyawa <= 0) continue
            if (w.kena > 0f) w.kena = maxOf(0f, w.kena - detik)
            if (w.jenis == JenisUnit.RUSA) rusa(h, detik) else harimau(h, detik)
        }
        isi.removeAll { it.badan.nyawa <= 0 || it.pulang == 0f }
        for ((i, k) in kawan.withIndex()) {
            k.jeda -= detik
            if (k.jeda > 0f) continue
            k.jeda = DETIK_BIAK
            val n = isi.count { it.kawanan == i }
            if (n in 2 until SEKAWAN + 1) lahirkan(i)
            else if (n < 2 && !p.pihak[k.pihak].kalah) {
                val (x, y) = padang(p.pihak[k.pihak]) ?: continue
                k.x = x
                k.y = y
                repeat(SEKAWAN - n) { lahirkan(i) }
            }
        }
        if (p.malam && malamTerakhir != p.hari) {
            malamTerakhir = p.hari
            if (p.hari >= MALAM_AMAN) for (s in p.pihak) if (!s.kalah && acak.nextInt(100) < PELUANG_HARIMAU) keluarkanHarimau(s)
        }
    }

    // ---------- rusa ----------

    private fun rusa(h: Satwa, detik: Float) {
        val w = h.badan
        h.lelah = maxOf(0f, h.lelah - detik)
        h.jedaTengok -= detik
        if (h.jedaTengok <= 0f) {
            h.jedaTengok = 0.5f
            if (h.lelah <= 0f) pengusik(w)?.let { kejutkan(h.kawanan, it.x, it.y) }
        }
        if (w.jalur.isNotEmpty()) {
            p.langkahkan(w, detik * if (h.lari) LAJU_LARI else LAJU_RUSA)
            if (w.jalur.isEmpty()) h.lari = false
            return
        }
        h.jeda -= detik
        if (h.jeda > 0f) return
        h.jeda = 2f + acak.nextFloat() * 6f
        val k = kawan[h.kawanan]
        lurus(w, k.x + acak.nextInt(-4, 5) + 0.5f, k.y + acak.nextInt(-4, 5) + 0.5f)
    }

    /** Pasukan atau harimau yang datang terlalu dekat; warga yang berburu tidak membuatnya curiga. */
    private fun pengusik(w: Warga): Warga? {
        p.sekitar(w.x, w.y, JARAK_CURIGA) { o -> if (o.tempur && !o.tidur && o.nyawa > 0 && hypot(o.x - w.x, o.y - w.y) <= JARAK_CURIGA) return o }
        return isi.firstOrNull { it.badan.jenis == JenisUnit.HARIMAU && hypot(it.badan.x - w.x, it.badan.y - w.y) <= JARAK_CURIGA }?.badan
    }

    /** Seluruh kawanan lari menjauhi (x, y). */
    private fun kejutkan(nomor: Int, x: Float, y: Float) {
        val k = kawan[nomor]
        for (h in isi) {
            val w = h.badan
            if (h.kawanan != nomor || h.lelah > 0f || w.nyawa <= 0) continue
            val dx = w.x - x
            val dy = w.y - y
            val jarak = hypot(dx, dy).coerceAtLeast(0.1f)
            // Lurus menjauh, lalu makin menyerong bila jalannya tertutup.
            for (i in PUTAR_X.indices) {
                val ux = (dx * PUTAR_X[i] - dy * PUTAR_Y[i]) / jarak
                val uy = (dx * PUTAR_Y[i] + dy * PUTAR_X[i]) / jarak
                if (lurus(w, w.x + ux * JAUH_LARI, w.y + uy * JAUH_LARI) >= 3) break
            }
            if (w.jalur.isEmpty()) continue
            h.lari = true
            h.lelah = DETIK_LELAH
            w.jalur.last().let { (a, b) ->
                k.x = (k.x + a.toInt()) / 2
                k.y = (k.y + b.toInt()) / 2
            }
        }
    }

    /** Berjalan lurus ke (x, y) sejauh tidak terhalang; mengembalikan banyaknya petak. */
    private fun lurus(w: Warga, x: Float, y: Float): Int {
        w.jalur.clear()
        val jarak = hypot(x - w.x, y - w.y)
        val langkah = (jarak * 2f).toInt()
        var lx = floor(w.x).toInt()
        var ly = floor(w.y).toInt()
        for (i in 1..langkah) {
            val tx = floor(w.x + (x - w.x) * i / langkah).toInt()
            val ty = floor(w.y + (y - w.y) * i / langkah).toInt()
            if (tx == lx && ty == ly) continue
            if (!pencari.bisa(tx, ty) || !pencari.bisa(tx, ly) || !pencari.bisa(lx, ty) || !peta.tembusPagar(lx, ly, tx, ty) ||
                peta.medan(tx, ty) == Medan.SUNGAI) break
            w.jalur.add(tx + 0.5f to ty + 0.5f)
            lx = tx
            ly = ty
        }
        return w.jalur.size
    }

    /** Rusa hidup yang terdekat dengan (x, y), paling jauh [jari], dan bisa didatangi [w]. */
    internal fun rusaDekat(w: Warga, x: Float, y: Float, jari: Float): Warga? = isi
        .filter { it.badan.jenis == JenisUnit.RUSA && it.badan.nyawa > 0 && hypot(it.badan.x - x, it.badan.y - y) <= jari }
        .sortedBy { hypot(it.badan.x - x, it.badan.y - y) }
        .firstOrNull { p.daratan(w).let { n -> n >= 0 && p.cari(w).nomorDaratan(p.petak(it.badan)) == n } }?.badan

    /** Pemburu [w] kehabisan daging: ke bangkai lain, atau rusa lain di dekatnya. */
    internal fun lanjutBerburu(w: Warga): Int? {
        val x = floor(w.x).toInt()
        val y = floor(w.y).toInt()
        val bangkai = peta.bangkaiTerdekat(x, y, JARI_BANGKAI)
        if (bangkai != null) return bangkai
        w.incaran = rusaDekat(w, w.x, w.y, JARI_BURU)
        return null
    }

    // ---------- harimau ----------

    private fun keluarkanHarimau(s: Pihak) {
        val (x, y) = sekitarKota(s, HARIMAU_TERDEKAT, HARIMAU_TERJAUH) { x, y ->
            peta.medan(x, y) == Medan.HUTAN && pohon(x, y, 2) >= 4 && p.kota.obor.none { it.nyala && hypot(it.x - x, it.y - y) < 6f }
        } ?: return
        val h = tambah(JenisUnit.HARIMAU, y * peta.lebar + x)
        h.asal = y * peta.lebar + x
        h.badan.tingkat = s.zaman.ordinal
        h.badan.nyawa = h.badan.nyawaPenuh
    }

    private fun harimau(h: Satwa, detik: Float) {
        val w = h.badan
        if (!p.malam && h.pulang < 0f) pulangkan(h)
        if (h.pulang >= 0f) {
            w.menyerang = false
            p.langkahkan(w, detik * LAJU_KEJAR)
            h.pulang = if (w.jalur.isEmpty()) 0f else maxOf(0f, h.pulang - detik)
            return
        }
        var m = h.mangsa
        if (m != null && (m.nyawa <= 0 || m.tidur || !w.menyerang && !m.tempur && amanDariHarimau(m))) {
            // Mangsanya didapat: dibawa ke hutan.
            if (m.nyawa <= 0) return pulangkan(h)
            m = null
            h.mangsa = null
            w.jalur.clear()
        }
        h.jeda -= detik
        if (m == null) {
            w.menyerang = false
            if (h.jeda <= 0f) {
                h.jeda = 1f
                mangsaTerdekat(w)?.let {
                    h.mangsa = it
                    h.lamaKejar = 0f
                    h.jeda = 0f
                    w.jalur.clear()
                    if (!h.terdengar) p.catat(Bunyi.HARIMAU, w.x, w.y, it.pihak)
                    h.terdengar = true
                }
                // Tidak ada yang bisa dimangsa: mondar-mandir di tepi hutan.
                if (h.mangsa == null && w.jalur.isEmpty()) lurus(w, h.asal % peta.lebar + acak.nextInt(-8, 9) + 0.5f, h.asal / peta.lebar + acak.nextInt(-8, 9) + 0.5f)
            }
            p.langkahkan(w, detik * LAJU_INTAI)
            return
        }
        h.lamaKejar += detik
        if (h.lamaKejar > LAMA_KEJAR) return pulangkan(h)
        val jarak = hypot(m.x - w.x, m.y - w.y)
        if (jarak <= if (w.menyerang) JARAK_TERKAM * 1.4f else JARAK_TERKAM) {
            w.jalur.clear()
            if (!w.menyerang) w.lamaSerang = w.jedaSerang * 0.5f
            w.menyerang = true
            if (jarak > 0.05f) w.arah = arahKe(m.x - w.x, m.y - w.y)
            w.lamaSerang += detik
            if (w.lamaSerang >= w.jedaSerang) {
                w.lamaSerang -= w.jedaSerang
                p.lukai(m, w)
            }
            return
        }
        w.menyerang = false
        if (h.jeda <= 0f) {
            h.jeda = 0.5f
            if (pencari.nomorDaratan(p.petak(m)) != pencari.nomorDaratan(p.petak(w))) return pulangkan(h)
            p.tuju(w, p.petak(m))
        }
        p.langkahkan(w, detik * if (jarak < JARAK_LOMPAT) LAJU_KEJAR else LAJU_INTAI * 1.4f)
    }

    private fun pulangkan(h: Satwa) {
        val w = h.badan
        h.mangsa = null
        w.menyerang = false
        h.pulang = LAMA_PULANG
        w.jalur.clear()
        if (h.asal >= 0 && h.asal != p.petak(w)) p.tuju(w, h.asal)
    }

    /** Yang membawa atau berdiri di dekat api, dan yang dijaga pasukan, tidak didekati harimau. */
    private fun amanDariHarimau(m: Warga): Boolean {
        if (m.meronda || m.pegawai) return true
        if (p.kota.oborMilik(p.pihak[m.pihak]).any { it.nyala && hypot(it.x - m.x, it.y - m.y) <= TAKUT_API }) return true
        p.sekitar(m.x, m.y, TAKUT_PASUKAN) { o -> if (o.tempur && !o.tidur && o.nyawa > 0 && hypot(o.x - m.x, o.y - m.y) <= TAKUT_PASUKAN) return true }
        return false
    }

    private fun mangsaTerdekat(w: Warga): Warga? {
        var pilihan: Warga? = null
        var nilai = Float.MAX_VALUE
        val nomor = pencari.nomorDaratan(p.petak(w))
        p.lawanSekitar(ALAM, w.x, w.y, JARI_CIUM) { o, jarak ->
            if (!o.tempur && !o.jenis.laut && (jarak < nilai || jarak == nilai && o.id < pilihan!!.id) &&
                pencari.nomorDaratan(p.petak(o)) == nomor && !amanDariHarimau(o)
            ) { nilai = jarak; pilihan = o }
        }
        return pilihan
    }

    /** Harimau terdekat dengan (x, y) paling jauh [jari]; yang sudah lari ke hutan dibiarkan. */
    internal fun harimauDekat(x: Float, y: Float, jari: Float): Warga? {
        var pilihan: Warga? = null
        var nilai = jari
        for (h in isi) {
            val w = h.badan
            if (w.jenis != JenisUnit.HARIMAU || w.nyawa <= 0 || h.pulang >= 0f) continue
            val jarak = hypot(w.x - x, w.y - y)
            if (jarak < nilai) { nilai = jarak; pilihan = w }
        }
        return pilihan
    }

    // ---------- terluka ----------

    /** [korban] baru saja dilukai [penyerang]; null = oleh menara. */
    internal fun terluka(korban: Warga, penyerang: Warga?) {
        val h = isi.firstOrNull { it.badan === korban } ?: return
        if (korban.jenis == JenisUnit.HARIMAU) {
            if (korban.nyawa <= 0 || h.pulang >= 0f) return
            if (korban.nyawa * 5 < korban.nyawaPenuh * 2) pulangkan(h)
            else if (penyerang != null && !penyerang.jenis.jarakJauh && h.mangsa?.tempur != true) { h.mangsa = penyerang; h.lamaKejar = 0f }
            return
        }
        if (korban.nyawa > 0) {
            if (penyerang != null) kejutkan(h.kawanan, penyerang.x, penyerang.y)
            return
        }
        // Kawanan yang hampir habis baru kembali sesudah lama.
        if (isi.count { it.kawanan == h.kawanan && it.badan.nyawa > 0 } < 2) kawan[h.kawanan].jeda = DETIK_KEMBALI
        val petak = p.petak(korban)
        peta.taruhBangkai(petak, DAGING)
        for (s in p.pihak) for (w in s.unit) if (w.incaran === korban) {
            w.incaran = null
            w.menyerang = false
            if (!w.berburu) continue
            // Meneruskan buruannya bukan perintah baru: malamnya ia tetap pulang.
            val begadang = w.begadang
            if (p.suruhKumpul(listOf(w), petak % peta.lebar, petak / peta.lebar) > 0) w.berburu = true
            w.begadang = begadang
        }
    }

    // ---------- simpanan ----------

    /** Simpanan lama belum mengenal hewan liar: yang baru dibuat diberi nomor yang belum terpakai. */
    internal fun nomoriUlang() { for (h in isi) h.badan.id = p.idBerikut++ }

    internal fun tulis(k: Penulis, unit: (Warga) -> Unit) {
        k.bulat(acak.keadaan); k.bulat(malamTerakhir)
        k.bulat(kawan.size)
        for (a in kawan) { k.bulat(a.pihak); k.bulat(a.x); k.bulat(a.y); k.pecahan(a.jeda) }
        k.bulat(isi.size)
        for (h in isi) {
            unit(h.badan)
            k.bulat(h.kawanan); k.pecahan(h.jeda); k.pecahan(h.jedaTengok); k.benar(h.lari); k.pecahan(h.lelah)
            k.bulat(h.mangsa?.id ?: 0); k.pecahan(h.lamaKejar); k.bulat(h.asal); k.benar(h.terdengar); k.pecahan(h.pulang)
        }
    }

    internal fun baca(k: Pembaca, unit: () -> Warga, orang: (Int) -> Warga?) {
        acak.keadaan = k.bulat(); malamTerakhir = k.bulat()
        kawan.clear()
        repeat(k.bulat()) { kawan.add(Kawan(k.bulat(), k.bulat(), k.bulat()).also { it.jeda = k.pecahan() }) }
        isi.clear()
        repeat(k.bulat()) {
            val h = Satwa(unit(), k.bulat())
            h.jeda = k.pecahan(); h.jedaTengok = k.pecahan(); h.lari = k.benar(); h.lelah = k.pecahan()
            h.mangsa = orang(k.bulat()); h.lamaKejar = k.pecahan(); h.asal = k.bulat(); h.terdengar = k.benar(); h.pulang = k.pecahan()
            isi.add(h)
        }
    }

    companion object {
        /** Kawanan rusa di sekitar tiap kota, dan banyak rusanya. */
        const val KAWANAN = 2
        const val SEKAWAN = 4
        private const val KAWANAN_TERDEKAT = 11
        private const val KAWANAN_TERJAUH = 23
        private const val COBA = 90
        internal const val DETIK_BIAK = 100f
        private const val DETIK_KEMBALI = 300f
        /** Makanan dari seekor rusa, seberapa cepat dagingnya diambil dibanding memetik semak, dan yang terpikul sekali jalan. */
        const val DAGING = 120
        const val LAJU_DAGING = 2f
        const val PIKULAN = 20
        /** Lembing pemburu: jangkauan dan lukanya. */
        const val JANGKAU_LEMBING = 3.8f
        const val DAYA_LEMBING = 5
        private const val LAJU_RUSA = 0.55f
        private const val LAJU_LARI = 3.2f
        private const val JAUH_LARI = 7f
        private const val DETIK_LELAH = 14f
        private const val JARAK_CURIGA = 3f
        const val JARI_BURU = 18f
        private const val JARI_BANGKAI = 10

        private const val MALAM_AMAN = 1
        private const val PELUANG_HARIMAU = 55
        private const val HARIMAU_TERDEKAT = 14
        private const val HARIMAU_TERJAUH = 27
        private const val JARI_CIUM = 22f
        private const val JARAK_LOMPAT = 6f
        private const val JARAK_TERKAM = 1.2f
        /** Harimau tidak mendekati orang sejauh ini dari obor yang menyala atau dari pasukan. */
        const val TAKUT_API = 3f
        const val TAKUT_PASUKAN = 4f
        private const val LAJU_INTAI = 0.9f
        private const val LAJU_KEJAR = 2.5f
        private const val LAMA_KEJAR = 30f
        private const val LAMA_PULANG = 25f

        // Kosinus dan sinus 0, 45, -45, 90, dan -90 derajat.
        private val PUTAR_X = floatArrayOf(1f, 0.70710677f, 0.70710677f, 0f, 0f)
        private val PUTAR_Y = floatArrayOf(0f, 0.70710677f, -0.70710677f, 1f, -1f)
    }
}

/** Hewan liar yang sedang ada di peta. */
val Permainan.satwa: List<Satwa> get() = rimba.satwa
