package id.aon.inti

import kotlin.math.floor

/**
 * Tabib mengiringi pasukan. Orang sendiri di dekatnya kebal dari mantra dukun, yang sudah dikendalikan
 * dibebaskan sesudah beberapa detik di dekatnya, dan selama ia berhenti yang terluka pulih perlahan.
 * Selama didampingi, yang dikendalikan dan kerajaannya sendiri tidak saling menyerang.
 */
internal class Pengobatan(private val p: Permainan) {
    private fun bertugas(o: Warga, nomor: Int) = o.jenis == JenisUnit.TABIB && o.pihak == nomor && o.nyawa > 0 && o.didalam == null && o.diKapal == null

    /** Ada tabib kerajaan [nomor] di dekat [o]; tabib sendiri selalu kebal. */
    fun didampingi(o: Warga, nomor: Int = o.pihak): Boolean {
        p.sekitar(o.x, o.y, JARI) { if (bertugas(it, nomor) && hypot(it.x - o.x, it.y - o.y) <= JARI) return true }
        return false
    }

    /** Tabib kerajaan [nomor] yang sedang berhenti di dekat [o] merawatnya sambil menghadapnya; false bila tidak ada. */
    fun rawat(o: Warga, nomor: Int = o.pihak): Boolean {
        var hasil: Warga? = null
        var dekat = JARI
        p.sekitar(o.x, o.y, JARI) {
            if (bertugas(it, nomor) && !it.berjalan) {
                val jarak = hypot(it.x - o.x, it.y - o.y)
                if (jarak <= dekat && (jarak < dekat || hasil == null || it.id < hasil!!.id)) { dekat = jarak; hasil = it }
            }
        }
        val t = hasil ?: return false
        if (!t.merawat && t !== o) t.arah = arahKe(o.x - t.x, o.y - t.y)
        t.merawat = true
        return true
    }

    /** [o] sedang dikendalikan, tetapi didampingi tabib kerajaannya sendiri: ia melawan mantranya. */
    fun ditahan(o: Warga) = o.asal >= 0 && didampingi(o, o.asal)

    /** [a] dan [b] sebenarnya sekerajaan, dan salah satunya sedang dibebaskan. */
    fun gencatan(a: Warga, b: Warga) = a.asal == b.pihak && ditahan(a) || b.asal == a.pihak && ditahan(b)

    /** [o] orang kerajaannya yang sedang dikendalikan dukun lawan. */
    fun bisaMembebaskan(w: Warga, o: Warga) = w.jenis == JenisUnit.TABIB && o.asal == w.pihak && o.nyawa > 0

    /** [w] mendatangi [o] dan mengikutinya sampai ia bebas. */
    fun datangi(w: Warga, o: Warga) {
        p.berangkatkan(listOf(w), floor(o.x).toInt(), floor(o.y).toInt())
        w.memeriksa = o
    }

    fun ikuti(w: Warga, o: Warga, sedetik: Boolean) {
        if (!bisaMembebaskan(w, o)) { w.memeriksa = null; return }
        if (hypot(o.x - w.x, o.y - w.y) <= JARAK_DEKAT) { w.jalur.clear(); return }
        val (tx, ty) = w.jalur.lastOrNull() ?: (w.x to w.y)
        if (sedetik && hypot(o.x - tx, o.y - ty) > JARAK_DEKAT) datangi(w, o)
    }

    /** Tabib [regu] mengiringi serangan ke (x, y), tetapi berhenti di belakang pasukannya. */
    fun iringi(regu: List<Warga>, x: Float, y: Float) {
        for (w in regu) {
            val jauh = hypot(x - w.x, y - w.y)
            if (jauh <= JARAK_IRING) continue
            p.berangkatkan(listOf(w), floor(x + (w.x - x) * JARAK_IRING / jauh).toInt(), floor(y + (w.y - y) * JARAK_IRING / jauh).toInt())
        }
    }

    companion object {
        /** Sejauh ini tabib melindungi, merawat, dan membebaskan. */
        const val JARI = 4f
        /** Sekian detik di dekat tabib membebaskan orang dari dukunnya. */
        const val LAMA_BEBAS = 5f
        /** Bagian nyawa yang pulih tiap detik: di bawah candi dan balai tabib. */
        const val PULIH = 0.015f
        private const val JARAK_DEKAT = 2f
        /** Ia mengiringi serangan dari sejauh ini di belakang sasarannya. */
        const val JARAK_IRING = 4.5f
    }
}

/** Sejauh ini, dalam petak, tabib melindungi, merawat, dan membebaskan. */
const val JARI_PENGOBATAN = Pengobatan.JARI

/** Seberapa dekat [w], yang sedang dikendalikan dukun, dengan bebas; 0..1. */
fun Permainan.hampirBebas(w: Warga) = if (w.asal < 0) 0f else (w.bebas / Pengobatan.LAMA_BEBAS).coerceIn(0f, 1f)

/** Tabib [w] bisa disuruh membebaskan [o]. */
fun Permainan.bisaMembebaskan(w: Warga, o: Warga) = pengobatan.bisaMembebaskan(w, o)
