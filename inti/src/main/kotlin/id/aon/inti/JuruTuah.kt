package id.aon.inti

import kotlin.math.roundToInt

/** Komputer melepas tuah kerajaannya di saat yang tepat, dan menyingkirkan pasukannya dari tuah lawan. */
internal class JuruTuah(private val permainan: Permainan, private val s: Pihak) {
    /** Kapan ia menimbang lagi, dalam detik permainan. */
    var berikut = 0f
    /** Yang sedang menyingkir dan sampai kapan; selama itu mereka tidak disuruh kembali. */
    val menyingkir = HashSet<Int>()
    var sampai = 0f

    private val tingkat get() = s.kesulitan
    private val kesaktian get() = permainan.kesaktian

    fun sedangMenyingkir(w: Warga) = permainan.waktu < sampai && w.id in menyingkir

    /** [berlarut] = perangnya sudah lama: tuahnya disimpan untuk menembus kota lawan, kecuali kotanya sendiri hampir jatuh. */
    fun pikir(lawan: Pihak?, berlarut: Boolean) {
        if (tingkat.imbangi) menyingkir()
        if (permainan.waktu < berikut || kesaktian.alasanTidakBisa(s) != null) return
        // Tingkat Mudah jarang menimbang dan baru melepasnya kepada gerombolan besar.
        berikut = permainan.waktu + if (tingkat.membela) JEDA else JEDA_MUDAH
        val tuah = permainan.tuah(s.nomor) ?: return
        val menyerbu = kotaYangDiserbu(lawan, tuah)
        if (menyerbu == null && berlarut && s.candi.nyawa * 2 > s.candi.nyawaPenuh) return
        val (x, y) = when (tuah.jenis) {
            JenisTuah.PERISAI -> menyerbu ?: yangTerdesak(tuah)
            JenisTuah.PEMULIHAN -> yangTerluka(tuah) ?: menyerbu.takeIf { berlarut }
            else -> gerombolan(tuah) ?: menyerbu
        } ?: return
        kesaktian.lepaskan(s, x.toInt(), y.toInt())
    }

    private val banyak get() = if (tingkat.membela) BANYAK else BANYAK_MUDAH

    /** Tempat yang mengenai paling banyak pasukan lawan yang dilihatnya. */
    private fun gerombolan(tuah: Tuah): Pair<Float, Float>? {
        val lawan = ArrayList<Warga>()
        for (o in permainan.pihak) if (permainan.bermusuhan(o.nomor, s.nomor) && !o.kalah) for (w in o.unit) {
            if (w.tempur && w.nyawa > 0 && !w.tidur && !w.tersembunyi(s.nomor) && permainan.tampak(w, s.nomor) && !(tuah.jenis == JenisTuah.AMUK && w.jenis.laut)) lawan.add(w)
        }
        if (lawan.size < 2) return null
        fun bobot(w: Warga) = if (tuah.jenis == JenisTuah.BADAI && w.jenis.laut) w.jenis.tempat + 1 else w.jenis.tempat
        val calon = lawan.map { w ->
            val t = kesaktian.rancang(s, tuah, w.x, w.y)
            w to lawan.sumOf { if (t.mencakup(it.x, it.y)) bobot(it) else 0 }
        }.filter { (w, n) -> n >= banyak && (tuah.jenis != JenisTuah.KUTUKAN || dilawan(w)) }
        return calon.maxWithOrNull(compareBy<Pair<Warga, Int>> { it.second }.thenByDescending { it.first.id })?.first?.let { it.x to it.y }
    }

    /** Pasukan atau bangunannya sendiri ada di dekat [w], jadi pelemahan lawannya terasa. */
    private fun dilawan(w: Warga) = s.unit.count { it.tempur && it.nyawa > 0 && hypot(it.x - w.x, it.y - w.y) <= DEKAT } >= 3 ||
        s.gedung.any { !it.runtuh && !it.jenis.dinding && hypot(it.x - w.x, it.y - w.y) <= DEKAT }

    /** Penyerbunya sudah di kota [lawan]: tuahnya diarahkan ke bangunan pusat dan penjaganya, atau melindungi penyerbunya. */
    private fun kotaYangDiserbu(lawan: Pihak?, tuah: Tuah): Pair<Float, Float>? {
        val c = lawan?.candi?.takeIf { !lawan.kalah && permainan.dikenal(it.x + 0.5f, it.y + 0.5f, s.nomor) } ?: return null
        val penyerbu = s.unit.filter { it.tempur && !it.jenis.laut && it.nyawa > 0 && !it.tidur && hypot(it.x - c.x, it.y - c.y) <= JARI_SERBU }
        if (penyerbu.size < banyak) return null
        if (tuah.jenis.merugikanLawan) return c.x + 0.5f to c.y + 0.5f
        val tengah = penyerbu.minWithOrNull(compareBy<Warga> { hypot(it.x - c.x, it.y - c.y) }.thenBy { it.id })!!
        return tengah.x to tengah.y
    }

    /** Pasukan atau bangunannya yang paling terdesak lawan. */
    private fun yangTerdesak(tuah: Tuah): Pair<Float, Float>? {
        fun ancaman(x: Float, y: Float): Int {
            var n = 0
            permainan.lawanSekitar(s.nomor, x, y, tuah.jenis.jari) { o, _ -> if (o.tempur) n += o.jenis.tempat }
            return n
        }
        val kota = s.gedung.filter { !it.runtuh && !it.jenis.dinding && it.nyawa < it.nyawaPenuh }.map { Triple(it.x + 0.5f, it.y + 0.5f, ancaman(it.x + 0.5f, it.y + 0.5f)) }
        kota.filter { it.third >= banyak }.maxByOrNull { it.third }?.let { return it.first to it.second }
        val pasukan = s.unit.filter { it.tempur && it.nyawa > 0 && !it.tidur && (it.incaran != null || it.incaranGedung != null || it.kena > 0f) }
        return pasukan.map { w -> w to pasukan.count { hypot(it.x - w.x, it.y - w.y) <= tuah.jenis.jari } }
            .filter { (w, n) -> n >= banyak && ancaman(w.x, w.y) >= banyak }.maxWithOrNull(compareBy<Pair<Warga, Int>> { it.second }.thenByDescending { it.first.id })?.first?.let { it.x to it.y }
    }

    /** Tempat yang paling banyak pasukan terlukanya; dihitung dari nyawa yang hilang. */
    private fun yangTerluka(tuah: Tuah): Pair<Float, Float>? {
        val luka = s.unit.filter { it.tempur && it.nyawa > 0 && !it.tidur && it.nyawa * 10 < it.nyawaPenuh * 7 }
        if (luka.size * 2 < banyak) return null
        fun hilang(w: Warga) = (1f - w.nyawa.toFloat() / w.nyawaPenuh) * w.jenis.tempat
        return luka.map { w -> w to luka.sumOf { if (hypot(it.x - w.x, it.y - w.y) <= tuah.jenis.jari) (hilang(it) * 100).roundToInt() else 0 } }
            .filter { it.second >= banyak * 50 }.maxWithOrNull(compareBy<Pair<Warga, Int>> { it.second }.thenByDescending { it.first.id })?.first?.let { it.x to it.y }
    }

    /** Tuah lawan yang baru diaba-abakan di dekat pasukannya dijauhi, kecuali kutukan yang menimpa kotanya sendiri. */
    private fun menyingkir() {
        for (t in permainan.tuahAktif) {
            if (!permainan.bermusuhan(t.pihak, s.nomor) || !t.jenis.merugikanLawan || t.disadari and (1 shl s.nomor) != 0) continue
            t.disadari = t.disadari or (1 shl s.nomor)
            if (t.jenis == JenisTuah.KUTUKAN && s.gedung.any { !it.runtuh && t.mencakup(it.x + 0.5f, it.y + 0.5f) }) continue
            val kena = s.unit.filter { it.tempur && it.nyawa > 0 && !it.tidur && !(t.jenis == JenisTuah.AMUK && it.jenis.laut) && t.mencakup(it.x, it.y, 1f) }
            if (kena.isEmpty()) continue
            if (permainan.waktu >= sampai) menyingkir.clear()
            sampai = maxOf(sampai, permainan.waktu + Tuah.ABA_ABA + t.jenis.lama)
            for (w in kena) {
                val menyerbu = w.menyerbu
                // Bila tepinya terhalang sehingga tujuannya masih di dalam, dicoba lebih jauh lagi.
                for (lepas in LEPAS) {
                    val (x, y) = tepi(t, w, lepas)
                    if (x !in 0 until permainan.peta.lebar || y !in 0 until permainan.peta.tinggi) continue
                    permainan.berangkatkan(listOf(w), x, y)
                    if (w.jalur.lastOrNull()?.let { (jx, jy) -> !t.mencakup(jx, jy, 0.5f) } == true) break
                }
                w.tujuanSergap = -1
                w.menyerbu = menyerbu
                menyingkir.add(w.id)
            }
        }
    }

    /** Petak terdekat bagi [w] yang [jarak] petak di luar daerah [t]. */
    private fun tepi(t: TuahAktif, w: Warga, jarak: Float): Pair<Int, Int> {
        val lepas = t.jenis.jari + jarak
        if (t.jenis == JenisTuah.AMUK) {
            // Ke samping jalurnya, di sisi yang lebih dekat.
            val samping = -(w.x - t.x) * t.uy + (w.y - t.y) * t.ux
            val geser = if (samping >= 0f) lepas - samping else -lepas - samping
            return (w.x - t.uy * geser).toInt() to (w.y + t.ux * geser).toInt()
        }
        val dx = w.x - t.x
        val dy = w.y - t.y
        val jauh = hypot(dx, dy)
        return if (jauh < 0.5f) (t.x + lepas).toInt() to t.y.toInt() else (t.x + dx / jauh * lepas).toInt() to (t.y + dy / jauh * lepas).toInt()
    }

    private companion object {
        const val JEDA = 2f
        const val JEDA_MUDAH = 15f
        const val BANYAK = 5
        const val BANYAK_MUDAH = 7
        const val DEKAT = 9f
        const val JARI_SERBU = 14f
        val LEPAS = floatArrayOf(2.5f, 4.5f, 7f)
    }
}
